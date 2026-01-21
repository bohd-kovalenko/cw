package course.work.common.protocol.command

class RebuildIndexCommand : Command {
    override fun commandType(): CommandType = CommandType.REBUILD_INDEX
}
