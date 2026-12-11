package com.github.pploszczyca.expensetrackerv2.features.category_settings

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.pploszczyca.expensetrackerv2.common_kotlin.coroutines.DispatcherProvider
import com.github.pploszczyca.expensetrackerv2.domain.Category
import com.github.pploszczyca.expensetrackerv2.domain.Id
import com.github.pploszczyca.expensetrackerv2.navigation.contract.NavigationRouter
import com.github.pploszczyca.expensetrackerv2.usecases.category.DeleteCategory
import com.github.pploszczyca.expensetrackerv2.usecases.category.InsertCategory
import com.github.pploszczyca.expensetrackerv2.usecases.category.ObserveCategories
import com.github.pploszczyca.expensetrackerv2.usecases.category.UpdateCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class CategorySettingsViewModel @Inject constructor(
    observeCategories: ObserveCategories,
    private val insertCategory: InsertCategory,
    private val updateCategory: UpdateCategory,
    private val deleteCategory: DeleteCategory,
    private val navigationRouter: NavigationRouter,
    private val dispatcherProvider: DispatcherProvider,
) : ViewModel() {
    val categories: Flow<List<Category>> = observeCategories()

    private val _id: MutableState<Id?> = mutableStateOf(null)

    private val _name = mutableStateOf("")
    val name: State<String> = _name

    private val _isNameError = mutableStateOf(false)
    val isNameError: State<Boolean> = _isNameError

    private val _isDialogFormVisible = mutableStateOf(false)
    val isDialogFormVisible: State<Boolean> = _isDialogFormVisible

    private val _isDeleteDialogFormVisible = mutableStateOf(false)
    val isDeleteDialogFormVisible: State<Boolean> = _isDeleteDialogFormVisible

    private val isSubmitting = AtomicBoolean(false)
    private val isDeleting = AtomicBoolean(false)

    fun onEvent(event: CategorySettingsEvent) {
        when (event) {
            is CategorySettingsEvent.NameChange -> {
                _name.value = event.value
                _isNameError.value = false
            }

            is CategorySettingsEvent.CloseDeleteDialog -> closeDialog(_isDeleteDialogFormVisible)

            is CategorySettingsEvent.CloseFormDialog -> {
                closeDialog(_isDialogFormVisible)
                _isNameError.value = false
            }

            is CategorySettingsEvent.OpenDeleteDialog -> {
                setIdNameAndType(event.value)
                openDialog(_isDeleteDialogFormVisible)
            }

            is CategorySettingsEvent.OpenFormDialog -> {
                setIdNameAndType(event.value)
                _isNameError.value = false
                openDialog(_isDialogFormVisible)
            }

            is CategorySettingsEvent.DialogFormSubmit -> submitForm()

            is CategorySettingsEvent.DeleteDialogSubmit -> submitDelete()

            CategorySettingsEvent.OnBackButtonClicked -> {
                viewModelScope.launch(dispatcherProvider.default) {
                    navigationRouter.goBack()
                }
            }
        }
    }

    private fun submitForm() {
        val trimmedName = _name.value.trim()
        if (trimmedName.isBlank()) {
            _isNameError.value = true
            return
        }
        launchGuarded(isSubmitting) {
            _name.value = trimmedName
            insertOrUpdate(makeCategoryFromState())
            closeDialog(_isDialogFormVisible)
        }
    }

    private fun submitDelete() {
        launchGuarded(isDeleting) {
            deleteCategory(makeCategoryFromState())
            closeDialog(_isDeleteDialogFormVisible)
        }
    }

    private fun launchGuarded(guard: AtomicBoolean, block: suspend () -> Unit) {
        if (!guard.compareAndSet(false, true)) return

        viewModelScope.launch(dispatcherProvider.default) {
            try {
                block()
            } finally {
                guard.set(false)
            }
        }
    }

    fun isThisNewCategory(): Boolean =
        _id.value == null

    private fun openDialog(state: MutableState<Boolean>) {
        state.value = true
    }

    private fun closeDialog(state: MutableState<Boolean>) {
        state.value = false
    }

    private fun setIdNameAndType(category: Category?) {
        _id.value = category?.id
        _name.value = category?.name.orEmpty()
    }

    private suspend fun insertOrUpdate(category: Category) {
        if (isThisNewCategory()) {
            insertCategory(category)
        } else {
            updateCategory(category)
        }
    }

    private fun makeCategoryFromState(): Category =
        when (val id = _id.value) {
            null -> Category.new(name = name.value)
            else -> Category(id = id, name = name.value)
        }
}