import br.com.sf.rsocket.server.Server

fun main() {
    Server()
    println("RSocket server listening on localhost:${Server.TCP_PORT}. Press Ctrl+C to stop.")
    Thread.currentThread().join()
}
