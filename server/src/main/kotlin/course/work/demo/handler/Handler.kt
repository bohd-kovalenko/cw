package course.work.demo.handler

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import course.work.common.protocol.command.*
import course.work.common.protocol.response.*
import course.work.demo.index.IndexHolder
import java.io.BufferedInputStream
import java.net.Socket
import java.time.Instant

class Handler(
    private val indexHolder: IndexHolder,
    private val serverStartTime: Instant,
    private val threadPoolSize: Int
) {
    private companion object {
        val jsonMapper: ObjectMapper = ObjectMapper().apply {
            disable(JsonParser.Feature.AUTO_CLOSE_SOURCE)
            registerModule(KotlinModule.Builder().build())
        }
        const val PACKET_LENGTH_MARKER = 2
    }

    fun handle(socket: Socket) {
        val inputStream = CountingInputStream(BufferedInputStream(socket.getInputStream()))
        val outputStream = socket.getOutputStream()

        inputStream.mark(PACKET_LENGTH_MARKER)
        while (inputStream.read() != -1) {
            inputStream.reset()
            inputStream.resetCounter()

            val command = runCatching {
                jsonMapper.readValue(inputStream, Command::class.java)
            }.getOrElse {
                println("Failed to parse command: ${it.message}")
                ErrorCommand()
            }

            println("Received ${inputStream.getBytesRead()} bytes from client")

            val response = processCommand(command)
            val responseBytes = jsonMapper.writeValueAsBytes(response)

            println("Sending ${responseBytes.size} bytes back to client")
            outputStream.write(responseBytes)
            outputStream.flush()

            inputStream.mark(PACKET_LENGTH_MARKER)
        }
    }

    fun processCommand(command: Command): Response {
        return when (command.commandType()) {
            CommandType.SEARCH -> {
                val searchCommand = command as SearchCommand
                val query = searchCommand.query.trim().lowercase()

                if (query.isEmpty()) {
                    return ErrorResponse("Search query cannot be empty")
                }

                val index = indexHolder.getIndex()
                    ?: return ErrorResponse("Index is not ready yet")

                val results = index.findLink(query)
                SearchResponse(
                    query = query,
                    results = results,
                    resultCount = results.size
                )
            }

            CommandType.GET_STATUS -> {
                val index = indexHolder.getIndex()
                val indexSize = index?.size() ?: 0
                val uptime = java.time.Duration.between(serverStartTime, Instant.now()).toMillis()

                StatusResponse(
                    indexSize = indexSize,
                    serverUptime = uptime,
                    threadPoolSize = threadPoolSize,
                    lastRebuildDurationMs = indexHolder.getLastRebuildDurationMs()
                )
            }

            CommandType.REBUILD_INDEX -> {
                return try {
                    indexHolder.rebuildIndex()
                    val durationMs = indexHolder.getLastRebuildDurationMs() ?: 0
                    RebuildResponse(
                        message = "Index rebuild completed successfully",
                        success = true,
                        durationMs = durationMs
                    )
                } catch (e: Exception) {
                    RebuildResponse(
                        message = "Index rebuild failed: ${e.message}",
                        success = false,
                        durationMs = 0
                    )
                }
            }

            CommandType.ERROR -> {
                ErrorResponse("Invalid command received")
            }
        }
    }
}
