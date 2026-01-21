package course.work.demo.http

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import course.work.common.protocol.command.GetStatusCommand
import course.work.common.protocol.command.RebuildIndexCommand
import course.work.common.protocol.command.SearchCommand
import course.work.demo.handler.Handler
import java.net.Socket
import java.net.SocketTimeoutException

class HttpHandler(private val commandHandler: Handler) {

    private companion object {
        const val SOCKET_TIMEOUT_MS = 30_000
    }

    private val jsonMapper: ObjectMapper = ObjectMapper().apply {
        registerModule(KotlinModule.Builder().build())
    }

    fun handle(socket: Socket) {
        socket.soTimeout = SOCKET_TIMEOUT_MS

        val inputStream = socket.getInputStream()
        val outputStream = socket.getOutputStream()

        val response = try {
            val request = HttpRequest.parse(inputStream)
            println("HTTP ${request.method} ${request.path}")
            routeRequest(request)
        } catch (e: SocketTimeoutException) {
            println("HTTP socket timeout - client didn't send request in time")
            return
        } catch (e: HttpParseException) {
            println("HTTP parse error: ${e.message}")
            HttpResponse.badRequest(e.message ?: "Invalid HTTP request")
        } catch (e: Exception) {
            println("HTTP handler error: ${e.message}")
            HttpResponse.internalServerError(e.message ?: "Internal server error")
        }

        response.writeTo(outputStream)
    }

    private fun routeRequest(request: HttpRequest): HttpResponse {
        if (request.method == HttpMethod.OPTIONS) {
            return HttpResponse.ok()
        }

        val path = request.getPathWithoutQuery()

        return when {
            path == "/search" && request.method == HttpMethod.GET -> handleSearch(request)
            path == "/status" && request.method == HttpMethod.GET -> handleStatus()
            path == "/rebuild" && request.method == HttpMethod.POST -> handleRebuild()
            path == "/" && request.method == HttpMethod.GET -> handleRoot()
            else -> HttpResponse.notFound("Endpoint not found: ${request.method} $path")
        }
    }

    private fun handleRoot(): HttpResponse {
        val endpoints = """
            {
                "endpoints": {
                    "GET /": "This help message",
                    "GET /search?q=<query>": "Search the index for a term",
                    "GET /status": "Get server status",
                    "POST /rebuild": "Trigger index rebuild"
                }
            }
        """.trimIndent()
        return HttpResponse.json(endpoints)
    }

    private fun handleSearch(request: HttpRequest): HttpResponse {
        val query = request.getQueryParams()["q"]
            ?: return HttpResponse.badRequest("Missing required query parameter: q")

        if (query.isBlank()) {
            return HttpResponse.badRequest("Query parameter 'q' cannot be empty")
        }

        val command = SearchCommand(query)
        val response = commandHandler.processCommand(command)
        val json = jsonMapper.writeValueAsString(response)
        return HttpResponse.json(json)
    }

    private fun handleStatus(): HttpResponse {
        val command = GetStatusCommand()
        val response = commandHandler.processCommand(command)
        val json = jsonMapper.writeValueAsString(response)
        return HttpResponse.json(json)
    }

    private fun handleRebuild(): HttpResponse {
        val command = RebuildIndexCommand()
        val response = commandHandler.processCommand(command)
        val json = jsonMapper.writeValueAsString(response)
        return HttpResponse.json(json)
    }
}
