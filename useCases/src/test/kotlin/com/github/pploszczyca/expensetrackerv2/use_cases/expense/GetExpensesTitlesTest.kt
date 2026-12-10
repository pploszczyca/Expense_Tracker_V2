package com.github.pploszczyca.expensetrackerv2.use_cases.expense

import com.github.pploszczyca.expensetrackerv2.common_test.CustomBehaviorSpec
import com.github.pploszczyca.expensetrackerv2.telemetry.spans.SpanContext
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesTitles
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class GetExpensesTitlesTest : CustomBehaviorSpec({
    getExpensesTitlesTest()
})

context(_: SpanContext)
private fun BehaviorSpec.getExpensesTitlesTest() {
    coroutineTestScope = true

    val repository: ExpenseRepository = mockk()

    fun tested(): GetExpensesTitles = GetExpensesTitles(
        repository = repository,
    )

    Given("Distinct expense titles in repository") {
        val titles = listOf("Groceries", "Coffee", "Rent")
        coEvery { repository.getDistinctTitles() } returns titles

        When("GetExpensesTitles is invoked") {
            val actual = tested().invoke()

            Then("it delegates to getDistinctTitles without calling getAll") {
                actual shouldBe titles
                coVerify(exactly = 1) { repository.getDistinctTitles() }
                coVerify(exactly = 0) { repository.getAll() }
            }
        }
    }
}
