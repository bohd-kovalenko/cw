package course.work.demo.http

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

data class HttpRequest(
    val method: HttpMethod,
    val path: String,
    val httpVersion: String,
    val headers: Map<String, String>,
    val body: String?
) {
    companion object {
        fun parse(inputStream: InputStream): HttpRequest {
            val reader = BufferedReader(InputStreamReader(inputStream))

            val requestLine = reader.readLine()
                ?: throw HttpParseException("Empty request")

            val requestParts = requestLine.split(" ")
            if (requestParts.size < 3) {
                throw HttpParseException("Invalid request line: $requestLine")
            }

            val method = try {
                HttpMethod.valueOf(requestParts[0].uppercase())
            } catch (e: IllegalArgumentException) {
                throw HttpParseException("Unsupported HTTP method: ${requestParts[0]}")
            }

            val path = requestParts[1]
            val httpVersion = requestParts[2]

            val headers = mutableMapOf<String, String>()
            var line: String?
            while (reader.readLine().also { line = it } != null && line!!.isNotEmpty()) {
                val colonIndex = line!!.indexOf(':')
                if (colonIndex > 0) {
                    val headerName = line!!.substring(0, colonIndex).trim().lowercase()
                    val headerValue = line!!.substring(colonIndex + 1).trim()
                    headers[headerName] = headerValue
                }
            }

            val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
            val body = if (contentLength > 0) {
                val bodyChars = CharArray(contentLength)
                var totalRead = 0
                while (totalRead < contentLength) {
                    val read = reader.read(bodyChars, totalRead, contentLength - totalRead)
                    if (read == -1) break
                    totalRead += read
                }
                String(bodyChars, 0, totalRead)
            } else {
                null
            }

            return HttpRequest(method, path, httpVersion, headers, body)
        }
    }

    fun getQueryParams(): Map<String, String> {
        val queryIndex = path.indexOf('?')
        if (queryIndex == -1) return emptyMap()

        val queryString = path.substring(queryIndex + 1)
        return queryString.split("&")
            .mapNotNull { param ->
                val eqIndex = param.indexOf('=')
                if (eqIndex > 0) {
                    val key = java.net.URLDecoder.decode(param.take(eqIndex), "UTF-8")
                    val value = java.net.URLDecoder.decode(param.substring(eqIndex + 1), "UTF-8")
                    key to value
                } else null
            }
            .toMap()
    }

    fun getPathWithoutQuery(): String {
        val queryIndex = path.indexOf('?')
        return if (queryIndex == -1) path else path.take(queryIndex)
    }
}

enum class HttpMethod {
    GET, POST, PUT, DELETE, PATCH, HEAD, OPTIONS
}

class HttpParseException(message: String) : Exception(message)