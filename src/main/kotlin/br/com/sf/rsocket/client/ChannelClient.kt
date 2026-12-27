package br.com.sf.rsocket.client

import br.com.sf.rsocket.server.Server.Companion.TCP_PORT
import br.com.sf.rsocket.server.publisher.GameController
import io.rsocket.core.RSocketConnector
import io.rsocket.transport.netty.client.TcpClientTransport
import reactor.core.publisher.Flux


class ChannelClient {

    private val gameController: GameController = GameController("Client Player")

    private val socket = RSocketConnector.connectWith(TcpClientTransport.create("localhost", TCP_PORT))
        .block()!!

    fun playGame() {
        socket.requestChannel(Flux.from(gameController))
            .doOnNext(gameController::processPayload)
            .blockLast()
    }

    fun dispose() {
        socket.dispose()
    }
}
