package com.github.pploszczyca.expensetrackerv2.expense_form.view_model

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.github.pploszczyca.expensetrackerv2.common_kotlin.currencyFormatter.CurrencyFormatter
import com.github.pploszczyca.expensetrackerv2.common_test.CustomBehaviorSpec
import com.github.pploszczyca.expensetrackerv2.common_test.UnconfinedDispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_test.dummy
import com.github.pploszczyca.expensetrackerv2.common_test.noOp
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDraft
import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.features.expense_form.R
import com.github.pploszczyca.expensetrackerv2.navigation.contract.ExpenseDraftStore
import com.github.pploszczyca.expensetrackerv2.navigation.contract.InMemoryExpenseDraftStore
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.category.GetCategories
import com.github.pploszczyca.expensetrackerv2.usecases.expense.DeleteExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetAutoFillSuggestion
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesPlaces
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesTitles
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetQuickExpensePresets
import com.github.pploszczyca.expensetrackerv2.usecases.expense.InsertExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.UpdateExpense
import io.kotest.core.spec.style.BehaviorSpec
import io.kotest.data.forAll
import io.kotest.data.row
import io.kotest.matchers.shouldBe
import io.mockk.Called
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.CompletableDeferred
import java.time.LocalDate
import java.util.UUID

class ExpenseFormViewModelImplTest : CustomBehaviorSpec({
    expenseFormViewModelImplTest()
})

private fun BehaviorSpec.expenseFormViewModelImplTest() {
    val savedStateHandle: SavedStateHandle = mockk()
    val getExpensesTitles: GetExpensesTitles = mockk()
    val getExpensesPlaces: GetExpensesPlaces = mockk()
    val getCategories: GetCategories = mockk()
    val getExpense: GetExpense = mockk()
    val insertExpense: InsertExpense = mockk()
    val updateExpense: UpdateExpense = mockk()
    val navigationRouter: NavigationRouter = mockk(relaxed = true)
    val deleteExpense: DeleteExpense = mockk()

    fun defaultAutoFillSuggestion(): GetAutoFillSuggestion {
        val mock = mockk<GetAutoFillSuggestion>()
        coEvery { mock.byTitle(any()) } returns null
        coEvery { mock.byPlace(any()) } returns null
        return mock
    }

    fun defaultQuickExpensePresets(): GetQuickExpensePresets {
        val mock = mockk<GetQuickExpensePresets>()
        coEvery { mock(any()) } returns emptyList()
        return mock
    }

    fun tested(
        savedStateHandle: SavedStateHandle = noOp(),
        getExpensesTitles: GetExpensesTitles = noOp(),
        getExpensesPlaces: GetExpensesPlaces = noOp(),
        getCategories: GetCategories = noOp(),
        getExpense: GetExpense = noOp(),
        insertExpense: InsertExpense = noOp(),
        updateExpense: UpdateExpense = noOp(),
        navigationRouter: NavigationRouter = noOp(),
        currencyFormatter: CurrencyFormatter = CurrencyFormatter(),
        deleteExpense: DeleteExpense = noOp(),
        getAutoFillSuggestion: GetAutoFillSuggestion = defaultAutoFillSuggestion(),
        getQuickExpensePresets: GetQuickExpensePresets = defaultQuickExpensePresets(),
        expenseDraftStore: ExpenseDraftStore = InMemoryExpenseDraftStore(),
    ): ExpenseFormViewModel =
        ExpenseFormViewModelImpl(
            savedStateHandle = savedStateHandle,
            getExpensesTitles = getExpensesTitles,
            getExpensesPlaces = getExpensesPlaces,
            getCategories = getCategories,
            getExpense = getExpense,
            insertExpense = insertExpense,
            updateExpense = updateExpense,
            dispatcherProvider = UnconfinedDispatcherProvider,
            navigationRouter = navigationRouter,
            currencyFormatter = currencyFormatter,
            deleteExpense = deleteExpense,
            getAutoFillSuggestion = getAutoFillSuggestion,
            getQuickExpensePresets = getQuickExpensePresets,
            expenseDraftStore = expenseDraftStore,
        )

    Given("Expense id is not provided") {
        val titles: List<String> = listOf("title1", "title2")
        val places: List<String> = listOf("place1", "place2")
        val categoryId = Id.new()
        val categoryName = "categoryName"
        val secondCategoryId = Id.new()
        val secondCategoryName = "secondCategoryName"
        val category = Category(
            id = categoryId,
            name = categoryName,
        )
        val secondCategory = Category(
            id = secondCategoryId,
            name = secondCategoryName,
        )
        val categories: List<Category> = listOf(category, secondCategory)
        val viewState = ExpenseFormViewModel.ViewState(
            isLoading = false,
            previousTitles = titles,
            previousPlaceNames = places,
            categories = listOf(
                ExpenseFormViewModel.ViewState.Category(
                    id = categoryId,
                    name = categoryName,
                    isSelected = false,
                ),
                ExpenseFormViewModel.ViewState.Category(
                    id = secondCategoryId,
                    name = secondCategoryName,
                    isSelected = false,
                ),
            ),
            submitButtonText = R.string.add,
            shouldOpenKeyboard = true,
        )

        every { savedStateHandle.get<String>("EXPENSE_ID") } returns null
        coEvery { getExpensesTitles() } returns titles
        coEvery { getExpensesPlaces() } returns places
        coEvery { getCategories() } returns categories

        When("View model is initialized") {
            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).viewState.value

            Then("View state will be set up for adding expense") {
                actualViewState shouldBe viewState
            }
        }

        When("New title will be given") {
            val title = "new title"

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onTitleChanged(title)
            }.viewState.value

            Then("Title will be changed") {
                val expectedViewState = viewState.copy(title = title)

                actualViewState shouldBe expectedViewState
            }
        }

        When("New price will be given") {
            val price = "2.00"
            val priceBigDecimal = price.toBigDecimal()

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onPriceChanged(price)
            }.viewState.value

            Then("Price will be changed") {
                val expectedViewState = viewState.copy(
                    price = Price.of(priceBigDecimal),
                    priceInput = price,
                )

                actualViewState shouldBe expectedViewState
            }
        }

        When("New date will be given") {
            val date = ExpenseDate.now()

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onDateChanged(date)
            }.viewState.value

            Then("Date will be changed") {
                val expectedViewState = viewState.copy(date = date)

                actualViewState shouldBe expectedViewState
            }
        }

        When("New category was chosen") {
            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onCategoryChanged(secondCategoryId)
            }.viewState.value

            Then("Category will be selected") {
                val newCategories = listOf(
                    ExpenseFormViewModel.ViewState.Category(
                        id = categoryId,
                        name = categoryName,
                        isSelected = false,
                    ),
                    ExpenseFormViewModel.ViewState.Category(
                        id = secondCategoryId,
                        name = secondCategoryName,
                        isSelected = true,
                    ),
                )
                val expectedViewState = viewState.copy(
                    categories = newCategories,
                    chosenCategoryId = secondCategoryId
                )

                actualViewState shouldBe expectedViewState
            }
        }

        When("New place name will be given") {
            val placeName = "new placeName"

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onPlaceNameChanged(placeName)
            }.viewState.value

            Then("Place name will be changed") {
                val expectedViewState = viewState.copy(placeName = placeName)

                actualViewState shouldBe expectedViewState
            }
        }

        When("New description will be given") {
            val description = "new description"

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onDescriptionChanged(description)
            }.viewState.value

            Then("Description will be changed") {
                val expectedViewState = viewState.copy(description = description)

                actualViewState shouldBe expectedViewState
            }
        }

        When("Place name is cleared") {
            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onPlaceNameChanged("Biedronka")
                onPlaceNameChanged("")
            }.viewState.value

            Then("Place name resets to null") {
                actualViewState shouldBe viewState.copy(placeName = null)
            }
        }

        When("Description is cleared") {
            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onDescriptionChanged("Some description")
                onDescriptionChanged("")
            }.viewState.value

            Then("Description resets to null") {
                actualViewState shouldBe viewState.copy(description = null)
            }
        }

        forAll(
            row("", ""),
            row("title", ""),
            row("", "2.00"),
            row("   ", "2.00"),
            row("title", "0"),
            row("title", "0.00"),
            row("title", "abc"),
        ) { title, price ->
            And("Data are not valid (title: $title, price: $price)") {
                When("Submit button is clicked") {
                    val viewModel = tested(
                        savedStateHandle = savedStateHandle,
                        getExpensesTitles = getExpensesTitles,
                        getExpensesPlaces = getExpensesPlaces,
                        getCategories = getCategories,
                        insertExpense = insertExpense,
                    )

                    Then("SnackBar should be showed") {
                        viewModel.routeActions.test {
                            with(viewModel) {
                                onTitleChanged(title)
                                onPriceChanged(price)
                                onSubmitButtonClicked()
                            }
                            awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowSnackBar
                        }
                    }

                    Then("Insert new expense should not be executed") {
                        verify { insertExpense wasNot Called }
                    }
                }
            }
        }

        And("Data for new expense are valid") {
            val title = "New title"
            val price = "50.00"
            val date = ExpenseDate.now()
            val placeName = "new placeName"
            val description = "new description"

            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } returns Unit

            When("Data are valid") {
                And("Submit button is clicked") {
                    tested(
                        savedStateHandle = savedStateHandle,
                        getExpensesTitles = getExpensesTitles,
                        getExpensesPlaces = getExpensesPlaces,
                        getCategories = getCategories,
                        insertExpense = insertExpense,
                        navigationRouter = navigationRouter,
                    ).apply {
                        onTitleChanged(title)
                        onPriceChanged(price)
                        onDateChanged(date)
                        onCategoryChanged(secondCategoryId)
                        onPlaceNameChanged(placeName)
                        onDescriptionChanged(description)
                        onIncomeValueChanged()
                        onSubmitButtonClicked()
                    }

                    Then("New expense should be inserted") {
                        coVerify {
                            insertExpense(
                                title = title,
                                price = Price.of(price),
                                date = date,
                                place = placeName,
                                description = description,
                                category = secondCategory,
                                type = Expense.Type.Income,
                            )
                        }
                    }

                    Then("Go back") {
                        coVerify { navigationRouter.goBack() }
                    }
                }
            }
        }

        When("Back button is clicked") {
            tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                navigationRouter = navigationRouter,
            ).apply {
                onBackClicked()
            }

            Then("Go back") {
                coVerify { navigationRouter.goBack() }
            }
        }

        When("Metadata is still loading") {
            val titlesDeferred = CompletableDeferred<List<String>>()
            val placesDeferred = CompletableDeferred<List<String>>()
            val categoriesDeferred = CompletableDeferred<List<Category>>()
            var titlesStarted = false
            var placesStarted = false
            var categoriesStarted = false

            coEvery { getExpensesTitles() } coAnswers {
                titlesStarted = true
                titlesDeferred.await()
            }
            coEvery { getExpensesPlaces() } coAnswers {
                placesStarted = true
                placesDeferred.await()
            }
            coEvery { getCategories() } coAnswers {
                categoriesStarted = true
                categoriesDeferred.await()
            }

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            )

            Then("Form is immediately interactive and all metadata requests start concurrently") {
                viewModel.viewState.value.isLoading shouldBe false
                viewModel.viewState.value.shouldOpenKeyboard shouldBe true
                viewModel.viewState.value.submitButtonText shouldBe R.string.add
                categoriesStarted shouldBe true
                titlesStarted shouldBe true
                placesStarted shouldBe true
            }

            And("User edits form before metadata completes") {
                viewModel.onTitleChanged("Coffee")
                viewModel.onPriceChanged("12.50")
                viewModel.onCategoryChanged(secondCategoryId)
                categoriesDeferred.complete(categories)
                titlesDeferred.complete(titles)
                placesDeferred.complete(places)

                Then("User edits are preserved when metadata arrives") {
                    viewModel.viewState.value shouldBe viewState.copy(
                        title = "Coffee",
                        price = Price.of("12.50"),
                        priceInput = "12.50",
                        chosenCategoryId = secondCategoryId,
                        categories = listOf(
                            ExpenseFormViewModel.ViewState.Category(
                                id = categoryId,
                                name = categoryName,
                                isSelected = false,
                            ),
                            ExpenseFormViewModel.ViewState.Category(
                                id = secondCategoryId,
                                name = secondCategoryName,
                                isSelected = true,
                            ),
                        ),
                    )
                }
            }
        }

        When("User submits before categories finish loading") {
            val titlesDeferred = CompletableDeferred<List<String>>()
            val placesDeferred = CompletableDeferred<List<String>>()
            val categoriesDeferred = CompletableDeferred<List<Category>>()

            coEvery { getExpensesTitles() } coAnswers { titlesDeferred.await() }
            coEvery { getExpensesPlaces() } coAnswers { placesDeferred.await() }
            coEvery { getCategories() } coAnswers { categoriesDeferred.await() }
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } returns Unit

            tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onTitleChanged("Tea")
                onPriceChanged("10.00")
                onCategoryChanged(secondCategoryId)
                onSubmitButtonClicked()
            }

            Then("Expense is inserted safely with null category and navigates back") {
                coVerify {
                    insertExpense(
                        title = "Tea",
                        price = Price.of("10.00"),
                        date = any(),
                        description = null,
                        place = null,
                        category = null,
                        type = Expense.Type.Outgo,
                    )
                }
                coVerify { navigationRouter.goBack() }
            }
        }

        forAll(
            row("15,5", "15.5", Price.of("15.50")),
            row("12.", "12.", Price.of("12.00")),
            row("", "", Price.ZERO),
            row("abc", "", Price.ZERO),
        ) { input, expectedPriceInput, expectedPrice ->
            When("Price input is \"$input\"") {
                val actualViewState = tested(
                    savedStateHandle = savedStateHandle,
                    getExpensesTitles = getExpensesTitles,
                    getExpensesPlaces = getExpensesPlaces,
                    getCategories = getCategories,
                ).apply {
                    onPriceChanged(input)
                }.viewState.value

                Then("Price input is sanitized to \"$expectedPriceInput\" and price is $expectedPrice") {
                    actualViewState shouldBe viewState.copy(
                        priceInput = expectedPriceInput,
                        price = expectedPrice,
                    )
                }
            }
        }

        When("Type is toggled twice") {
            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            )

            Then("Type switches from Outgo to Income and back to Outgo") {
                viewModel.viewState.value.type shouldBe Expense.Type.Outgo
                viewModel.onToggleType()
                viewModel.viewState.value.type shouldBe Expense.Type.Income
                viewModel.onToggleType()
                viewModel.viewState.value.type shouldBe Expense.Type.Outgo
            }
        }

        When("Title is blank and a category is selected on submit") {
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } returns Unit

            tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onPriceChanged("12.00")
                onCategoryChanged(secondCategoryId)
                onSubmitButtonClicked()
            }

            Then("Expense is inserted with category name as title and chosen category") {
                coVerify {
                    insertExpense(
                        title = secondCategoryName,
                        price = Price.of("12.00"),
                        date = any(),
                        description = null,
                        place = null,
                        category = secondCategory,
                        type = Expense.Type.Outgo,
                    )
                }
                coVerify { navigationRouter.goBack() }
            }
        }

        When("Title has surrounding whitespace on submit") {
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } returns Unit

            tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onTitleChanged("  Coffee  ")
                onPriceChanged("8.50")
                onSubmitButtonClicked()
            }

            Then("Expense is inserted with trimmed title") {
                coVerify {
                    insertExpense(
                        title = "Coffee",
                        price = Price.of("8.50"),
                        date = any(),
                        description = null,
                        place = null,
                        category = null,
                        type = Expense.Type.Outgo,
                    )
                }
                coVerify { navigationRouter.goBack() }
            }
        }

        When("Submit button is clicked twice while saving is in progress") {
            val insertDeferred = CompletableDeferred<Unit>()
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } coAnswers {
                insertDeferred.await()
            }

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onTitleChanged("Coffee")
                onPriceChanged("10.00")
                onSubmitButtonClicked()
            }

            Then("isSaving is true and second click is ignored") {
                viewModel.viewState.value.isSaving shouldBe true
                viewModel.onSubmitButtonClicked()
                coVerify(exactly = 1) { insertExpense(any(), any(), any(), any(), any(), any(), any()) }
                coVerify(exactly = 0) { navigationRouter.goBack() }

                insertDeferred.complete(Unit)
                coVerify(exactly = 1) { navigationRouter.goBack() }
            }
        }

        When("Saving expense fails and user retries") {
            var shouldFail = true
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } coAnswers {
                if (shouldFail) {
                    shouldFail = false
                    throw IllegalStateException("Save failed")
                }
            }

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onTitleChanged("Coffee")
                onPriceChanged("10.00")
            }

            Then("ShowSaveError is emitted, isSaving resets to false, and subsequent submit succeeds") {
                viewModel.routeActions.test {
                    viewModel.onSubmitButtonClicked()
                    awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowSaveError
                    viewModel.viewState.value.isSaving shouldBe false
                    coVerify(exactly = 0) { navigationRouter.goBack() }

                    viewModel.onSubmitButtonClicked()
                    coVerify(exactly = 2) { insertExpense(any(), any(), any(), any(), any(), any(), any()) }
                    coVerify(exactly = 1) { navigationRouter.goBack() }
                }
            }
        }

        When("Quick presets are available in Add mode") {
            val presets = listOf(
                ExpensePreset(
                    title = "Coffee",
                    price = Price.of("14.50"),
                    type = Expense.Type.Outgo,
                    categoryId = categoryId,
                    place = "Cafe",
                    usageCount = 5,
                ),
                ExpensePreset(
                    title = "Lunch",
                    price = Price.of("32.00"),
                    type = Expense.Type.Outgo,
                    categoryId = secondCategoryId,
                    place = null,
                    usageCount = 3,
                ),
            )
            val getQuickExpensePresets: GetQuickExpensePresets = mockk()
            coEvery { getQuickExpensePresets(any()) } returns presets

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getQuickExpensePresets = getQuickExpensePresets,
            ).viewState.value

            Then("quickPresets is populated in ViewState") {
                actualViewState.quickPresets shouldBe presets
            }
        }

        When("ExpenseDraft is stored before opening Add mode") {
            val draftDate = ExpenseDate.of(LocalDate.of(2025, 1, 15))
            val draftStore = InMemoryExpenseDraftStore().apply {
                set(
                    ExpenseDraft(
                        title = "Coffee",
                        price = Price.of("15.50"),
                        type = Expense.Type.Income,
                        date = draftDate,
                        categoryId = secondCategoryId,
                        place = "Cafe",
                        description = "Morning coffee",
                    )
                )
            }

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                expenseDraftStore = draftStore,
            ).viewState.value

            Then("Form is prefilled from draft and draft is consumed") {
                actualViewState shouldBe viewState.copy(
                    title = "Coffee",
                    price = Price.of("15.50"),
                    priceInput = "15.50",
                    type = Expense.Type.Income,
                    date = draftDate,
                    chosenCategoryId = secondCategoryId,
                    categories = listOf(
                        ExpenseFormViewModel.ViewState.Category(
                            id = categoryId,
                            name = categoryName,
                            isSelected = false,
                        ),
                        ExpenseFormViewModel.ViewState.Category(
                            id = secondCategoryId,
                            name = secondCategoryName,
                            isSelected = true,
                        ),
                    ),
                    placeName = "Cafe",
                    description = "Morning coffee",
                )
                draftStore.consume() shouldBe null
            }
        }

        When("ExpenseDraft has a deleted or unknown categoryId and blank place/description") {
            val unknownCategoryId = Id.new()
            val draftStore = InMemoryExpenseDraftStore().apply {
                set(
                    ExpenseDraft(
                        title = "Coffee",
                        categoryId = unknownCategoryId,
                        place = "   ",
                        description = "",
                    )
                )
            }

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                expenseDraftStore = draftStore,
            ).viewState.value

            Then("Unknown categoryId is cleared after categories load and blank fields become null") {
                actualViewState.chosenCategoryId shouldBe null
                actualViewState.categories.none { it.isSelected } shouldBe true
                actualViewState.placeName shouldBe null
                actualViewState.description shouldBe null
            }
        }

        When("ExpenseDraft has an unknown categoryId and user later types a title with auto-fill suggestion") {
            val unknownCategoryId = Id.new()
            val draftStore = InMemoryExpenseDraftStore().apply {
                set(
                    ExpenseDraft(
                        title = "Draft",
                        categoryId = unknownCategoryId,
                    )
                )
            }
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Coffee") } returns ExpenseAutoFillSuggestion(
                categoryId = secondCategoryId,
                place = "Costa",
                type = Expense.Type.Outgo,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
                expenseDraftStore = draftStore,
            )

            Then("Unknown categoryId is cleared and subsequent title auto-fill populates valid category") {
                viewModel.viewState.value.chosenCategoryId shouldBe null

                viewModel.onTitleChanged("Coffee")
                viewModel.viewState.value.chosenCategoryId shouldBe secondCategoryId
                viewModel.viewState.value.categories.first { it.id == secondCategoryId }.isSelected shouldBe true
            }
        }

        When("ExpenseDraft has title without categoryId") {
            val draftStore = InMemoryExpenseDraftStore().apply {
                set(
                    ExpenseDraft(
                        title = "Coffee",
                        price = Price.of("12.00"),
                    )
                )
            }
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Coffee") } returns ExpenseAutoFillSuggestion(
                categoryId = secondCategoryId,
                place = "Costa",
                type = Expense.Type.Outgo,
            )

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
                expenseDraftStore = draftStore,
            ).viewState.value

            Then("Smart auto-fill runs for the draft title once categories load") {
                actualViewState.chosenCategoryId shouldBe secondCategoryId
                actualViewState.placeName shouldBe "Costa"
                coVerify(exactly = 1) { getAutoFillSuggestion.byTitle("Coffee") }
            }
        }

        When("ExpenseDraft has blank title, no categoryId, and non-blank place") {
            val draftStore = InMemoryExpenseDraftStore().apply {
                set(
                    ExpenseDraft(
                        title = "",
                        place = "Biedronka",
                    )
                )
            }
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byPlace("Biedronka") } returns ExpenseAutoFillSuggestion(
                categoryId = categoryId,
                place = "Biedronka",
                type = Expense.Type.Outgo,
            )

            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
                expenseDraftStore = draftStore,
            ).viewState.value

            Then("Smart auto-fill runs by place for the draft") {
                actualViewState.chosenCategoryId shouldBe categoryId
                coVerify(exactly = 1) { getAutoFillSuggestion.byPlace("Biedronka") }
            }
        }

        When("User types title in Add mode and auto-fill suggestion matches") {
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Coffee") } returns ExpenseAutoFillSuggestion(
                categoryId = secondCategoryId,
                place = "Starbucks",
                type = Expense.Type.Income,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onTitleChanged("  Coffee  ")
            }

            Then("Category, place, and type are auto-filled") {
                val state = viewModel.viewState.value
                state.chosenCategoryId shouldBe secondCategoryId
                state.categories.first { it.id == secondCategoryId }.isSelected shouldBe true
                state.placeName shouldBe "Starbucks"
                state.type shouldBe Expense.Type.Income
            }
        }

        When("User types blank title") {
            val getAutoFillSuggestion = defaultAutoFillSuggestion()

            tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onTitleChanged("   ")
            }

            Then("Auto-fill is not invoked") {
                coVerify(exactly = 0) { getAutoFillSuggestion.byTitle(any()) }
            }
        }

        When("Auto-fill suggestion returns unknown categoryId") {
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Coffee") } returns ExpenseAutoFillSuggestion(
                categoryId = Id.new(),
                place = "Cafe",
                type = Expense.Type.Outgo,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onTitleChanged("Coffee")
            }

            Then("Unknown categoryId is ignored while valid place is applied") {
                viewModel.viewState.value.chosenCategoryId shouldBe null
                viewModel.viewState.value.placeName shouldBe "Cafe"
            }
        }

        When("User manually changed category, place, and type before typing title") {
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Coffee") } returns ExpenseAutoFillSuggestion(
                categoryId = secondCategoryId,
                place = "Starbucks",
                type = Expense.Type.Income,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onCategoryChanged(categoryId)
                onPlaceNameChanged("Home")
                onOutgoValueChanged()
                onTitleChanged("Coffee")
            }

            Then("User choices are NOT overwritten by auto-fill") {
                val state = viewModel.viewState.value
                state.chosenCategoryId shouldBe categoryId
                state.placeName shouldBe "Home"
                state.type shouldBe Expense.Type.Outgo
            }
        }

        When("User types a title that auto-fills place, then changes title to another suggestion with a different place") {
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Cof") } returns ExpenseAutoFillSuggestion(
                categoryId = categoryId,
                place = "Costa",
                type = Expense.Type.Outgo,
            )
            coEvery { getAutoFillSuggestion.byTitle("Coffee") } returns ExpenseAutoFillSuggestion(
                categoryId = categoryId,
                place = "Starbucks",
                type = Expense.Type.Outgo,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onTitleChanged("Cof")
                onTitleChanged("Coffee")
            }

            Then("Subsequent auto-fill replaces the earlier auto-filled placeName") {
                viewModel.viewState.value.placeName shouldBe "Starbucks"
            }

            And("User then manually enters a place and types another title") {
                coEvery { getAutoFillSuggestion.byTitle("Lunch") } returns ExpenseAutoFillSuggestion(
                    categoryId = secondCategoryId,
                    place = "Bistro",
                    type = Expense.Type.Outgo,
                )
                viewModel.onPlaceNameChanged("Home")
                viewModel.onTitleChanged("Lunch")

                Then("Manually entered placeName is preserved") {
                    viewModel.viewState.value.placeName shouldBe "Home"
                }
            }
        }

        When("User manually toggled type before typing title") {
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Refund") } returns ExpenseAutoFillSuggestion(
                categoryId = secondCategoryId,
                place = "Shop",
                type = Expense.Type.Outgo,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onToggleType()
                onTitleChanged("Refund")
            }

            Then("Toggled type is preserved while category and place are auto-filled") {
                val state = viewModel.viewState.value
                state.type shouldBe Expense.Type.Income
                state.chosenCategoryId shouldBe secondCategoryId
                state.placeName shouldBe "Shop"
            }
        }

        When("User types place name without having touched category") {
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byPlace("Biedronka") } returns ExpenseAutoFillSuggestion(
                categoryId = secondCategoryId,
                place = "Biedronka",
                type = Expense.Type.Outgo,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onPlaceNameChanged("Biedronka")
            }

            Then("Category is auto-filled from place suggestion") {
                viewModel.viewState.value.chosenCategoryId shouldBe secondCategoryId
                viewModel.viewState.value.categories.first { it.id == secondCategoryId }.isSelected shouldBe true
            }
        }

        When("User manually chose category before typing place name") {
            val getAutoFillSuggestion = defaultAutoFillSuggestion()

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onCategoryChanged(categoryId)
                onPlaceNameChanged("Biedronka")
            }

            Then("Category remains user's choice and byPlace is not called") {
                viewModel.viewState.value.chosenCategoryId shouldBe categoryId
                coVerify(exactly = 0) { getAutoFillSuggestion.byPlace(any()) }
            }
        }

        When("Older title auto-fill suggestion resolves after title changed") {
            val staleDeferred = CompletableDeferred<ExpenseAutoFillSuggestion?>()
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byTitle("Cof") } coAnswers { staleDeferred.await() }
            coEvery { getAutoFillSuggestion.byTitle("Tea") } returns ExpenseAutoFillSuggestion(
                categoryId = categoryId,
                place = "TeaHouse",
                type = Expense.Type.Outgo,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onTitleChanged("Cof")
                onTitleChanged("Tea")
                staleDeferred.complete(
                    ExpenseAutoFillSuggestion(
                        categoryId = secondCategoryId,
                        place = "StaleCafe",
                        type = Expense.Type.Income,
                    )
                )
            }

            Then("Stale suggestion is ignored") {
                val state = viewModel.viewState.value
                state.title shouldBe "Tea"
                state.chosenCategoryId shouldBe categoryId
                state.placeName shouldBe "TeaHouse"
                state.type shouldBe Expense.Type.Outgo
            }
        }

        When("Older place auto-fill suggestion resolves after place changed") {
            val staleDeferred = CompletableDeferred<ExpenseAutoFillSuggestion?>()
            val getAutoFillSuggestion: GetAutoFillSuggestion = mockk()
            coEvery { getAutoFillSuggestion.byPlace("OldPlace") } coAnswers { staleDeferred.await() }
            coEvery { getAutoFillSuggestion.byPlace("NewPlace") } returns null

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getAutoFillSuggestion = getAutoFillSuggestion,
            ).apply {
                onPlaceNameChanged("OldPlace")
                onPlaceNameChanged("NewPlace")
                staleDeferred.complete(
                    ExpenseAutoFillSuggestion(
                        categoryId = secondCategoryId,
                        place = "OldPlace",
                        type = Expense.Type.Outgo,
                    )
                )
            }

            Then("Stale place suggestion is ignored") {
                viewModel.viewState.value.chosenCategoryId shouldBe null
            }
        }

        When("Quick preset is selected in Add mode") {
            val preset = ExpensePreset(
                title = "Morning Coffee",
                price = Price.of("14.50"),
                type = Expense.Type.Outgo,
                categoryId = secondCategoryId,
                place = "Cafe Nero",
                usageCount = 4,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onPresetSelected(preset)
            }

            Then("Form fields are populated atomically from preset") {
                val state = viewModel.viewState.value
                state.title shouldBe "Morning Coffee"
                state.price shouldBe Price.of("14.50")
                state.priceInput shouldBe "14.50"
                state.type shouldBe Expense.Type.Outgo
                state.chosenCategoryId shouldBe secondCategoryId
                state.categories.first { it.id == secondCategoryId }.isSelected shouldBe true
                state.placeName shouldBe "Cafe Nero"
            }
        }

        When("Quick preset with unknown categoryId is selected") {
            val preset = ExpensePreset(
                title = "Morning Coffee",
                price = Price.of("14.50"),
                type = Expense.Type.Income,
                categoryId = Id.new(),
                place = "  ",
                usageCount = 2,
            )

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
            ).apply {
                onPresetSelected(preset)
            }

            Then("Unknown categoryId is ignored and blank place becomes null") {
                val state = viewModel.viewState.value
                state.chosenCategoryId shouldBe null
                state.categories.none { it.isSelected } shouldBe true
                state.placeName shouldBe null
                state.type shouldBe Expense.Type.Income
            }
        }

        When("Save and add another is clicked with invalid data") {
            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
            )

            Then("ShowSnackBar is emitted and insertExpense is not called") {
                viewModel.routeActions.test {
                    viewModel.onSaveAndAddAnotherClicked()
                    awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowSnackBar
                }
                verify { insertExpense wasNot Called }
            }
        }

        When("Save and add another is clicked with valid data") {
            val customDate = ExpenseDate.of(LocalDate.of(2024, 5, 10))
            val refreshedTitles = listOf("title1", "title2", "Espresso")
            val refreshedPlaces = listOf("place1", "Cafe")
            val refreshedPresets = listOf(
                ExpensePreset(
                    title = "Espresso",
                    price = Price.of("9.50"),
                    type = Expense.Type.Outgo,
                    categoryId = categoryId,
                    place = "Cafe",
                    usageCount = 1,
                )
            )
            var titleCallCount = 0
            var placeCallCount = 0
            var presetCallCount = 0

            val localTitles: GetExpensesTitles = mockk()
            val localPlaces: GetExpensesPlaces = mockk()
            val localPresets: GetQuickExpensePresets = mockk()
            val localAutoFill: GetAutoFillSuggestion = mockk()

            coEvery { localTitles() } coAnswers {
                if (titleCallCount++ == 0) titles else refreshedTitles
            }
            coEvery { localPlaces() } coAnswers {
                if (placeCallCount++ == 0) places else refreshedPlaces
            }
            coEvery { localPresets(any()) } coAnswers {
                if (presetCallCount++ == 0) emptyList() else refreshedPresets
            }
            coEvery { localAutoFill.byTitle("Lunch") } returns ExpenseAutoFillSuggestion(
                categoryId = secondCategoryId,
                place = "Bistro",
                type = Expense.Type.Income,
            )
            coEvery { localAutoFill.byTitle("Espresso") } returns null
            coEvery { localAutoFill.byPlace(any()) } returns null
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } returns Unit

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = localTitles,
                getExpensesPlaces = localPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
                getAutoFillSuggestion = localAutoFill,
                getQuickExpensePresets = localPresets,
            )

            Then("Expense is saved, metadata refreshed, form reset to Today, confirmation emitted, and touch flags reset") {
                viewModel.routeActions.test {
                    with(viewModel) {
                        onTitleChanged("Espresso")
                        onPriceChanged("9.50")
                        onDateChanged(customDate)
                        onCategoryChanged(categoryId)
                        onPlaceNameChanged("Cafe")
                        onDescriptionChanged("Quick stop")
                        onIncomeValueChanged()
                        onSaveAndAddAnotherClicked()
                    }

                    awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowAddedConfirmation

                    coVerify(exactly = 1) {
                        insertExpense(
                            title = "Espresso",
                            price = Price.of("9.50"),
                            date = customDate,
                            description = "Quick stop",
                            place = "Cafe",
                            category = category,
                            type = Expense.Type.Income,
                        )
                    }
                    coVerify(exactly = 0) { navigationRouter.goBack() }

                    val resetState = viewModel.viewState.value
                    resetState shouldBe ExpenseFormViewModel.ViewState(
                        isLoading = false,
                        title = "",
                        price = Price.ZERO,
                        priceInput = "",
                        chosenCategoryId = null,
                        date = ExpenseDate.now(),
                        placeName = null,
                        description = null,
                        previousTitles = refreshedTitles,
                        previousPlaceNames = refreshedPlaces,
                        categories = listOf(
                            ExpenseFormViewModel.ViewState.Category(
                                id = categoryId,
                                name = categoryName,
                                isSelected = false,
                            ),
                            ExpenseFormViewModel.ViewState.Category(
                                id = secondCategoryId,
                                name = secondCategoryName,
                                isSelected = false,
                            ),
                        ),
                        type = Expense.Type.Outgo,
                        submitButtonText = R.string.add,
                        shouldOpenKeyboard = true,
                        isSaving = false,
                        quickPresets = refreshedPresets,
                        formResetCount = 1,
                    )

                    viewModel.onTitleChanged("Lunch")
                    val autoFilledAfterReset = viewModel.viewState.value
                    autoFilledAfterReset.chosenCategoryId shouldBe secondCategoryId
                    autoFilledAfterReset.placeName shouldBe "Bistro"
                    autoFilledAfterReset.type shouldBe Expense.Type.Income
                }
            }
        }

        When("Save and add another is clicked twice while saving is in progress") {
            val insertDeferred = CompletableDeferred<Unit>()
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } coAnswers {
                insertDeferred.await()
            }

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onTitleChanged("Coffee")
                onPriceChanged("10.00")
            }

            Then("isSaving is true, second click is ignored, and confirmation emits on completion") {
                viewModel.routeActions.test {
                    viewModel.onSaveAndAddAnotherClicked()
                    viewModel.viewState.value.isSaving shouldBe true

                    viewModel.onSaveAndAddAnotherClicked()
                    coVerify(exactly = 1) { insertExpense(any(), any(), any(), any(), any(), any(), any()) }

                    insertDeferred.complete(Unit)
                    awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowAddedConfirmation
                    viewModel.viewState.value.isSaving shouldBe false
                    viewModel.viewState.value.formResetCount shouldBe 1
                }
            }
        }

        When("Save and add another fails on insert") {
            var shouldFail = true
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } coAnswers {
                if (shouldFail) {
                    shouldFail = false
                    throw IllegalStateException("Insert failed")
                }
            }

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onTitleChanged("Coffee")
                onPriceChanged("10.00")
                onPlaceNameChanged("Cafe")
                onDescriptionChanged("Note")
            }

            Then("ShowSaveError is emitted, inputs are preserved, and retry succeeds") {
                viewModel.routeActions.test {
                    viewModel.onSaveAndAddAnotherClicked()
                    awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowSaveError

                    val failedState = viewModel.viewState.value
                    failedState.isSaving shouldBe false
                    failedState.title shouldBe "Coffee"
                    failedState.price shouldBe Price.of("10.00")
                    failedState.placeName shouldBe "Cafe"
                    failedState.description shouldBe "Note"
                    failedState.formResetCount shouldBe 0

                    viewModel.onSaveAndAddAnotherClicked()
                    awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowAddedConfirmation
                    viewModel.viewState.value.formResetCount shouldBe 1
                }
            }
        }

        When("Save and add another succeeds on insert but post-save metadata refresh fails") {
            val customDate = ExpenseDate.of(LocalDate.of(2024, 5, 10))
            var presetCallCount = 0
            val localPresets: GetQuickExpensePresets = mockk()
            coEvery { localPresets(any()) } coAnswers {
                if (presetCallCount++ == 0) emptyList() else throw RuntimeException("Refresh failed")
            }
            coEvery { insertExpense(any(), any(), any(), any(), any(), any(), any()) } returns Unit

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                insertExpense = insertExpense,
                navigationRouter = navigationRouter,
                getQuickExpensePresets = localPresets,
            )

            Then("Form still resets to Today, ShowAddedConfirmation is emitted, and subsequent submit works") {
                viewModel.routeActions.test {
                    with(viewModel) {
                        onTitleChanged("Coffee")
                        onPriceChanged("10.00")
                        onDateChanged(customDate)
                        onSaveAndAddAnotherClicked()
                    }

                    awaitItem() shouldBe ExpenseFormViewModel.RouteAction.ShowAddedConfirmation

                    val resetState = viewModel.viewState.value
                    resetState.isSaving shouldBe false
                    resetState.formResetCount shouldBe 1
                    resetState.date shouldBe ExpenseDate.now()
                    resetState.title shouldBe ""
                    resetState.price shouldBe Price.ZERO
                    resetState.previousTitles shouldBe titles
                    resetState.previousPlaceNames shouldBe places

                    viewModel.onTitleChanged("Tea")
                    viewModel.onPriceChanged("8.00")
                    viewModel.onSubmitButtonClicked()

                    coVerify(exactly = 2) { insertExpense(any(), any(), any(), any(), any(), any(), any()) }
                    coVerify(exactly = 1) { navigationRouter.goBack() }
                }
            }
        }
    }

    Given("Expense to update") {
        val titles: List<String> = mockk()
        val places: List<String> = mockk()
        val categoryId = Id.new()
        val categoryName = "categoryName"
        val secondCategoryId = Id.new()
        val secondCategoryName = "secondCategoryName"
        val category = Category(
            id = categoryId,
            name = categoryName,
        )
        val secondCategory = Category(
            id = secondCategoryId,
            name = secondCategoryName,
        )
        val categories: List<Category> = listOf(category, secondCategory)
        val expenseIdUuid = UUID.randomUUID().toString()
        val expenseId = Id.from(expenseIdUuid)
        val title = "expenseTitle"
        val price = Price.of(324.0)
        val date = ExpenseDate.now()
        val description = "expenseDescription"
        val place = "expensePlace"
        val type = Expense.Type.Outgo
        val expense = Expense(
            id = expenseId,
            title = title,
            price = price,
            date = date,
            description = description,
            place = place,
            category = category,
            type = type,
        )
        val viewState = ExpenseFormViewModel.ViewState(
            title = title,
            price = price,
            priceInput = price.toString(),
            chosenCategoryId = categoryId,
            date = date,
            placeName = place,
            description = description,
            previousTitles = titles,
            previousPlaceNames = places,
            categories = listOf(
                ExpenseFormViewModel.ViewState.Category(
                    id = categoryId,
                    name = categoryName,
                    isSelected = true,
                ),
                ExpenseFormViewModel.ViewState.Category(
                    id = secondCategoryId,
                    name = secondCategoryName,
                    isSelected = false,
                ),
            ),
            submitButtonText = R.string.update,
            isLoading = false,
            type = type,
            shouldShowDeleteButton = true,
        )

        every { savedStateHandle.get<String>("EXPENSE_ID") } returns expenseIdUuid
        coEvery { getExpensesTitles() } returns titles
        coEvery { getExpensesPlaces() } returns places
        coEvery { getCategories() } returns categories
        coEvery { getExpense(any()) } returns expense

        When("View model is initialized") {
            val actualViewState = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getExpense = getExpense,
            ).viewState.value

            Then("View state will be set up for updating expense") {
                coVerify { getExpense(expenseId) }

                actualViewState shouldBe viewState
            }
        }

        And("Data for updating expense are valid") {
            val newTitle = "New title"
            val newPrice = "50.00"
            val newDate = ExpenseDate.now()
            val newPlaceName = "new placeName"
            val newDescription = "new description"

            coEvery {
                updateExpense(
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
                )
            } returns Unit

            When("Data are valid") {
                And("Submit button is clicked") {
                    tested(
                        savedStateHandle = savedStateHandle,
                        getExpensesTitles = getExpensesTitles,
                        getExpensesPlaces = getExpensesPlaces,
                        getCategories = getCategories,
                        getExpense = getExpense,
                        updateExpense = updateExpense,
                        navigationRouter = navigationRouter,
                    ).apply {
                        onTitleChanged(newTitle)
                        onPriceChanged(newPrice)
                        onDateChanged(newDate)
                        onCategoryChanged(secondCategoryId)
                        onPlaceNameChanged(newPlaceName)
                        onDescriptionChanged(newDescription)
                        onOutgoValueChanged()
                        onSubmitButtonClicked()
                    }

                    Then("Expense should be updated") {
                        coVerify {
                            updateExpense(
                                id = expenseId,
                                title = newTitle,
                                price = Price.of(newPrice),
                                date = newDate,
                                place = newPlaceName,
                                description = newDescription,
                                category = secondCategory,
                                type = Expense.Type.Outgo,
                            )
                        }
                    }

                    Then("Go back") {
                        coVerify { navigationRouter.goBack() }
                    }
                }
            }
        }

        When("Delete button is clicked") {
            coEvery { deleteExpense(expense) } returns Unit

            val actual = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getExpense = getExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onDeleteButtonClicked()
            }.viewState.value

            Then("Should show delete dialog") {
                actual shouldBe viewState.copy(shouldShowDeleteDialog = true)
            }
        }

        When("Delete dialog is confirmed") {
            coEvery { deleteExpense(expense) } returns Unit

            val actual = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getExpense = getExpense,
                deleteExpense = deleteExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onDeleteConfirmed()
            }.viewState.value

            Then("Should hide delete dialog") {
                actual shouldBe viewState.copy(shouldShowDeleteDialog = false)
            }

            Then("Expense should be deleted") {
                coVerify { deleteExpense(expense) }
            }

            Then("Go back") {
                coVerify { navigationRouter.goBack() }
            }
        }

        When("Delete dialog is canceled") {
            val actual = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getExpense = getExpense,
                navigationRouter = navigationRouter,
            ).apply {
                onDismissDeleteDialog()
            }.viewState.value

            Then("Should hide delete dialog") {
                actual shouldBe viewState.copy(shouldShowDeleteDialog = false)
            }
        }

        When("Expense and metadata are still loading") {
            val expenseDeferred = CompletableDeferred<Expense>()
            val titlesDeferred = CompletableDeferred<List<String>>()
            val placesDeferred = CompletableDeferred<List<String>>()
            val categoriesDeferred = CompletableDeferred<List<Category>>()
            var expenseStarted = false
            var titlesStarted = false
            var placesStarted = false
            var categoriesStarted = false

            coEvery { getExpense(any()) } coAnswers {
                expenseStarted = true
                expenseDeferred.await()
            }
            coEvery { getExpensesTitles() } coAnswers {
                titlesStarted = true
                titlesDeferred.await()
            }
            coEvery { getExpensesPlaces() } coAnswers {
                placesStarted = true
                placesDeferred.await()
            }
            coEvery { getCategories() } coAnswers {
                categoriesStarted = true
                categoriesDeferred.await()
            }

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getExpense = getExpense,
            )

            Then("Loading stays true and all requests start concurrently") {
                viewModel.viewState.value.isLoading shouldBe true
                expenseStarted shouldBe true
                categoriesStarted shouldBe true
                titlesStarted shouldBe true
                placesStarted shouldBe true
            }

            And("Only getExpense completes") {
                expenseDeferred.complete(expense)

                Then("Loading remains true until metadata also completes") {
                    viewModel.viewState.value.isLoading shouldBe true
                }
            }

            And("All requests complete") {
                expenseDeferred.complete(expense)
                categoriesDeferred.complete(categories)
                titlesDeferred.complete(titles)
                placesDeferred.complete(places)

                Then("Loading becomes false and view state is populated") {
                    viewModel.viewState.value shouldBe viewState
                }
            }
        }

        When("Edit mode opens with pending draft and presets") {
            val draftStore = InMemoryExpenseDraftStore().apply {
                set(
                    ExpenseDraft(
                        title = "Draft Title",
                        price = Price.of("99.00"),
                    )
                )
            }
            val getQuickExpensePresets: GetQuickExpensePresets = mockk()
            coEvery { getQuickExpensePresets(any()) } returns emptyList()
            val getAutoFillSuggestion = defaultAutoFillSuggestion()

            val viewModel = tested(
                savedStateHandle = savedStateHandle,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
                getCategories = getCategories,
                getExpense = getExpense,
                getAutoFillSuggestion = getAutoFillSuggestion,
                getQuickExpensePresets = getQuickExpensePresets,
                expenseDraftStore = draftStore,
            )

            Then("Draft is NOT consumed, presets are NOT fetched, and Edit state uses existing expense") {
                viewModel.viewState.value shouldBe viewState
                draftStore.consume() shouldBe ExpenseDraft(
                    title = "Draft Title",
                    price = Price.of("99.00"),
                )
                coVerify(exactly = 0) { getQuickExpensePresets(any()) }
            }

            And("User edits title/place or triggers preset or save-and-add-another in Edit mode") {
                viewModel.onTitleChanged("Updated Title")
                viewModel.onPlaceNameChanged("Updated Place")
                viewModel.onPresetSelected(
                    ExpensePreset(
                        title = "Preset",
                        price = Price.of("5.00"),
                        type = Expense.Type.Income,
                        categoryId = secondCategoryId,
                        place = "Shop",
                        usageCount = 2,
                    )
                )
                viewModel.onSaveAndAddAnotherClicked()

                Then("Auto-fill, preset selection, and save-and-add-another are ignored in Edit mode") {
                    coVerify(exactly = 0) { getAutoFillSuggestion.byTitle(any()) }
                    coVerify(exactly = 0) { getAutoFillSuggestion.byPlace(any()) }
                    viewModel.viewState.value.title shouldBe "Updated Title"
                    viewModel.viewState.value.placeName shouldBe "Updated Place"
                    viewModel.viewState.value.formResetCount shouldBe 0
                }
            }
        }
    }
}
