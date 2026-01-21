package course.work.demo

import course.work.demo.handler.Handler
import course.work.demo.http.HttpServer
import course.work.demo.index.IndexHolder
import java.net.ServerSocket
import java.time.Duration
import java.time.Instant
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

class DemoApplication {
    companion object {
        const val TARGET_DIRECTORY = "/Users/b-kovalenko/labs/pc/demo/data"
        const val SERVER_PORT = 8085
        const val HTTP_SERVER_PORT = 8086
    }
}

data class ThreadPoolConfig(
    val queueCount: Int,
    val threadsPerQueue: Int
) {
    fun totalThreads() = queueCount * threadsPerQueue
}

fun promptForConfig(): ThreadPoolConfig {
    print("Enter number of queues: ")
    System.out.flush()
    val queueCount = readLine()?.toIntOrNull() ?: run {
        println("Invalid input, using default: 2")
        2
    }

    print("Enter number of threads per queue: ")
    System.out.flush()
    val threadsPerQueue = readLine()?.toIntOrNull() ?: run {
        println("Invalid input, using default: ${maxOf(1, Runtime.getRuntime().availableProcessors() / 2)}")
        maxOf(1, Runtime.getRuntime().availableProcessors() / 2)
    }

    return ThreadPoolConfig(queueCount, threadsPerQueue)
}

lateinit var indexHolder: IndexHolder
val scheduledThreadPool: ScheduledExecutorService = Executors.newScheduledThreadPool(1)
val serverStartTime: Instant = Instant.now()

fun main() {
    val config = promptForConfig()
    println("Index thread pool configuration: ${config.queueCount} queue(s) x ${config.threadsPerQueue} thread(s) = ${config.totalThreads()} total threads")

    indexHolder = IndexHolder(DemoApplication.TARGET_DIRECTORY, config.queueCount, config.threadsPerQueue)

    val startTime = Instant.now()
    println("Initial index build started at $startTime")
    indexHolder.rebuildIndex()
    val elapsed = Duration.between(startTime, Instant.now())
    println("Initial index build completed in $elapsed")
    println("Index size: ${indexHolder.getIndex()?.size()}")

    runScheduled(Duration.ofMinutes(5)) {
        indexHolder.rebuildIndex()
    }

    val serverSocket = ServerSocket(DemoApplication.SERVER_PORT)
    val tcpExecutor = Executors.newFixedThreadPool(config.totalThreads())
    val httpExecutor = Executors.newFixedThreadPool(config.totalThreads())
    val handler = Handler(indexHolder, serverStartTime, config.totalThreads())

    val httpServer = HttpServer(DemoApplication.HTTP_SERVER_PORT, httpExecutor, handler)
    Thread {
        httpServer.start()
    }.start()

    println("TCP Server started on port ${DemoApplication.SERVER_PORT}")
    println("Waiting for client connections...")

    while (true) {
        val socket = serverSocket.accept()
        println("Client connected: ${socket.inetAddress.hostAddress}:${socket.port}")

        tcpExecutor.submit {
            try {
                handler.handle(socket)
            } catch (e: Exception) {
                println("Error handling client: ${e.message}")
            } finally {
                socket.close()
                println("Client disconnected: ${socket.inetAddress.hostAddress}:${socket.port}")
            }
        }
    }
}

fun runScheduled(delay: Duration, task: () -> Unit) {
    scheduledThreadPool.schedule({
        val startTime = Instant.now()
        println("Scheduled task started at $startTime")
        task()
        val elapsed = Duration.between(startTime, Instant.now())
        println("Scheduled task completed in $elapsed")
        runScheduled(delay, task)
    }, delay.toMillis(), TimeUnit.MILLISECONDS)
}
