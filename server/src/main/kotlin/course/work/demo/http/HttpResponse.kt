package course.work.demo.http

import java.io.OutputStream

data class HttpResponse(
    val statusCode: HttpStatus,
    val headers: MutableMap<String, String> = mutableMapOf(),
    val body: String? = null
) {
    init {
        headers["Access-Control-Allow-Origin"] = "*"
        headers["Access-Control-Allow-Methods"] = "GET, POST, OPTIONS"
        headers["Access-Control-Allow-Headers"] = "Content-Type"

        if (body != null && !headers.containsKey("Content-Type")) {
            headers["Content-Type"] = "text/plain; charset=utf-8"
        }
        if (body != null) {
            headers["Content-Length"] = body.toByteArray(Charsets.UTF_8).size.toString()
        }
    }

    fun writeTo(outputStream: OutputStream) {
        val writer = outputStream.bufferedWriter(Charsets.UTF_8)

        writer.write("HTTP/1.1 ${statusCode.code} ${statusCode.reasonPhrase}\r\n")

        headers.forEach { (name, value) ->
            writer.write("$name: $value\r\n")
        }

        writer.write("\r\n")

        if (body != null) {
            writer.write(body)
        }

        writer.flush()
    }

    companion object {
        fun ok(body: String? = null, contentType: String = "text/plain; charset=utf-8"): HttpResponse {
            val headers = mutableMapOf<String, String>()
            if (body != null) {
                headers["Content-Type"] = contentType
            }
            return HttpResponse(HttpStatus.OK, headers, body)
        }

        fun json(body: String): HttpResponse {
            return ok(body, "application/json; charset=utf-8")
        }

        fun badRequest(message: String = "Bad Request"): HttpResponse {
            return HttpResponse(HttpStatus.BAD_REQUEST, mutableMapOf(), message)
        }

        fun notFound(message: String = "Not Found"): HttpResponse {
            return HttpResponse(HttpStatus.NOT_FOUND, mutableMapOf(), message)
        }

        fun internalServerError(message: String = "Internal Server Error"): HttpResponse {
            return HttpResponse(HttpStatus.INTERNAL_SERVER_ERROR, mutableMapOf(), message)
        }
    }
}

enum class HttpStatus(val code: Int, val reasonPhrase: String) {
    OK(200, "OK"),
    BAD_REQUEST(400, "Bad Request"),
    NOT_FOUND(404, "Not Found"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error"),
}
