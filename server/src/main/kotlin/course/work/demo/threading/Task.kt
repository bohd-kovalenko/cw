package course.work.demo.threading

import java.time.Instant

data class Task<T : Comparable<T>>(
    val weight: T,
    val creationTime: Instant,
    val execute: () -> Unit
)
