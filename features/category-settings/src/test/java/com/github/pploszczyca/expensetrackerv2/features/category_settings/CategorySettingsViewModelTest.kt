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
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf

class CategorySettingsViewModelTest : FunSpec({

    fun createSubject(
        insertCategory: InsertCategory = mockk(relaxed = true),
        updateCategory: UpdateCategory = mockk(relaxed = true),
        deleteCategory: DeleteCategory = mockk(relaxed = true),
        navigationRouter: NavigationRouter = mockk(relaxed = true),
    ): CategorySettingsViewModel {
        val observeCategories = mockk<ObserveCategories> {
            every { this@mockk.invoke() } returns flowOf(emptyList())
        }
        return CategorySettingsViewModel(
            observeCategories = observeCategories,
            insertCategory = insertCategory,
            updateCategory = updateCategory,
            deleteCategory = deleteCategory,
            navigationRouter = navigationRouter,
            dispatcherProvider = UnconfinedDispatcherProvider,
        )
    }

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

    test("ignores blank category name submit") {
        val insertCategory = mockk<InsertCategory>(relaxed = true)
        val viewModel = createSubject(insertCategory = insertCategory)

        viewModel.onEvent(CategorySettingsEvent.OpenFormDialog())
        viewModel.onEvent(CategorySettingsEvent.NameChange("   "))
        viewModel.onEvent(CategorySettingsEvent.DialogFormSubmit)

        coVerify(exactly = 0) { insertCategory(any()) }
        viewModel.isDialogFormVisible.value shouldBe true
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
})
