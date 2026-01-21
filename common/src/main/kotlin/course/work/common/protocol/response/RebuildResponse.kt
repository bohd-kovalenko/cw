package course.work.common.protocol.response

data class RebuildResponse(
    val message: String = "",
    val success: Boolean = false,
    val durationMs: Long = 0
) : Response
