package com.github.pploszczyca.expensetrackerv2.expense_form.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_kotlin.currencyFormatter.CurrencyFormatter
import com.github.pploszczyca.expensetrackerv2.common_kotlin.extensions.updateTransform
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.features.expense_form.R
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.telemetry.spans.SpanContext
import com.github.pploszczyca.expensetrackerv2.telemetry.spans.SpanFactory
import com.github.pploszczyca.expensetrackerv2.telemetry.spans.inSpanSuspend
import com.github.pploszczyca.expensetrackerv2.usecases.category.GetCategories
import com.github.pploszczyca.expensetrackerv2.usecases.expense.DeleteExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesPlaces
import com.github.pploszczyca.expensetrackerv2.usecases.expense.GetExpensesTitles
import com.github.pploszczyca.expensetrackerv2.usecases.expense.InsertExpense
import com.github.pploszczyca.expensetrackerv2.usecases.expense.UpdateExpense
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.math.BigDecimal
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class ExpenseFormViewModelImpl @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getExpensesTitles: GetExpensesTitles,
    getExpensesPlaces: GetExpensesPlaces,
    getCategories: GetCategories,
    getExpense: GetExpense,
    private val insertExpense: InsertExpense,
    private val updateExpense: UpdateExpense,
    private val dispatcherProvider: DispatcherProvider,
    private val navigationRouter: NavigationRouter,
    private val currencyFormatter: CurrencyFormatter,
    private val deleteExpense: DeleteExpense,
    private val spanContextFactory: SpanFactory,
) : ExpenseFormViewModel() {

    private val expenseId: Id? = savedStateHandle.get<String>("EXPENSE_ID")?.let(Id::from)

    @Volatile
    private var _categories: List<Category> = emptyList()

    private val savingGuard = AtomicBoolean(false)

    private val _viewState: MutableStateFlow<ViewState> = MutableStateFlow(
        if (expenseId == null) {
            ViewState(
                isLoading = false,
                submitButtonText = R.string.add,
                shouldOpenKeyboard = true,
            )
        } else {
            ViewState(
                isLoading = true,
                submitButtonText = R.string.update,
            )
        }
    )
    override val viewState: StateFlow<ViewState> = _viewState

    private val _routeActions: MutableSharedFlow<RouteAction> = MutableSharedFlow()
    override val routeActions: SharedFlow<RouteAction> = _routeActions

    private val _expense: MutableStateFlow<Expense?> = MutableStateFlow(null)

    init {
        viewModelScope.launch(dispatcherProvider.default) {
            context(spanContextFactory.create()) {
                inSpanSuspend("createViewState") {
                    createViewState(
                        getExpense = getExpense,
                        getCategories = getCategories,
                        getExpensesTitles = getExpensesTitles,
                        getExpensesPlaces = getExpensesPlaces,
                    )
                }
            }
        }
    }

    context(spanContext: SpanContext)
    private suspend fun createViewState(
        getExpense: GetExpense,
        getCategories: GetCategories,
        getExpensesTitles: GetExpensesTitles,
        getExpensesPlaces: GetExpensesPlaces
    ) {
        val initialData = coroutineScope {
            val expenseDeferred = expenseId?.let { id -> async { context(spanContext) { getExpense(id) } } }
            val categoriesDeferred = async { context(spanContext) { getCategories() } }
            val titlesDeferred = async { context(spanContext) { getExpensesTitles() } }
            val placesDeferred = async { context(spanContext) { getExpensesPlaces() } }

            InitialFormData(
                expense = expenseDeferred?.await(),
                categories = categoriesDeferred.await(),
                previousTitles = titlesDeferred.await(),
                previousPlaceNames = placesDeferred.await(),
            )
        }

        val expense = initialData.expense
        val categories = initialData.categories
        val previousTitles = initialData.previousTitles
        val previousPlaceNames = initialData.previousPlaceNames

        _categories = categories
        _expense.value = expense

        val submitButtonTextId = when (expense == null) {
            true -> R.string.add
            false -> R.string.update
        }

        inSpanSuspend("view state update") {
            _viewState.updateTransform {
                when (expense) {
                    null -> copy(
                        isLoading = false,
                        categories = mapToViewStateCategories(categories, chosenCategoryId),
                        submitButtonText = submitButtonTextId,
                        previousTitles = previousTitles,
                        previousPlaceNames = previousPlaceNames,
                        shouldOpenKeyboard = true,
                    )

                    else -> {
                        val chosenCategoryId: Id? = expense.category?.id
                        copy(
                            isLoading = false,
                            title = expense.title,
                            price = expense.price,
                            priceInput = expense.price.toString(),
                            chosenCategoryId = chosenCategoryId,
                            date = expense.date,
                            placeName = expense.place,
                            description = expense.description,
                            categories = mapToViewStateCategories(categories, chosenCategoryId),
                            submitButtonText = submitButtonTextId,
                            type = expense.type,
                            shouldShowDeleteButton = true,
                            previousTitles = previousTitles,
                            previousPlaceNames = previousPlaceNames,
                        )
                    }
                }
            }
        }
    }

    private data class InitialFormData(
        val expense: Expense?,
        val categories: List<Category>,
        val previousTitles: List<String>,
        val previousPlaceNames: List<String>,
    )

    private fun mapToViewStateCategories(
        categories: List<Category>,
        chosenCategoryId: Id?,
    ): List<ViewState.Category> =
        categories.map {
            ViewState.Category(
                id = it.id,
                name = it.name,
                isSelected = it.id == chosenCategoryId,
            )
        }

    override fun onTitleChanged(title: String) {
        _viewState.update {
            it.copy(title = title)
        }
    }

    override fun onPriceChanged(price: String) {
        val sanitized = currencyFormatter.sanitizeInput(price)
        val parsed = currencyFormatter.parseOrNull(sanitized)?.let(Price::of) ?: Price.ZERO
        _viewState.update {
            it.copy(
                priceInput = sanitized,
                price = parsed,
            )
        }
    }

    override fun onIncomeValueChanged() {
        _viewState.updateTransform {
            copy(type = Expense.Type.Income)
        }
    }

    override fun onOutgoValueChanged() {
        _viewState.updateTransform {
            copy(type = Expense.Type.Outgo)
        }
    }

    override fun onToggleType() {
        _viewState.updateTransform {
            copy(
                type = when (type) {
                    Expense.Type.Outgo -> Expense.Type.Income
                    Expense.Type.Income -> Expense.Type.Outgo
                }
            )
        }
    }

    override fun onCategoryChanged(categoryId: Id?) {
        _viewState.updateTransform {
            val chosenCategoryId =
                categoryId?.takeUnless { categories.any { it.id == categoryId && it.isSelected } }
            copy(
                chosenCategoryId = chosenCategoryId,
                categories = categories.map { category -> category.copy(isSelected = (category.id == chosenCategoryId)) }
            )
        }
    }

    override fun onDateChanged(date: ExpenseDate) {
        _viewState.update {
            it.copy(date = date)
        }
    }

    override fun onPlaceNameChanged(placeName: String) {
        _viewState.update {
            it.copy(
                placeName = when (placeName) {
                    "" -> null
                    else -> placeName
                }
            )
        }
    }

    override fun onDescriptionChanged(description: String) {
        _viewState.update {
            it.copy(
                description = when (description) {
                    "" -> null
                    else -> description
                }
            )
        }
    }

    override fun onSubmitButtonClicked() {
        val currentState = viewState.value
        if (!currentState.isAllDataValidated()) {
            viewModelScope.launch(dispatcherProvider.default) {
                Timber.d("Submit button clicked")
                _routeActions.emit(RouteAction.ShowSnackBar)
            }
            return
        }
        if (!savingGuard.compareAndSet(false, true)) return

        _viewState.update { it.copy(isSaving = true) }
        viewModelScope.launch(dispatcherProvider.default) {
            try {
                when (expenseId == null) {
                    true -> performInsertingExpense(currentState)
                    false -> performUpdatingExpense(expenseId, currentState)
                }
                navigationRouter.goBack()
            } catch (e: CancellationException) {
                savingGuard.set(false)
                _viewState.update { it.copy(isSaving = false) }
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Failed to save expense")
                savingGuard.set(false)
                _viewState.update { it.copy(isSaving = false) }
                _routeActions.emit(RouteAction.ShowSaveError)
            }
        }
    }

    private fun ViewState.resolvedTitle(): String =
        title.trim().ifEmpty { chosenCategory()?.name.orEmpty() }

    private fun ViewState.isAllDataValidated(): Boolean =
        resolvedTitle().isNotBlank() && price.amount > BigDecimal.ZERO

    private suspend fun performInsertingExpense(state: ViewState) {
        Timber.d("Inserting expense")
        insertExpense(
            title = state.resolvedTitle(),
            price = state.price,
            date = state.date,
            description = state.description,
            place = state.placeName,
            category = state.chosenCategory(),
            type = state.type,
        )
    }

    private suspend fun performUpdatingExpense(expenseId: Id, state: ViewState) {
        updateExpense(
            id = expenseId,
            title = state.resolvedTitle(),
            price = state.price,
            date = state.date,
            description = state.description,
            place = state.placeName,
            category = state.chosenCategory(),
            type = state.type,
        )
    }

    private fun ViewState.chosenCategory(): Category? =
        chosenCategoryId?.let { _categories.firstOrNull { it.id == chosenCategoryId } }

    override fun onBackClicked() {
        viewModelScope.launch(dispatcherProvider.default) {
            navigationRouter.goBack()
        }
    }

    override fun onDeleteButtonClicked() {
        _viewState.update {
            it.copy(shouldShowDeleteDialog = true)
        }
    }

    override fun onDismissDeleteDialog() {
        _viewState.update {
            it.copy(shouldShowDeleteDialog = false)
        }
    }

    override fun onDeleteConfirmed() {
        viewModelScope.launch(dispatcherProvider.default) {
            _expense.value?.let { expense ->
                _viewState.update {
                    it.copy(shouldShowDeleteDialog = false)
                }
                deleteExpense(expense)
            }

            navigationRouter.goBack()
        }
    }
}