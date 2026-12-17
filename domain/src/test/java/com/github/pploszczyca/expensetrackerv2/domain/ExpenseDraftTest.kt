package com.github.pploszczyca.expensetrackerv2.domain

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class ExpenseDraftTest : BehaviorSpec({

    Given("An empty ExpenseDraft with default values") {
        val draft = ExpenseDraft()

        Then("all fields default to null and hasDetails is false") {
            draft.title shouldBe null
            draft.price shouldBe null
            draft.type shouldBe null
            draft.date shouldBe null
            draft.categoryId shouldBe null
            draft.place shouldBe null
            draft.description shouldBe null
            draft.hasDetails shouldBe false
        }
    }

    Given("An ExpenseDraft with blank place and description") {
        val draft = ExpenseDraft(
            title = "Coffee",
            price = Price.of("12.50"),
            place = "   ",
            description = "\t\n ",
        )

        Then("hasDetails is false") {
            draft.hasDetails shouldBe false
        }
    }

    Given("An ExpenseDraft with non-blank place and null description") {
        val draft = ExpenseDraft(
            place = "Cafe",
            description = null,
        )

        Then("hasDetails is true") {
            draft.hasDetails shouldBe true
        }
    }

    Given("An ExpenseDraft with blank place and non-blank description") {
        val draft = ExpenseDraft(
            place = " ",
            description = "Morning espresso",
        )

        Then("hasDetails is true") {
            draft.hasDetails shouldBe true
        }
    }

    Given("An ExpenseDraft with both place and description non-blank") {
        val draft = ExpenseDraft(
            place = "Cafe",
            description = "Morning espresso",
        )

        Then("hasDetails is true") {
            draft.hasDetails shouldBe true
        }
    }
})
