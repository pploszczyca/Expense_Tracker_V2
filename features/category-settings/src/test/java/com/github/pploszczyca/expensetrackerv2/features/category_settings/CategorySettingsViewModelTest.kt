package com.github.pploszczyca.expensetrackerv2.features.category_settings

import com.github.pploszczyca.expensetrackerv2.common_test.UnconfinedDispatcherProvider
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.category.DeleteCategory
import com.github.pploszczyca.expensetrackerv2.usecases.category.InsertCategory
import com.github.pploszczyca.expensetrackerv2.usecases.category.ObserveCategories
import com.github.pploszczyca.expensetrackerv2.usecases.category.UpdateCategory
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf

class CategorySettingsViewModelTest : FunSpec({

    fun createSubject(
        observeCategories: ObserveCategories = mockk {
            every { this@mockk.invoke() } returns flowOf(emptyList())
        },
        insertCategory: InsertCategory = mockk(relaxed = true),
        updateCategory: UpdateCategory = mockk(relaxed = true),
        deleteCategory: DeleteCategory = mockk(relaxed = true),
        navigationRouter: NavigationRouter = mockk(relaxed = true),
    ): CategorySettingsViewModel =
        CategorySettingsViewModel(
            observeCategories = observeCategories,
            insertCategory = insertCategory,
            updateCategory = updateCategory,
            deleteCategory = deleteCategory,
            navigationRouter = navigationRouter,
            dispatcherProvider = UnconfinedDispatcherProvider,
        )

    test("creates new category with trimmed name when submitting new category dialog") {
        val insertCategory = mockk<InsertCategory>(relaxed = true)
        val viewModel = createSubject(insertCategory = insertCategory)

        viewModel.onEvent(CategorySettingsEvent.OpenFormDialog())
        viewModel.isThisNewCategory() shouldBe true
        viewModel.isDialogFormVisible.value shouldBe true

        viewModel.onEvent(CategorySettingsEvent.NameChange("  Groceries  "))
        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)

        coVerify(exactly = 1) {
            insertCategory(match { it.name == "Groceries" })
        }
        viewModel.isDialogFormVisible.value shouldBe false
    }

    test("sets name error, keeps dialog open, and skips insert or update on blank name submit") {
        val insertCategory = mockk<InsertCategory>(relaxed = true)
        val updateCategory = mockk<UpdateCategory>(relaxed = true)
        val viewModel = createSubject(
            insertCategory = insertCategory,
            updateCategory = updateCategory,
        )

        viewModel.onEvent(CategorySettingsEvent.OpenFormDialog())
        viewModel.onEvent(CategorySettingsEvent.NameChange("   "))
        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)

        coVerify(exactly = 0) { insertCategory(any()) }
        coVerify(exactly = 0) { updateCategory(any()) }
        viewModel.isNameError.value shouldBe true
        viewModel.isDialogFormVisible.value shouldBe true
    }

    test("clears name error when name changes") {
        val viewModel = createSubject()

        viewModel.onEvent(CategorySettingsEvent.OpenFormDialog())
        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)
        viewModel.isNameError.value shouldBe true

        viewModel.onEvent(CategorySettingsEvent.NameChange("Food"))

        viewModel.isNameError.value shouldBe false
    }

    test("closes form dialog and clears name error on CloseFormDialog") {
        val viewModel = createSubject()

        viewModel.onEvent(CategorySettingsEvent.OpenFormDialog())
        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)
        viewModel.isDialogFormVisible.value shouldBe true
        viewModel.isNameError.value shouldBe true

        viewModel.onEvent(CategorySettingsEvent.CloseFormDialog)

        viewModel.isDialogFormVisible.value shouldBe false
        viewModel.isNameError.value shouldBe false
    }

    test("closes delete dialog on CloseDeleteDialog") {
        val existing = Category.new(name = "Travel")
        val viewModel = createSubject()

        viewModel.onEvent(CategorySettingsEvent.OpenDeleteDialog(existing))
        viewModel.isDeleteDialogFormVisible.value shouldBe true

        viewModel.onEvent(CategorySettingsEvent.CloseDeleteDialog)

        viewModel.isDeleteDialogFormVisible.value shouldBe false
    }

    test("updates existing category when submitting edit dialog") {
        val updateCategory = mockk<UpdateCategory>(relaxed = true)
        val existing = Category.new(name = "Food")
        val viewModel = createSubject(updateCategory = updateCategory)

        viewModel.onEvent(CategorySettingsEvent.OpenFormDialog(existing))
        viewModel.isThisNewCategory() shouldBe false
        viewModel.name.value shouldBe "Food"

        viewModel.onEvent(CategorySettingsEvent.NameChange("Dining"))
        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)

        coVerify(exactly = 1) {
            updateCategory(Category(id = existing.id, name = "Dining"))
        }
        viewModel.isDialogFormVisible.value shouldBe false
    }

    test("deletes category when delete dialog confirmed") {
        val deleteCategory = mockk<DeleteCategory>(relaxed = true)
        val existing = Category.new(name = "Travel")
        val viewModel = createSubject(deleteCategory = deleteCategory)

        viewModel.onEvent(CategorySettingsEvent.OpenDeleteDialog(existing))
        viewModel.isDeleteDialogFormVisible.value shouldBe true

        viewModel.onEvent(CategorySettingsEvent.DeleteDialogSubmit)

        coVerify(exactly = 1) { deleteCategory(existing) }
        viewModel.isDeleteDialogFormVisible.value shouldBe false
    }

    test("navigates back when back event dispatched") {
        val navigationRouter = mockk<NavigationRouter>(relaxed = true)
        val viewModel = createSubject(navigationRouter = navigationRouter)

        viewModel.onEvent(CategorySettingsEvent.OnBackButtonClicked)

        coVerify(exactly = 1) { navigationRouter.goBack() }
    }

    test("blocks duplicate insertCategory calls while DialogFormSubmit is in progress") {
        val gate = CompletableDeferred<Unit>()
        val insertCategory = mockk<InsertCategory> {
            coEvery { this@mockk.invoke(any()) } coAnswers { gate.await() }
        }
        val viewModel = createSubject(insertCategory = insertCategory)

        viewModel.onEvent(CategorySettingsEvent.OpenFormDialog())
        viewModel.onEvent(CategorySettingsEvent.NameChange("Groceries"))

        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)
        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)

        coVerify(exactly = 1) { insertCategory(any()) }

        gate.complete(Unit)

        viewModel.isDialogFormVisible.value shouldBe false
    }

    test("blocks duplicate deleteCategory calls while DeleteDialogSubmit is in progress") {
        val gate = CompletableDeferred<Unit>()
        val deleteCategory = mockk<DeleteCategory> {
            coEvery { this@mockk.invoke(any()) } coAnswers { gate.await() }
        }
        val existing = Category.new(name = "Travel")
        val viewModel = createSubject(deleteCategory = deleteCategory)

        viewModel.onEvent(CategorySettingsEvent.OpenDeleteDialog(existing))

        viewModel.onEvent(CategorySettingsEvent.DeleteDialogSubmit)
        viewModel.onEvent(CategorySettingsEvent.DeleteDialogSubmit)

        coVerify(exactly = 1) { deleteCategory(existing) }

        gate.complete(Unit)

        viewModel.isDeleteDialogFormVisible.value shouldBe false
    }

    test("exposes observed categories from ObserveCategories") {
        val expected = listOf(
            Category.new(name = "Food"),
            Category.new(name = "Transport"),
        )
        val observeCategories = mockk<ObserveCategories> {
            every { this@mockk.invoke() } returns flowOf(expected)
        }
        val viewModel = createSubject(observeCategories = observeCategories)

        viewModel.categories.first() shouldBe expected
    }
})
