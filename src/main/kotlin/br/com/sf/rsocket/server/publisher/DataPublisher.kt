package br.com.sf.rsocket.server.publisher

import io.rsocket.Payload
import org.reactivestreams.Publisher
import org.reactivestreams.Subscriber
import reactor.core.publisher.Sinks


class DataPublisher : Publisher<Payload> {

    private val sink = Sinks.many().multicast().onBackpressureBuffer<Payload>()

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
