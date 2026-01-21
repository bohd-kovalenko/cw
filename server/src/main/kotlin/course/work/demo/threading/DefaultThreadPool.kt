package course.work.demo.threading

import java.util.*
import kotlin.concurrent.withLock

class DefaultThreadPool<T : Comparable<T>>(
    private val queueCount: Int = DEFAULT_QUEUE_COUNT,
    private val threadsPerQueue: Int = DEFAULT_THREADS_PER_QUEUE
) : ThreadPool<T> {

    private companion object {
        const val DEFAULT_QUEUE_COUNT = 2
        val DEFAULT_THREADS_PER_QUEUE = maxOf(1, Runtime.getRuntime().availableProcessors() / 2)
    }

    private val queueMap: Map<WorkingQueue<T>, List<WorkingThread<T>>> = initQueues(queueCount, threadsPerQueue)
    private var state = ThreadPoolState.ACTIVE

    @Synchronized
    override fun execute(task: Task<T>) {
        if (state !== ThreadPoolState.SHUTDOWN) {
            val leastLoadedQueue = queues().minWith(compareBy { it })
            leastLoadedQueue.pushTask(task)
            println("Task added to queue: ${leastLoadedQueue.id}, current queue size = ${leastLoadedQueue.queue.size}")
        }
    }

    @Synchronized
    override fun shutdown(force: Boolean) {
        changeState(ThreadPoolState.SHUTDOWN)
        queues().forEach { queue ->
            queue.lock.withLock {
                queue.condition.signalAll()
            }
        }
        if (force) {
            workerThreads().forEach { thread ->
                runCatching { thread.interrupt() }
            }
        }
    }

    override fun awaitTermination() {
        workerThreads().forEach { it.join() }
    }

    @Synchronized
    override fun pause() {
        if (state === ThreadPoolState.ACTIVE) {
            changeState(ThreadPoolState.PAUSED)
        }
    }

    @Synchronized
    override fun resume() {
        if (state === ThreadPoolState.PAUSED) {
            changeState(ThreadPoolState.ACTIVE)
            queues().forEach { queue ->
                queue.lock.withLock {
                    queue.condition.signalAll()
                }
            }
        }
    }

    private fun initQueues(queueCount: Int, threadsPerQueue: Int) = (0..<queueCount)
        .map { _ -> WorkingQueue<T>(LinkedList()) }
        .associateWith { queue ->
            List(threadsPerQueue) { threadIndex ->
                val threadName = "Queue-${queue.id}-Thread-$threadIndex"
                WorkingThread(queue, threadName).apply { start() }
            }
        }

    private fun changeState(newState: ThreadPoolState) {
        state = newState
        queues().forEach { queue ->
            queue.state = newState
        }
    }

    private fun workerThreads() = queueMap.values.flatten()

    fun queues() = queueMap.keys

    fun totalThreadCount() = queueCount * threadsPerQueue
}
