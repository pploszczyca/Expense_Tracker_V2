package com.github.pploszczyca.expensetrackerv2.expense_form.view_model

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.common_kotlin.currencyFormatter.CurrencyFormatter
import com.github.pploszczyca.expensetrackerv2.common_kotlin.extensions.updateTransform
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Expense
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDate
import com.github.pploszczyca.expensetrackerv2.domain.ExpenseDraft
import com.github.pploszczyca.expensetrackerv2.domain.ExpensePreset
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.domain.Price
import com.github.pploszczyca.expensetrackerv2.features.expense_form.R
import com.github.pploszczyca.expensetrackerv2.navigation.contract.ExpenseDraftStore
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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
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
    private val getExpensesTitles: GetExpensesTitles,
    private val getExpensesPlaces: GetExpensesPlaces,
    getCategories: GetCategories,
    getExpense: GetExpense,
    private val insertExpense: InsertExpense,
    private val updateExpense: UpdateExpense,
    private val dispatcherProvider: DispatcherProvider,
    private val navigationRouter: NavigationRouter,
    private val currencyFormatter: CurrencyFormatter,
    private val deleteExpense: DeleteExpense,
    private val getAutoFillSuggestion: GetAutoFillSuggestion,
    private val getQuickExpensePresets: GetQuickExpensePresets,
    expenseDraftStore: ExpenseDraftStore,
) : ExpenseFormViewModel() {

    private val expenseId: Id? = savedStateHandle.get<String>("EXPENSE_ID")?.let(Id::from)
    private val initialDraft: ExpenseDraft? = if (expenseId == null) expenseDraftStore.consume() else null

    @Volatile
    private var _categories: List<Category> = emptyList()

    private val savingGuard = AtomicBoolean(false)
    private val initialCategoriesLoaded = CompletableDeferred<Unit>()
    private var autoFillJob: Job? = null

    @Volatile
    private var userTouchedCategory: Boolean = initialDraft?.categoryId != null
    @Volatile
    private var userTouchedPlace: Boolean = !initialDraft?.place.isNullOrBlank()
    @Volatile
    private var userTouchedType: Boolean = initialDraft?.type != null
    @Volatile
    private var lastAutoFilledPlace: String? = null

    private val _viewState: MutableStateFlow<ViewState> = MutableStateFlow(
        if (expenseId == null) {
            ViewState(
                isLoading = false,
                title = initialDraft?.title.orEmpty(),
                price = initialDraft?.price ?: Price.ZERO,
                priceInput = initialDraft?.price?.let { currencyFormatter.sanitizeInput(it.toString()) }.orEmpty(),
                chosenCategoryId = initialDraft?.categoryId,
                date = initialDraft?.date ?: ExpenseDate.now(),
                placeName = initialDraft?.place?.takeIf { it.isNotBlank() },
                description = initialDraft?.description?.takeIf { it.isNotBlank() },
                type = initialDraft?.type ?: Expense.Type.Outgo,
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
            createViewState(
                getExpense = getExpense,
                getCategories = getCategories,
                getExpensesTitles = getExpensesTitles,
                getExpensesPlaces = getExpensesPlaces,
            )
        }
        triggerInitialDraftAutoFill()
    }

    private suspend fun createViewState(
        getExpense: GetExpense,
        getCategories: GetCategories,
        getExpensesTitles: GetExpensesTitles,
        getExpensesPlaces: GetExpensesPlaces
    ) {
        try {
            val initialData = coroutineScope {
                val expenseDeferred = expenseId?.let { id -> async { getExpense(id) } }
                val categoriesDeferred = async { getCategories() }
                val titlesDeferred = async { getExpensesTitles() }
                val placesDeferred = async { getExpensesPlaces() }
                val quickPresetsDeferred = async {
                    if (expenseId == null) getQuickExpensePresets() else emptyList()
                }

                InitialFormData(
                    expense = expenseDeferred?.await(),
                    categories = categoriesDeferred.await(),
                    previousTitles = titlesDeferred.await(),
                    previousPlaceNames = placesDeferred.await(),
                    quickPresets = quickPresetsDeferred.await(),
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

            _viewState.updateTransform {
                when (expense) {
                    null -> {
                        val validChosenCategoryId =
                            chosenCategoryId?.takeIf { id -> categories.any { it.id == id } }
                        if (chosenCategoryId != null && validChosenCategoryId == null) {
                            userTouchedCategory = false
                        }
                        copy(
                            isLoading = false,
                            chosenCategoryId = validChosenCategoryId,
                            categories = mapToViewStateCategories(categories, validChosenCategoryId),
                            submitButtonText = submitButtonTextId,
                            previousTitles = previousTitles,
                            previousPlaceNames = previousPlaceNames,
                            quickPresets = initialData.quickPresets,
                            shouldOpenKeyboard = true,
                        )
                    }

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
        } finally {
            initialCategoriesLoaded.complete(Unit)
        }
    }

    private data class InitialFormData(
        val expense: Expense?,
        val categories: List<Category>,
        val previousTitles: List<String>,
        val previousPlaceNames: List<String>,
        val quickPresets: List<ExpensePreset>,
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
        if (expenseId != null) return
        autoFillJob?.cancel()
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        launchTitleAutoFill(trimmed)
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
        userTouchedType = true
        _viewState.updateTransform {
            copy(type = Expense.Type.Income)
        }
    }

    override fun onOutgoValueChanged() {
        userTouchedType = true
        _viewState.updateTransform {
            copy(type = Expense.Type.Outgo)
        }
    }

    override fun onToggleType() {
        userTouchedType = true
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
        userTouchedCategory = true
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
        userTouchedPlace = true
        lastAutoFilledPlace = null
        _viewState.update {
            it.copy(
                placeName = when (placeName) {
                    "" -> null
                    else -> placeName
                }
            )
        }
        if (expenseId != null || userTouchedCategory) return
        autoFillJob?.cancel()
        val trimmed = placeName.trim()
        if (trimmed.isEmpty()) return
        launchPlaceAutoFill(trimmed)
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

    override fun onPresetSelected(preset: ExpensePreset) {
        if (expenseId != null) return
        autoFillJob?.cancel()
        val validCategoryId = preset.categoryId?.takeIf { id -> _categories.any { it.id == id } }
        userTouchedCategory = validCategoryId != null
        userTouchedPlace = !preset.place.isNullOrBlank()
        lastAutoFilledPlace = null
        userTouchedType = true

        _viewState.updateTransform {
            copy(
                title = preset.title,
                price = preset.price,
                priceInput = currencyFormatter.sanitizeInput(preset.price.toString()),
                type = preset.type,
                chosenCategoryId = validCategoryId,
                categories = mapToViewStateCategories(_categories, validCategoryId),
                placeName = preset.place?.takeIf { it.isNotBlank() },
            )
        }
    }

    override fun onSubmitButtonClicked() {
        submitWithGuard { currentState ->
            when (expenseId == null) {
                true -> performInsertingExpense(currentState)
                false -> performUpdatingExpense(expenseId, currentState)
            }
            navigationRouter.goBack()
        }
    }

    override fun onSaveAndAddAnotherClicked() {
        if (expenseId != null) return
        submitWithGuard { currentState ->
            performInsertingExpense(currentState)
            val (refreshedTitles, refreshedPlaces, refreshedPresets) = try {
                coroutineScope {
                    val titlesDeferred = async { getExpensesTitles() }
                    val placesDeferred = async { getExpensesPlaces() }
                    val presetsDeferred = async { getQuickExpensePresets() }
                    Triple(titlesDeferred.await(), placesDeferred.await(), presetsDeferred.await())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.w(e, "Failed to refresh form metadata after save")
                Triple(
                    currentState.previousTitles,
                    currentState.previousPlaceNames,
                    currentState.quickPresets,
                )
            }
            resetFormAfterSave(
                refreshedTitles = refreshedTitles,
                refreshedPlaces = refreshedPlaces,
                refreshedPresets = refreshedPresets,
            )
            _routeActions.emit(RouteAction.ShowAddedConfirmation)
        }
    }

    private fun submitWithGuard(action: suspend (ViewState) -> Unit) {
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
                action(currentState)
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

    private fun resetFormAfterSave(
        refreshedTitles: List<String>,
        refreshedPlaces: List<String>,
        refreshedPresets: List<ExpensePreset>,
    ) {
        autoFillJob?.cancel()
        userTouchedCategory = false
        userTouchedPlace = false
        lastAutoFilledPlace = null
        userTouchedType = false
        savingGuard.set(false)

        _viewState.updateTransform {
            copy(
                title = "",
                price = Price.ZERO,
                priceInput = "",
                chosenCategoryId = null,
                categories = mapToViewStateCategories(_categories, null),
                date = ExpenseDate.now(),
                placeName = null,
                description = null,
                type = Expense.Type.Outgo,
                previousTitles = refreshedTitles,
                previousPlaceNames = refreshedPlaces,
                quickPresets = refreshedPresets,
                isSaving = false,
                formResetCount = formResetCount + 1,
            )
        }
    }

    private fun triggerInitialDraftAutoFill() {
        val draft = initialDraft ?: return
        if (draft.categoryId != null) return
        val trimmedTitle = draft.title?.trim().orEmpty()
        if (trimmedTitle.isNotEmpty()) {
            launchTitleAutoFill(trimmedTitle)
            return
        }
        val trimmedPlace = draft.place?.trim().orEmpty()
        if (trimmedPlace.isNotEmpty()) {
            launchPlaceAutoFill(trimmedPlace)
        }
    }

    private fun launchTitleAutoFill(trimmedTitle: String) {
        autoFillJob = viewModelScope.launch(dispatcherProvider.default) {
            initialCategoriesLoaded.await()
            val suggestion = getAutoFillSuggestion.byTitle(trimmedTitle) ?: return@launch
            _viewState.updateTransform {
                if (!title.trim().equals(trimmedTitle, ignoreCase = true)) return@updateTransform this
                val suggestedCategoryId = if (!userTouchedCategory) {
                    suggestion.categoryId?.takeIf { id -> _categories.any { it.id == id } }
                } else {
                    null
                }
                val newCategoryId = suggestedCategoryId ?: chosenCategoryId
                val shouldAutoFillPlace =
                    !userTouchedPlace &&
                        (placeName.isNullOrBlank() || placeName == lastAutoFilledPlace) &&
                        !suggestion.place.isNullOrBlank()
                val newPlace = if (shouldAutoFillPlace) {
                    suggestion.place.also { lastAutoFilledPlace = it }
                } else {
                    placeName
                }
                val newType = if (!userTouchedType) suggestion.type ?: type else type
                copy(
                    chosenCategoryId = newCategoryId,
                    categories = mapToViewStateCategories(_categories, newCategoryId),
                    placeName = newPlace,
                    type = newType,
                )
            }
        }
    }

    private fun launchPlaceAutoFill(trimmedPlace: String) {
        autoFillJob = viewModelScope.launch(dispatcherProvider.default) {
            initialCategoriesLoaded.await()
            val suggestion = getAutoFillSuggestion.byPlace(trimmedPlace) ?: return@launch
            _viewState.updateTransform {
                if (userTouchedCategory || !placeName?.trim().equals(trimmedPlace, ignoreCase = true)) {
                    return@updateTransform this
                }
                val suggestedCategoryId =
                    suggestion.categoryId?.takeIf { id -> _categories.any { it.id == id } }
                        ?: return@updateTransform this
                copy(
                    chosenCategoryId = suggestedCategoryId,
                    categories = mapToViewStateCategories(_categories, suggestedCategoryId),
                )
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