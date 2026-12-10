package com.github.pploszczyca.expensetrackerv2.common_kotlin.extensions

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

inline fun <T> MutableStateFlow<T>.updateTransform(transform: T.() -> T) {
    update { it.transform() }
}