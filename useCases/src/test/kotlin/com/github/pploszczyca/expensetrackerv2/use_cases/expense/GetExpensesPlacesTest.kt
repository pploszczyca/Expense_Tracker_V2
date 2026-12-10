package com.github.pploszczyca.expensetrackerv2.use_cases.expense

import com.github.pploszczyca.expensetrackerv2.common_test.CustomBehaviorSpec
import com.github.pploszczyca.expensetrackerv2.telemetry.spans.SpanContext
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesPlaces
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class GetExpensesPlacesTest : CustomBehaviorSpec({
    getExpensesPlacesTest()
})

context(_: SpanContext)
private fun BehaviorSpec.getExpensesPlacesTest() {
    coroutineTestScope = true

    val repository: ExpenseRepository = mockk()

    fun tested(): GetExpensesPlaces = GetExpensesPlaces(
        repository = repository,
    )

    Given("Distinct expense places in repository") {
        val places = listOf("Supermarket", "Cafe")
        coEvery { repository.getDistinctPlaces() } returns places

        When("GetExpensesPlaces is invoked") {
            val actual = tested().invoke()

            Then("it delegates to getDistinctPlaces without calling getAll") {
                actual shouldBe places
                coVerify(exactly = 1) { repository.getDistinctPlaces() }
                coVerify(exactly = 0) { repository.getAll() }
            }
        }
    }
}
