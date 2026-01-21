package course.work.demo.handler

import java.io.FilterInputStream
import java.io.InputStream

class CountingInputStream(inputStream: InputStream) : FilterInputStream(inputStream) {
    private var bytesRead: Long = 0
    private var mark: Long = 0

    override fun read(): Int {
        val result = super.read()
        if (result != -1) {
            bytesRead++
        }
        return result
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        val result = super.read(b, off, len)
        if (result != -1) {
            bytesRead += result
        }
        return result
    }

    override fun skip(n: Long): Long {
        val result = super.skip(n)
        bytesRead += result
        return result
    }

    override fun mark(readlimit: Int) {
        super.mark(readlimit)
        mark = bytesRead
    }

    override fun reset() {
        super.reset()
        bytesRead = mark
    }

    fun getBytesRead(): Long = bytesRead

    fun resetCounter() {
        bytesRead = 0
        mark = 0
    }
}
