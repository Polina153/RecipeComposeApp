package com.example.recipecomposeapp.features.categories.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipecomposeapp.data.repository.RecipesRepository
import com.example.recipecomposeapp.features.categories.presentation.model.CategoriesUiState
import com.example.recipecomposeapp.features.categories.presentation.model.toUiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoriesViewModel(
    private val repository: RecipesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoriesUiState())
    val uiState: StateFlow<CategoriesUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val categories = repository
                    .getCategories()
                    .map { it.toUiModel() }

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        categories = categories
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "Ошибка при загрузке категорий",
                    e
                )

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        categories = emptyList(),
                        error = "Не удалось загрузить категории. Проверьте соединение."
                    )
                }
            }
        }
    }

    private companion object {
        const val TAG = "CategoriesViewModel"
    }
}
