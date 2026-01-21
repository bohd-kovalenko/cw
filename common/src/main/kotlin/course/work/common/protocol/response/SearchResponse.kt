package course.work.common.protocol.response

data class SearchResponse(
    val query: String = "",
    val results: Set<String> = emptySet(),
    val resultCount: Int = 0
) : Response
