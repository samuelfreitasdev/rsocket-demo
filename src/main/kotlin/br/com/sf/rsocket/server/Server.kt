package br.com.sf.rsocket.server

import br.com.sf.rsocket.server.publisher.DataPublisher
import br.com.sf.rsocket.server.publisher.GameController
import io.rsocket.Payload
import io.rsocket.RSocket
import io.rsocket.SocketAcceptor
import io.rsocket.core.RSocketServer
import io.rsocket.transport.netty.server.TcpServerTransport
import org.reactivestreams.Publisher
import reactor.core.Disposable
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.util.logging.Logger


class Server(maxShotDelayMillis: Long = GameController.DEFAULT_MAX_SHOT_DELAY_MILLIS) {

    private val LOG: Logger = Logger.getLogger(Server::class.java.name)

    private val dataPublisher: DataPublisher = DataPublisher()

    private val server: Disposable = RSocketServer
        .create(SocketAcceptor.with(RSocketImpl(dataPublisher, maxShotDelayMillis)))
        .bind(TcpServerTransport.create("localhost", TCP_PORT))
        .doOnNext { LOG.info("Server started") }
        .block()!!

    fun dispose() {
        dataPublisher.complete()
        server.dispose()
    }


    private class RSocketImpl(
        private val dataPublisher: DataPublisher,
        private val maxShotDelayMillis: Long
    ) : RSocket {
        override fun requestResponse(payload: Payload): Mono<Payload> {
            return try {
                Mono.just(payload) // reflect the payload back to the sender
            } catch (x: Exception) {
                Mono.error(x)
            }
        }

        override fun fireAndForget(payload: Payload): Mono<Void> {
            return try {
                dataPublisher.publish(payload) // forward the payload
                Mono.empty()
            } catch (x: java.lang.Exception) {
                Mono.error(x)
            }
        }

        override fun requestStream(payload: Payload): Flux<Payload> {
            return Flux.from(dataPublisher)
        }

        override fun requestChannel(payloads: Publisher<Payload>): Flux<Payload> {
            // one controller per channel, so a truce does not carry over to the next game
            val gameController = GameController("Server Player", maxShotDelayMillis)
            Flux.from(payloads)
                .subscribe(gameController::processPayload)
            return Flux.from(gameController)
        }
    }

    companion object {
        const val TCP_PORT = 7101
    }


}
