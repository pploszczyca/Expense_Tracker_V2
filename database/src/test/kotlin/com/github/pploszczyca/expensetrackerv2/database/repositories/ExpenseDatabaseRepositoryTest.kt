package com.github.pploszczyca.expensetrackerv2.database.repositories

import com.github.pploszczyca.expensetrackerv2.database.database.ExpenseDao
import com.github.pploszczyca.expensetrackerv2.database.models.ExpenseEntity
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.AutoFillMatchRow
import com.github.pploszczyca.expensetrackerv2.database.models.view_models.ExpensePresetRow
import com.github.pploszczyca.expensetrackerv2.database.repositories.mappers.ExpenseMapper
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.math.BigDecimal

class ExpenseDatabaseRepositoryTest : BehaviorSpec({
    isolationMode = IsolationMode.InstancePerLeaf

    val dao: ExpenseDao = mockk()
    val repository = ExpenseDatabaseRepository(dao = dao)

    Given("Distinct titles from DAO") {
        val titles = listOf("Groceries", "Coffee")
        coEvery { dao.getDistinctTitles() } returns titles

        When("getDistinctTitles is called") {
            val actual = repository.getDistinctTitles()

            Then("it delegates to dao.getDistinctTitles without calling getExpensesWithCategory") {
                actual shouldBe titles
                coVerify(exactly = 1) { dao.getDistinctTitles() }
                coVerify(exactly = 0) { dao.getExpensesWithCategory() }
            }
        }
    }

    Given("Distinct places from DAO") {
        val places = listOf("Supermarket", "Cafe")
        coEvery { dao.getDistinctPlaces() } returns places

        When("getDistinctPlaces is called") {
            val actual = repository.getDistinctPlaces()

            Then("it delegates to dao.getDistinctPlaces without calling getExpensesWithCategory") {
                actual shouldBe places
                coVerify(exactly = 1) { dao.getDistinctPlaces() }
                coVerify(exactly = 0) { dao.getExpensesWithCategory() }
            }
        }
    }

    Given("AutoFill match by title in DAO") {
        val categoryId = Id.new()
        coEvery { dao.getLatestMatchByTitle("Coffee") } returns AutoFillMatchRow(
            categoryId = categoryId.toString(),
            place = "Cafe",
            type = ExpenseEntity.Type.OUTGO,
        )
        coEvery { dao.getLatestMatchByTitle("Bonus") } returns AutoFillMatchRow(
            categoryId = null,
            place = "   ",
            type = ExpenseEntity.Type.INCOME,
        )
        coEvery { dao.getLatestMatchByTitle("Missing") } returns null

        When("findLatestAutoFillByTitle finds a match with category and place") {
            val actual = repository.findLatestAutoFillByTitle("Coffee")

            Then("it maps categoryId, place, and type to domain") {
                actual shouldBe ExpenseAutoFillSuggestion(
                    categoryId = categoryId,
                    place = "Cafe",
                    type = Expense.Type.Outgo,
                )
                coVerify(exactly = 1) { dao.getLatestMatchByTitle("Coffee") }
            }
        }

        When("findLatestAutoFillByTitle finds a match with blank place and null category") {
            val actual = repository.findLatestAutoFillByTitle("Bonus")

            Then("it normalizes blank place to null and maps Income") {
                actual shouldBe ExpenseAutoFillSuggestion(
                    categoryId = null,
                    place = null,
                    type = Expense.Type.Income,
                )
            }
        }

        When("findLatestAutoFillByTitle finds no match") {
            val actual = repository.findLatestAutoFillByTitle("Missing")

            Then("it returns null") {
                actual shouldBe null
            }
        }
    }

    Given("AutoFill match by place in DAO") {
        val categoryId = Id.new()
        coEvery { dao.getLatestMatchByPlace("Biedronka") } returns AutoFillMatchRow(
            categoryId = categoryId.toString(),
            place = "Biedronka",
            type = ExpenseEntity.Type.OUTGO,
        )
        coEvery { dao.getLatestMatchByPlace("Missing") } returns null

        When("findLatestAutoFillByPlace finds a match") {
            val actual = repository.findLatestAutoFillByPlace("Biedronka")

            Then("it maps the row to ExpenseAutoFillSuggestion") {
                actual shouldBe ExpenseAutoFillSuggestion(
                    categoryId = categoryId,
                    place = "Biedronka",
                    type = Expense.Type.Outgo,
                )
                coVerify(exactly = 1) { dao.getLatestMatchByPlace("Biedronka") }
            }
        }

        When("findLatestAutoFillByPlace finds no match") {
            val actual = repository.findLatestAutoFillByPlace("Missing")

            Then("it returns null") {
                actual shouldBe null
            }
        }
    }

    Given("Top expense presets from DAO") {
        val categoryId = Id.new()
        coEvery { dao.getTopExpensePresets(5) } returns listOf(
            ExpensePresetRow(
                title = "Coffee",
                price = BigDecimal("14.50"),
                type = ExpenseEntity.Type.OUTGO,
                categoryId = categoryId.toString(),
                place = "Cafe",
                usageCount = 4,
            ),
            ExpensePresetRow(
                title = "Salary",
                price = BigDecimal("5000.00"),
                type = ExpenseEntity.Type.INCOME,
                categoryId = null,
                place = "  ",
                usageCount = 2,
            ),
        )

        When("getTopPresets is called") {
            val actual = repository.getTopPresets(limit = 5)

            Then("it maps rows to ExpensePreset and normalizes blank place to null") {
                actual shouldBe listOf(
                    ExpensePreset(
                        title = "Coffee",
                        price = Price.of("14.50"),
                        type = Expense.Type.Outgo,
                        categoryId = categoryId,
                        place = "Cafe",
                        usageCount = 4,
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
                coVerify(exactly = 1) { dao.getTopExpensePresets(5) }
            }
        }
    }

    Given("ExpenseMapper mapping AutoFillMatchRow and ExpensePresetRow") {
        val mapper = ExpenseMapper()
        val categoryId = Id.new()

        When("toDomainModel maps AutoFillMatchRow") {
            val mappedOutgo = mapper.toDomainModel(
                AutoFillMatchRow(
                    categoryId = categoryId.toString(),
                    place = "Cafe",
                    type = ExpenseEntity.Type.OUTGO,
                ),
            )
            val mappedIncome = mapper.toDomainModel(
                AutoFillMatchRow(
                    categoryId = null,
                    place = "   ",
                    type = ExpenseEntity.Type.INCOME,
                ),
            )

            Then("it maps categoryId, normalizes blank place, and maps type") {
                mappedOutgo shouldBe ExpenseAutoFillSuggestion(
                    categoryId = categoryId,
                    place = "Cafe",
                    type = Expense.Type.Outgo,
                )
                mappedIncome shouldBe ExpenseAutoFillSuggestion(
                    categoryId = null,
                    place = null,
                    type = Expense.Type.Income,
                )
            }
        }

        When("toDomainModel maps ExpensePresetRow") {
            val mappedOutgo = mapper.toDomainModel(
                ExpensePresetRow(
                    title = "Coffee",
                    price = BigDecimal("14.50"),
                    type = ExpenseEntity.Type.OUTGO,
                    categoryId = categoryId.toString(),
                    place = "Cafe",
                    usageCount = 3,
                ),
            )
            val mappedIncome = mapper.toDomainModel(
                ExpensePresetRow(
                    title = "Bonus",
                    price = BigDecimal("1000.00"),
                    type = ExpenseEntity.Type.INCOME,
                    categoryId = null,
                    place = "",
                    usageCount = 1,
                ),
            )

            Then("it maps fields, normalizes blank place, and maps type") {
                mappedOutgo shouldBe ExpensePreset(
                    title = "Coffee",
                    price = Price.of("14.50"),
                    type = Expense.Type.Outgo,
                    categoryId = categoryId,
                    place = "Cafe",
                    usageCount = 3,
                )
                mappedIncome shouldBe ExpensePreset(
                    title = "Bonus",
                    price = Price.of("1000.00"),
                    type = Expense.Type.Income,
                    categoryId = null,
                    place = null,
                    usageCount = 1,
                )
            }
        }
    }

    Given("ExpenseDatabaseRepository with injected ExpenseMapper") {
        val mapper: ExpenseMapper = mockk()
        val repoWithMockMapper = ExpenseDatabaseRepository(dao = dao, expenseMapper = mapper)
        val autoFillRow = AutoFillMatchRow(
            categoryId = null,
            place = "Cafe",
            type = ExpenseEntity.Type.OUTGO,
        )
        val mappedAutoFill = ExpenseAutoFillSuggestion(
            categoryId = null,
            place = "Cafe",
            type = Expense.Type.Outgo,
        )
        val presetRow = ExpensePresetRow(
            title = "Coffee",
            price = BigDecimal("12.00"),
            type = ExpenseEntity.Type.OUTGO,
            categoryId = null,
            place = "Cafe",
            usageCount = 2,
        )
        val mappedPreset = ExpensePreset(
            title = "Coffee",
            price = Price.of("12.00"),
            type = Expense.Type.Outgo,
            categoryId = null,
            place = "Cafe",
            usageCount = 2,
        )

        coEvery { dao.getLatestMatchByTitle("Coffee") } returns autoFillRow
        coEvery { dao.getLatestMatchByPlace("Cafe") } returns autoFillRow
        coEvery { dao.getTopExpensePresets(3) } returns listOf(presetRow)
        every { mapper.toDomainModel(autoFillRow) } returns mappedAutoFill
        every { mapper.toDomainModel(presetRow) } returns mappedPreset

        When("auto-fill and preset repository methods are called") {
            val byTitle = repoWithMockMapper.findLatestAutoFillByTitle("Coffee")
            val byPlace = repoWithMockMapper.findLatestAutoFillByPlace("Cafe")
            val presets = repoWithMockMapper.getTopPresets(3)

            Then("it delegates mapping to expenseMapper.toDomainModel") {
                byTitle shouldBe mappedAutoFill
                byPlace shouldBe mappedAutoFill
                presets shouldBe listOf(mappedPreset)
                verify(exactly = 2) { mapper.toDomainModel(autoFillRow) }
                verify(exactly = 1) { mapper.toDomainModel(presetRow) }
            }
        }
    }
})
