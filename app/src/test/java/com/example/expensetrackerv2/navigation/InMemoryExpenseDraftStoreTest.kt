package com.example.expensetrackerv2.navigation

import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDraft
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.navigation.contract.InMemoryExpenseDraftStore
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryExpenseDraftStoreTest {

    @Test
    fun consume_whenEmpty_returnsNull() {
        val store = InMemoryExpenseDraftStore()

        assertNull(store.consume())
    }

    @Test
    fun setAndConsume_returnsDraftOnceAndClearsStore() {
        val store = InMemoryExpenseDraftStore()
        val draft = ExpenseDraft(
            title = "Coffee",
            price = Price.of("14.50"),
            type = Expense.Type.Outgo,
            date = ExpenseDate.of(LocalDate.of(2026, 4, 1)),
            categoryId = Id.new(),
            place = "Roastery",
            description = "Flat white",
        )

        store.set(draft)

        assertEquals(draft, store.consume())
        assertNull(store.consume())
    }

    @Test
    fun set_overwritesPreviousUnconsumedDraft() {
        val store = InMemoryExpenseDraftStore()
        val first = ExpenseDraft(title = "First")
        val second = ExpenseDraft(title = "Second", price = Price.of("25.00"))

        store.set(first)
        store.set(second)

        assertEquals(second, store.consume())
        assertNull(store.consume())
    }
}
