package course.work.common.protocol.command

class GetStatusCommand : Command {
    override fun commandType(): CommandType = CommandType.GET_STATUS
}
