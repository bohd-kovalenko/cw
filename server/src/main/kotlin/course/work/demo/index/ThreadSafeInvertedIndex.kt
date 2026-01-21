package course.work.demo.index

import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

class ThreadSafeInvertedIndex : InvertedIndex<String> {

    private val index = mutableMapOf<String, MutableSet<String>>()
    private val lock = ReentrantReadWriteLock()

    override fun findLink(text: String): Set<String> {
        lock.read {
            return index[text]?.toSet() ?: emptySet()
        }
    }

    override fun addDocument(documentKey: String, terms: List<String>) {
        val localIndex = mutableMapOf<String, MutableSet<String>>()
        for (term in terms) {
            localIndex.getOrPut(term) { mutableSetOf() }.add(documentKey)
        }

        lock.write {
            for ((term, files) in localIndex) {
                index.getOrPut(term) { mutableSetOf() }.addAll(files)
            }
        }
    }

    override fun size(): Int {
        return index.size
    }
}
