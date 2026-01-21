package course.work.demo.index

import course.work.demo.PathSupplier
import course.work.demo.threading.DefaultThreadPool
import course.work.demo.threading.Task
import java.io.File
import java.time.Instant

class IndexFactory(
    private val queueCount: Int = 2,
    private val threadsPerQueue: Int = maxOf(1, Runtime.getRuntime().availableProcessors() / 2)
) {

    private companion object {
        val stopwords = setOf(
            "the", "a", "an", "is", "are", "was", "were",
            "in", "on", "at", "to", "for", "of", "and", "or"
        )
    }

    fun constructIndex(pathSupplier: PathSupplier): InvertedIndex<String> {
        val index = ThreadSafeInvertedIndex()
        val threadPool = DefaultThreadPool<Int>(queueCount, threadsPerQueue)

        pathSupplier.forEach { path ->
            val task = Task(
                weight = 0,
                creationTime = Instant.now(),
                execute = { processFile(index, path.toFile()) }
            )
            threadPool.execute(task)
        }

        threadPool.shutdown()
        threadPool.awaitTermination()

        return index
    }

    private fun processFile(index: InvertedIndex<String>, file: File) {
        val terms = preprocessText(file.readText())
        index.addDocument(file.name, terms)
    }

    private fun preprocessText(text: String): List<String> {
        return text.lowercase()
            .split(Regex("[\\s\\p{Punct}]+"))
            .filter { it.isNotBlank() }
            .filter { it !in stopwords }
            .map { stem(it) }
            .filter { it.length >= 2 }
    }

    private fun stem(word: String): String {
        return word
            .removeSuffix("ing")
            .removeSuffix("ed")
            .removeSuffix("ly")
            .removeSuffix("s")
    }
}