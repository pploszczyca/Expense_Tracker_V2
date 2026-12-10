package com.github.pploszczyca.expensetrackerv2.database.repositories

import com.github.pploszczyca.expensetrackerv2.database.database.ExpenseDao
import io.kotest.core.spec.IsolationMode
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk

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
})
