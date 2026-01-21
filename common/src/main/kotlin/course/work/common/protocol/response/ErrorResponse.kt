package course.work.common.protocol.response

data class ErrorResponse(
    val message: String = ""
) : Response
