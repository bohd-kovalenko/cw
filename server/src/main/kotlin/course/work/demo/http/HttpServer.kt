package course.work.demo.http

import course.work.demo.handler.Handler
import java.net.ServerSocket
import java.util.concurrent.ExecutorService

class HttpServer(
    private val port: Int,
    private val executor: ExecutorService,
    private val commandHandler: Handler
) {
    private val httpHandler = HttpHandler(commandHandler)
    private var serverSocket: ServerSocket? = null
    @Volatile
    private var running = false

    fun start() {
        serverSocket = ServerSocket(port)
        running = true

        println("HTTP Server started on port $port")
        println("Available endpoints:")
        println("  GET  /          - API documentation")
        println("  GET  /search?q= - Search the index")
        println("  GET  /status    - Server status")
        println("  POST /rebuild   - Rebuild index")
        println()

        while (running) {
            try {
                val socket = serverSocket!!.accept()
                println("HTTP client connected: ${socket.inetAddress.hostAddress}:${socket.port}")

                executor.submit {
                    try {
                        httpHandler.handle(socket)
                    } catch (e: Exception) {
                        println("Error handling HTTP client: ${e.message}")
                    } finally {
                        socket.close()
                        println("HTTP client disconnected: ${socket.inetAddress.hostAddress}:${socket.port}")
                    }
                }
            } catch (e: Exception) {
                if (running) {
                    println("Error accepting HTTP connection: ${e.message}")
                }
            }
        }
    }

    fun stop() {
        running = false
        serverSocket?.close()
    }
}
