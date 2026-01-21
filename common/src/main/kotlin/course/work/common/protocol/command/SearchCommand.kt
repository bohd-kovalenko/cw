package course.work.common.protocol.command

data class SearchCommand(
    val query: String = ""
) : Command {
    override fun commandType(): CommandType = CommandType.SEARCH
}
