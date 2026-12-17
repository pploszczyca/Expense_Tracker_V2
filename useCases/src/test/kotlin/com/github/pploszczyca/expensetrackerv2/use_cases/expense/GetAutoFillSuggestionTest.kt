package com.github.pploszczyca.expensetrackerv2.use_cases.expense

import com.github.pploszczyca.expensetrackerv2.common_test.CustomBehaviorSpec
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.usecases.repositories.ExpenseRepository
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

class GetAutoFillSuggestionTest : CustomBehaviorSpec({
    getAutoFillSuggestionTest()
})

private fun BehaviorSpec.getAutoFillSuggestionTest() {
    coroutineTestScope = true

    val repository: ExpenseRepository = mockk()

    fun tested(): GetAutoFillSuggestion = GetAutoFillSuggestion(
        repository = repository,
    )

    Given("Blank title input") {
        When("byTitle is called with whitespace") {
            val actual = tested().byTitle("   ")

            Then("it returns null without querying repository") {
                actual shouldBe null
                coVerify(exactly = 0) { repository.findLatestAutoFillByTitle(any()) }
            }
        }
    }

    Given("Non-blank title with surrounding whitespace") {
        val suggestion = ExpenseAutoFillSuggestion(
            categoryId = Id.new(),
            place = "Cafe",
            type = Expense.Type.Outgo,
        )
        coEvery { repository.findLatestAutoFillByTitle("Coffee") } returns suggestion

        When("byTitle is called") {
            val actual = tested().byTitle("  Coffee  ")

            Then("it trims title, queries repository, and returns the suggestion") {
                actual shouldBe suggestion
                coVerify(exactly = 1) { repository.findLatestAutoFillByTitle("Coffee") }
            }
        }
    }

    Given("Title not found in repository") {
        coEvery { repository.findLatestAutoFillByTitle("Unknown") } returns null

        When("byTitle is called") {
            val actual = tested().byTitle("Unknown")

            Then("it returns null") {
                actual shouldBe null
                coVerify(exactly = 1) { repository.findLatestAutoFillByTitle("Unknown") }
            }
        }
    }

    Given("Blank place input") {
        When("byPlace is called with empty string") {
            val actual = tested().byPlace("")

            Then("it returns null without querying repository") {
                actual shouldBe null
                coVerify(exactly = 0) { repository.findLatestAutoFillByPlace(any()) }
            }
        }
    }

    Given("Non-blank place with surrounding whitespace") {
        val suggestion = ExpenseAutoFillSuggestion(
            categoryId = Id.new(),
            place = "Biedronka",
            type = Expense.Type.Outgo,
        )
        coEvery { repository.findLatestAutoFillByPlace("Biedronka") } returns suggestion

        When("byPlace is called") {
            val actual = tested().byPlace("  Biedronka\t")

            Then("it trims place, queries repository, and returns the suggestion") {
                actual shouldBe suggestion
                coVerify(exactly = 1) { repository.findLatestAutoFillByPlace("Biedronka") }
            }
        }
    }

    Given("Place not found in repository") {
        coEvery { repository.findLatestAutoFillByPlace("Unknown") } returns null

        When("byPlace is called") {
            val actual = tested().byPlace("Unknown")

            Then("it returns null") {
                actual shouldBe null
                coVerify(exactly = 1) { repository.findLatestAutoFillByPlace("Unknown") }
            }
        }
    }
}
