package br.com.sf.rsocket.server.publisher

import io.rsocket.Payload
import org.reactivestreams.Publisher
import org.reactivestreams.Subscriber
import reactor.core.publisher.Sinks
import reactor.util.concurrent.Queues


class DataPublisher : Publisher<Payload> {

    // autoCancel off: the sink must survive when its last subscriber leaves
    private val sink = Sinks.many().multicast().onBackpressureBuffer<Payload>(Queues.SMALL_BUFFER_SIZE, false)

    override fun subscribe(subscriber: Subscriber<in Payload>) {
        sink.asFlux().subscribe(subscriber)
    }

    fun publish(payload: Payload) {
        sink.tryEmitNext(payload)
    }

    fun complete() {
        sink.tryEmitComplete()
    }
}
