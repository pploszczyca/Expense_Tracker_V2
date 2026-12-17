package com.github.pploszczyca.expensetrackerv2.navigation.contract

import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDraft
import java.util.concurrent.atomic.AtomicReference

interface ExpenseDraftStore {
    fun set(draft: ExpenseDraft)
    fun consume(): ExpenseDraft?
}

class InMemoryExpenseDraftStore : ExpenseDraftStore {
    private val ref = AtomicReference<ExpenseDraft?>(null)

    override fun set(draft: ExpenseDraft) {
        ref.set(draft)
    }

    override fun consume(): ExpenseDraft? = ref.getAndSet(null)
}
