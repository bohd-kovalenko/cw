package course.work.demo

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class PathSupplier(targetDirectory: String) : Iterator<Path> {

    private val files: List<Path> = Files.list(Paths.get(targetDirectory))
        .filter { Files.isRegularFile(it) }
        .toList()
    private var processedFilesCount = 0

    override fun hasNext(): Boolean {
        return processedFilesCount < files.size
    }

    override fun next(): Path {
        return files[processedFilesCount++]
    }
}