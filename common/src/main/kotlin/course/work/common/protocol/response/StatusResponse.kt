package course.work.common.protocol.response

data class StatusResponse(
    val indexSize: Int = 0,
    val serverUptime: Long = 0,
    val threadPoolSize: Int = 0,
    val lastRebuildDurationMs: Long? = null
) : Response
