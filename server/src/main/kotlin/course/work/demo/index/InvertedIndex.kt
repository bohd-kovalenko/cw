package course.work.demo.index

interface InvertedIndex<T> {
    fun findLink(text: String): Set<T>

    fun addDocument(documentKey: T, terms: List<String>)

    fun size(): Int
}