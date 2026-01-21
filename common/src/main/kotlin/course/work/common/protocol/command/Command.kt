package course.work.common.protocol.command

import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes(
    JsonSubTypes.Type(value = SearchCommand::class, name = "SEARCH"),
    JsonSubTypes.Type(value = GetStatusCommand::class, name = "GET_STATUS"),
    JsonSubTypes.Type(value = RebuildIndexCommand::class, name = "REBUILD_INDEX"),
    JsonSubTypes.Type(value = ErrorCommand::class, name = "ERROR")
)
interface Command {
    fun commandType(): CommandType
}
