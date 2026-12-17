package com.github.pploszczyca.expensetrackerv2.use_cases.expense

import com.github.pploszczyca.expensetrackerv2.common_test.CustomBehaviorSpec
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetQuickExpensePresets
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class GetQuickExpensePresetsTest : CustomBehaviorSpec({
    getQuickExpensePresetsTest()
})

private fun BehaviorSpec.getQuickExpensePresetsTest() {
    coroutineTestScope = true

    val repository: ExpenseRepository = mockk()

    fun tested(): GetQuickExpensePresets = GetQuickExpensePresets(
        repository = repository,
    )

    Given("Top presets in repository") {
        val presets = listOf(
            ExpensePreset(
                title = "Coffee",
                price = Price.of("12.00"),
                type = Expense.Type.Outgo,
                categoryId = Id.new(),
                place = "Cafe",
                usageCount = 5,
            ),
            ExpensePreset(
                title = "Salary",
                price = Price.of("5000.00"),
                type = Expense.Type.Income,
                categoryId = null,
                place = null,
                usageCount = 2,
            ),
        )
        coEvery { repository.getTopPresets(GetQuickExpensePresets.DEFAULT_LIMIT) } returns presets
        coEvery { repository.getTopPresets(3) } returns presets.take(1)

        When("GetQuickExpensePresets is invoked with default limit") {
            val actual = tested().invoke()

            Then("it uses DEFAULT_LIMIT of 5 and returns presets from repository") {
                GetQuickExpensePresets.DEFAULT_LIMIT shouldBe 5
                actual shouldBe presets
                coVerify(exactly = 1) { repository.getTopPresets(5) }
            }
        }

        When("GetQuickExpensePresets is invoked with explicit positive limit") {
            val actual = tested().invoke(limit = 3)

            Then("it delegates with that limit") {
                actual shouldBe presets.take(1)
                coVerify(exactly = 1) { repository.getTopPresets(3) }
            }
        }
    }

    Given("Non-positive limits") {
        When("invoked with zero") {
            val actual = tested().invoke(limit = 0)

            Then("it returns empty list without querying repository") {
                actual shouldBe emptyList()
                coVerify(exactly = 0) { repository.getTopPresets(any()) }
            }
        }

        When("invoked with negative limit") {
            val actual = tested().invoke(limit = -2)

            Then("it returns empty list without querying repository") {
                actual shouldBe emptyList()
                coVerify(exactly = 0) { repository.getTopPresets(any()) }
            }
        }
    }
}
