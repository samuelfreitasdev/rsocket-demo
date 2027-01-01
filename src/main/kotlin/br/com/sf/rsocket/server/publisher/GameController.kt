package br.com.sf.rsocket.server.publisher

import io.rsocket.Payload
import io.rsocket.util.DefaultPayload
import org.reactivestreams.Publisher
import org.reactivestreams.Subscriber
import reactor.core.publisher.Flux
import reactor.core.publisher.FluxSink
import java.util.logging.Logger
import kotlin.math.ceil


class GameController(
    private val playerName: String,
    private val maxShotDelayMillis: Long = DEFAULT_MAX_SHOT_DELAY_MILLIS
) : Publisher<Payload> {

    private val LOG: Logger = Logger.getLogger(GameController::class.java.name)

    private val shots: List<Long> = generateShotList()
    private var truce = false


    /**
     * Create a random list of time intervals, up to maxShotDelayMillis
     *
     * @return List of time intervals
     */
    private fun generateShotList(): List<Long> {
        return List(SHOT_COUNT) { ceil(Math.random() * maxShotDelayMillis).toLong() }
    }

    override fun subscribe(subscriber: Subscriber<in Payload>) {
        // Flux.create handles onSubscribe and backpressure, which RSocket 1.x requires
        Flux.create(::fireAtWill).subscribe(subscriber)
    }

    /**
     * Publish game events asynchronously
     */
    private fun fireAtWill(sink: FluxSink<Payload>) {
        val generator = Runnable {
            for (shotDelay in shots) {
                try {
                    Thread.sleep(shotDelay)
                    if (truce) {
                        break
                    }

                    LOG.info("$playerName: bang!")
                    val payload = DefaultPayload.create("bang!")
                    sink.next(payload)
                } catch (x: InterruptedException) {
                    LOG.severe(x.message)
                }
            }

            if (!truce) {
                LOG.info("${playerName}: I give up!")
                sink.next(DefaultPayload.create("I give up"))
            }
            sink.complete()
        }

        Thread(generator).start()
    }

    fun processPayload(payload: Payload) {
        val message = payload.dataUtf8
        when (message) {
            "bang!" -> {
                val result = if (Math.random() < 0.5) "Haha missed!" else "Ow!"
                LOG.info("$playerName: $result")
            }

            "I give up" -> {
                truce = true
                LOG.info("${playerName}: OK, truce")
            }
        }
    }

    companion object {
        private const val SHOT_COUNT = 10
        const val DEFAULT_MAX_SHOT_DELAY_MILLIS = 1000L
    }
}
