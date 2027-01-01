package br.com.sf.rsocket

import br.com.sf.rsocket.server.publisher.DataPublisher
import io.rsocket.Payload
import io.rsocket.util.DefaultPayload
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import reactor.core.publisher.Flux


class DataPublisherTest {

    @Test
    fun `when the last subscriber leaves then a new one still receives data`() {
        val publisher = DataPublisher()
        Flux.from(publisher).subscribe().dispose()

        val received: MutableList<String> = ArrayList()
        val subscription = Flux.from(publisher)
            .map { obj: Payload -> obj.dataUtf8 }
            .subscribe { received.add(it) }
        publisher.publish(DefaultPayload.create("data"))
        subscription.dispose()

        assertEquals(listOf("data"), received)
    }
}
