package course.work.common.protocol.response

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes(
    JsonSubTypes.Type(value = SearchResponse::class, name = "SEARCH"),
    JsonSubTypes.Type(value = StatusResponse::class, name = "STATUS"),
    JsonSubTypes.Type(value = RebuildResponse::class, name = "REBUILD"),
    JsonSubTypes.Type(value = ErrorResponse::class, name = "ERROR")
)
interface Response
