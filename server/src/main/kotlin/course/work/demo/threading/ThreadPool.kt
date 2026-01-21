package course.work.demo.threading

interface ThreadPool<T : Comparable<T>> {

    fun execute(task: Task<T>)

    fun shutdown(force: Boolean = false)

    fun awaitTermination()

    fun pause()

    fun resume()
}