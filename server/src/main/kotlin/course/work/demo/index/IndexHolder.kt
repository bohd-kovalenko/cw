package course.work.demo.index

import course.work.demo.PathSupplier

class IndexHolder(
    private val targetDirectory: String,
    queueCount: Int = 2,
    threadsPerQueue: Int = maxOf(1, Runtime.getRuntime().availableProcessors() / 2)
) {

    private val indexFactory = IndexFactory(queueCount, threadsPerQueue)

    @Volatile
    private var currentIndex: InvertedIndex<String>? = null

    @Volatile
    private var lastRebuildDurationMs: Long? = null

    fun rebuildIndex() {
        val startTime = System.currentTimeMillis()
        val pathSupplier = PathSupplier(targetDirectory)
        currentIndex = indexFactory.constructIndex(pathSupplier)
        lastRebuildDurationMs = System.currentTimeMillis() - startTime
    }

    fun getIndex(): InvertedIndex<String>? = currentIndex

    fun getLastRebuildDurationMs(): Long? = lastRebuildDurationMs
}
