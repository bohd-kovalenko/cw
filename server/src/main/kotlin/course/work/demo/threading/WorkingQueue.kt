package course.work.demo.threading

import java.util.*
import java.util.concurrent.locks.Condition
import java.util.concurrent.locks.Lock
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock

class WorkingQueue<T : Comparable<T>>(
    internal val queue: Queue<Task<T>>,
    internal val lock: Lock = ReentrantLock(),
    internal val condition: Condition = lock.newCondition(),
    var state: ThreadPoolState = ThreadPoolState.ACTIVE,
    internal var id: String = UUID.randomUUID().toString()
) : Comparable<WorkingQueue<T>> {
    val averageLoad: MutableList<Int> = mutableListOf()

    fun pushTask(task: Task<T>) {
        lock.withLock {
            if (state != ThreadPoolState.SHUTDOWN) {
                averageLoad.add(queue.size)
                queue.offer(task)
                if (state == ThreadPoolState.ACTIVE) {
                    condition.signalAll()
                }
            }
        }
    }

    override fun compareTo(other: WorkingQueue<T>): Int {
        return queue.size.compareTo(other.queue.size)
    }
}
