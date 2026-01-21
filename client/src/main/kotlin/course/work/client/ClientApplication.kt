package course.work.client

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import course.work.common.protocol.command.*
import course.work.common.protocol.response.*
import java.io.EOFException
import java.net.Socket
import java.net.SocketException
import java.net.SocketTimeoutException
import java.util.Scanner

const val SERVER_HOST = "localhost"
const val SERVER_PORT = 8085
const val READ_TIMEOUT_MS = 30000

private val jsonMapper: ObjectMapper = ObjectMapper().apply {
    disable(JsonParser.Feature.AUTO_CLOSE_SOURCE)
    registerModule(KotlinModule.Builder().build())
}

fun main() {
    println("Connecting to server at $SERVER_HOST:$SERVER_PORT...")

    val socket = try {
        Socket(SERVER_HOST, SERVER_PORT).apply {
            soTimeout = READ_TIMEOUT_MS
        }
    } catch (e: Exception) {
        println("Failed to connect to server: ${e.message}")
        return
    }

    socket.use {
        println("Connected to server")
        println()
        printHelp()

        val input = socket.getInputStream()
        val output = socket.getOutputStream()
        val scanner = Scanner(System.`in`)

        while (true) {
            print("\n> ")
            val line = scanner.nextLine().trim()

            if (line.isEmpty()) continue

            val parts = line.split(" ", limit = 2)
            val command: Command? = when (val commandName = parts[0].lowercase()) {
                "search" -> {
                    if (parts.size < 2) {
                        println("Usage: search <query>")
                        null
                    } else {
                        SearchCommand(parts[1])
                    }
                }
                "status" -> GetStatusCommand()
                "rebuild" -> RebuildIndexCommand()
                "help" -> {
                    printHelp()
                    null
                }
                "exit", "quit" -> {
                    println("Goodbye!")
                    return
                }
                else -> {
                    println("Unknown command: $commandName")
                    printHelp()
                    null
                }
            }

            if (command != null) {
                try {
                    val commandBytes = jsonMapper.writeValueAsBytes(command)
                    output.write(commandBytes)
                    output.flush()

                    val response = jsonMapper.readValue(input, Response::class.java)
                    printResponse(response)
                } catch (e: SocketTimeoutException) {
                    println("Error: Server response timed out")
                } catch (e: SocketException) {
                    println("Error: Connection lost - ${e.message}")
                    return
                } catch (e: EOFException) {
                    println("Error: Server closed the connection")
                    return
                } catch (e: Exception) {
                    println("Error: ${e.message}")
                }
            }
        }
    }
}

fun printHelp() {
    println("Available commands:")
    println("  search <query>  - Search for a term in the index")
    println("  status          - Get server status")
    println("  rebuild         - Trigger index rebuild")
    println("  help            - Show this help")
    println("  exit            - Exit the client")
}

fun printResponse(response: Response) {
    when (response) {
        is SearchResponse -> {
            println("Search results for '${response.query}':")
            println("Found ${response.resultCount} documents")
            if (response.results.isNotEmpty()) {
                response.results.take(10).forEach { println("  - $it") }
                if (response.resultCount > 10) {
                    println("  ... and ${response.resultCount - 10} more")
                }
            }
        }
        is StatusResponse -> {
            println("Server Status:")
            println("  Index size: ${response.indexSize} terms")
            println("  Uptime: ${response.serverUptime}ms")
            println("  Thread pool size: ${response.threadPoolSize}")
            val rebuildDuration = response.lastRebuildDurationMs
            if (rebuildDuration != null) {
                println("  Last rebuild duration: ${rebuildDuration}ms")
            } else {
                println("  Last rebuild duration: N/A")
            }
        }
        is RebuildResponse -> {
            println("Rebuild: ${response.message}")
            println("Success: ${response.success}")
            println("Duration: ${response.durationMs}ms")
        }
        is ErrorResponse -> {
            println("Error: ${response.message}")
        }
    }
}
