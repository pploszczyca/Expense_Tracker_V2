package com.github.pploszczyca.expensetrackerv2.common_ui.auto_complite_text_field

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe

class AutoCompleteSuggestionsFilterTest : BehaviorSpec({

    Given("a list of suggestions") {
        val suggestions = listOf(
            "Coffee",
            "Coffee Shop",
            "Iced coffee",
            "Coffee Beans",
            "Morning Coffee",
            "Specialty Coffee",
            "Coffee Subscription",
            "Filter Coffee",
            "Tea",
        )

        When("the dropdown is hidden") {
            val result = filterAutoCompleteSuggestions(
                suggestionsInput = suggestions,
                query = "coffee",
                isDropdownVisible = false,
            )

            Then("it returns an empty list") {
                result shouldBe emptyList()
            }
        }

        When("the query is empty") {
            val result = filterAutoCompleteSuggestions(
                suggestionsInput = suggestions,
                query = "",
                isDropdownVisible = true,
            )

            Then("it returns an empty list") {
                result shouldBe emptyList()
            }
        }

        When("the query is whitespace only") {
            val result = filterAutoCompleteSuggestions(
                suggestionsInput = suggestions,
                query = "   ",
                isDropdownVisible = true,
            )

            Then("it returns an empty list") {
                result shouldBe emptyList()
            }
        }

        When("the query matches substrings with different casing and also has an exact match ignoring case") {
            val result = filterAutoCompleteSuggestions(
                suggestionsInput = suggestions,
                query = "coffee",
                isDropdownVisible = true,
            )

            Then("DEFAULT_MAX_SUGGESTIONS is 6") {
                DEFAULT_MAX_SUGGESTIONS shouldBe 6
            }

            Then("it matches case-insensitively, excludes exact match ignoring case, preserves order, and caps at DEFAULT_MAX_SUGGESTIONS") {
                result shouldBe listOf(
                    "Coffee Shop",
                    "Iced coffee",
                    "Coffee Beans",
                    "Morning Coffee",
                    "Specialty Coffee",
                    "Coffee Subscription",
                )
            }
        }

        When("a custom maxSuggestions limit is provided") {
            val result = filterAutoCompleteSuggestions(
                suggestionsInput = suggestions,
                query = "coffee",
                isDropdownVisible = true,
                maxSuggestions = 2,
            )

            Then("it caps the returned suggestions at the custom limit") {
                result shouldBe listOf(
                    "Coffee Shop",
                    "Iced coffee",
                )
            }
        }

        When("maxSuggestions is zero") {
            val result = filterAutoCompleteSuggestions(
                suggestionsInput = suggestions,
                query = "coffee",
                isDropdownVisible = true,
                maxSuggestions = 0,
            )

            Then("it returns an empty list") {
                result shouldBe emptyList()
            }
        }

        When("maxSuggestions is negative") {
            val result = filterAutoCompleteSuggestions(
                suggestionsInput = suggestions,
                query = "coffee",
                isDropdownVisible = true,
                maxSuggestions = -3,
            )

            Then("it returns an empty list") {
                result shouldBe emptyList()
            }
        }
    }
})
