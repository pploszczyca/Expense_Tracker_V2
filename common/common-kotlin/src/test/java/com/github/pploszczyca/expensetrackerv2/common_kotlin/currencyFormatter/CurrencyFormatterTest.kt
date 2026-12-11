package com.github.pploszczyca.expensetrackerv2.common_kotlin.currencyFormatter

import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.data.forAll
import io.kotest.data.row
import io.kotest.matchers.shouldBe
import java.math.BigDecimal

class CurrencyFormatterTest : BehaviorSpec({

    val currencyFormatter = CurrencyFormatter()

    Given("Currency formatter") {
        When("format is called with valid decimal inputs") {
            forAll(
                row("1", BigDecimal("1.00")),
                row("0.1", BigDecimal("0.10")),
                row("0.01", BigDecimal("0.01")),
                row("15,5", BigDecimal("15.50")),
                row("12.", BigDecimal("12.00")),
                row("12.345", BigDecimal("12.35")),
                row(".5", BigDecimal("0.50")),
            ) { amount, expected ->
                Then("formats '$amount' as $expected") {
                    currencyFormatter.format(amount) shouldBe expected
                }
            }
        }

        When("format is called with invalid or empty inputs") {
            forAll(
                row("", BigDecimal("0.00")),
                row("   ", BigDecimal("0.00")),
                row(".", BigDecimal("0.00")),
                row("abc", BigDecimal("0.00")),
                row("-5", BigDecimal("0.00")),
            ) { amount, expected ->
                Then("safely falls back to $expected for '$amount'") {
                    currencyFormatter.format(amount) shouldBe expected
                }
            }
        }

        When("sanitizeInput is called") {
            forAll(
                row("", ""),
                row("1", "1"),
                row("15,5", "15.5"),
                row("15.509", "15.50"),
                row("12.3.4", "12.34"),
                row(".5", "0.5"),
                row(".", "0."),
                row("007", "7"),
                row("00", "0"),
                row("00.5", "0.5"),
                row("0", "0"),
                row("0.", "0."),
                row("12a,3b4", "12.34"),
                row("-5", "5"),
                row("1234567890.12", "123456789.12"),
                row("abc", ""),
                row(",5", "0.5"),
                row(",", "0."),
            ) { raw, expected ->
                Then("sanitizes '$raw' to '$expected'") {
                    currencyFormatter.sanitizeInput(raw) shouldBe expected
                }
            }
        }

        When("parseOrNull is called") {
            forAll(
                row<String, BigDecimal?>("", null),
                row<String, BigDecimal?>("   ", null),
                row<String, BigDecimal?>(".", null),
                row<String, BigDecimal?>("abc", null),
                row<String, BigDecimal?>("-5", null),
                row<String, BigDecimal?>("0", BigDecimal("0.00")),
                row<String, BigDecimal?>("0.1", BigDecimal("0.10")),
                row<String, BigDecimal?>("15,5", BigDecimal("15.50")),
                row<String, BigDecimal?>("12.", BigDecimal("12.00")),
                row<String, BigDecimal?>("12.34", BigDecimal("12.34")),
                row<String, BigDecimal?>(".5", BigDecimal("0.50")),
            ) { input, expected ->
                Then("parses '$input' as $expected") {
                    currencyFormatter.parseOrNull(input) shouldBe expected
                }
            }
        }
    }
})