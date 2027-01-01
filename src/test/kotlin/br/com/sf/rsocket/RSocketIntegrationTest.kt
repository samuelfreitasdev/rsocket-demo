package br.com.sf.rsocket

import br.com.sf.rsocket.client.ChannelClient
import br.com.sf.rsocket.client.FireNForgetClient
import br.com.sf.rsocket.client.ReqResClient
import br.com.sf.rsocket.client.ReqStreamClient
import br.com.sf.rsocket.server.Server
import io.rsocket.Payload
import io.rsocket.core.RSocketConnector
import io.rsocket.transport.netty.client.TcpClientTransport
import io.rsocket.util.DefaultPayload
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import reactor.core.Disposable
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.Duration
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.logging.Level
import java.util.logging.Logger


// one server for the whole class: the port is not always free right after a server is disposed
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RSocketIntegrationTest {

    private val LOG: Logger = Logger.getLogger(RSocketIntegrationTest::class.java.name)

    private var server: Server? = null

    @BeforeAll
    fun setUp() {
        server = Server(MAX_SHOT_DELAY_MILLIS)
    }

    @AfterAll
    fun tearDown() {
        server!!.dispose()
    }

    @Test
    fun `when sending a string then receive the same string`() {
        val client = ReqResClient()
        val string = "Hello RSocket"
        val receivedValue = client.callBlocking(string)

        assertEquals(string, receivedValue)
        client.dispose()
    }

    @Test
    fun `when sending stream then receive the same stream`() {
        // create the client that pushes data to the server and start sending
        val fnfClient = FireNForgetClient(Duration.ofMillis(10))
        // create a client to read a stream from the server and subscribe to events
        val streamClient = ReqStreamClient()

        // get the data that is used by the client
        val data: List<Float> = fnfClient.getData()
        // create a place to count the results
        val dataReceived: MutableList<Float> = CopyOnWriteArrayList()
        val allReceived = CountDownLatch(data.size)

        // assert that the data received is the same as the data sent
        val subscription: Disposable = streamClient.getDataStream()
            .index()
            .subscribe(
                { tuple ->
                    dataReceived.add(tuple.t2)
                    allReceived.countDown()
                    LOG.info("Received: ${tuple.t1}: ${tuple.t2}")
                }
            ) { err -> LOG.log(Level.SEVERE, err.message) }

        // start sending the data
        fnfClient.sendData()

        // wait for the data to arrive then dispose everything
        allReceived.await(5, TimeUnit.SECONDS)
        subscription.dispose()
        fnfClient.dispose()
        streamClient.dispose()

        assertEquals(data, dataReceived)
    }

    @Test
    fun `when running channel game then each client receives the server shots`() {
        repeat(2) {
            val client = ChannelClient(MAX_SHOT_DELAY_MILLIS)

            val messages = client.playGame()
            client.dispose()

            // the server shoots until it gives up, or until the client does
            assertEquals("bang!", messages.firstOrNull())
            assertTrue(messages.dropLast(1).all { it == "bang!" }, "Unexpected messages: $messages")
            assertTrue(messages.last() in listOf("bang!", "I give up"), "Unexpected messages: $messages")
        }
    }

    @Test
    fun `when a client gives up then the next channel still receives shots`() {
        openChannel(Flux.just(DefaultPayload.create("I give up")).concatWith(Flux.never()))
            .then()
            .block(Duration.ofSeconds(15))

        // a channel only opens with the first payload
        val firstShot = openChannel(Flux.just(DefaultPayload.create("ready")).concatWith(Flux.never()))
            .next()
            .block(Duration.ofSeconds(5))

        assertEquals("bang!", firstShot)
    }

    private fun openChannel(payloads: Flux<Payload>): Flux<String> =
        Flux.usingWhen(
            RSocketConnector.connectWith(TcpClientTransport.create("localhost", Server.TCP_PORT)),
            { socket -> socket.requestChannel(payloads).map { it.dataUtf8 } },
            { socket -> Mono.fromRunnable<Void> { socket.dispose() } }
        )

    private companion object {
        // short delays keep the games fast
        const val MAX_SHOT_DELAY_MILLIS = 50L
    }
}
