package br.com.sf.rsocket.client

import br.com.sf.rsocket.server.Server.Companion.TCP_PORT
import br.com.sf.rsocket.server.publisher.GameController
import io.rsocket.core.RSocketConnector
import io.rsocket.transport.netty.client.TcpClientTransport
import reactor.core.publisher.Flux


class ChannelClient(maxShotDelayMillis: Long = GameController.DEFAULT_MAX_SHOT_DELAY_MILLIS) {

    private val gameController: GameController = GameController("Client Player", maxShotDelayMillis)

    private val socket = RSocketConnector.connectWith(TcpClientTransport.create("localhost", TCP_PORT))
        .block()!!

    /**
     * Play one game and return the messages received from the server
     */
    fun playGame(): List<String> {
        return socket.requestChannel(Flux.from(gameController))
            .doOnNext(gameController::processPayload)
            .map { it.dataUtf8 }
            .collectList()
            .block()!!
    }

    fun dispose() {
        socket.dispose()
    }
}
