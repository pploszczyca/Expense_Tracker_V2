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
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.features.expense_form.R
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.telemetry.spans.SpanContext
import com.github.pploszczyca.expensetrackerv2.telemetry.spans.SpanFactory
import com.github.pploszczyca.expensetrackerv2.usecases.category.GetCategories
import com.github.pploszczyca.expensetrackerv2.usecases.expense.DeleteExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesPlaces
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesTitles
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
import java.util.UUID

class ExpenseFormViewModelImplTest : CustomBehaviorSpec({
    expenseFormViewModelImplTest()
})

context(spanContext: SpanContext)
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
            spanContextFactory = object : SpanFactory {
                override fun create(): SpanContext = spanContext
            },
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
    }
}
