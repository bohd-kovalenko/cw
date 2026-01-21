package course.work.common.protocol.command

class ErrorCommand : Command {
    override fun commandType(): CommandType = CommandType.ERROR
}
