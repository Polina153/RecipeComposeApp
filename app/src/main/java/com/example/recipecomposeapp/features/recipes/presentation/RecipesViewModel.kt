package com.example.recipecomposeapp.features.recipes.presentation

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipecomposeapp.Constants.PARAM_CATEGORY_ID
import com.example.recipecomposeapp.Constants.PARAM_CATEGORY_IMAGE_URL
import com.example.recipecomposeapp.Constants.PARAM_CATEGORY_TITLE
import com.example.recipecomposeapp.data.repository.RecipesRepository
import com.example.recipecomposeapp.features.recipes.presentation.model.RecipesUiState
import com.example.recipecomposeapp.features.recipes.presentation.model.toUiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
class RecipesViewModel(
    private val state: SavedStateHandle,
    private val repository: RecipesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipesUiState())
    val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

    init {
        val categoryId = state.get<Int>(PARAM_CATEGORY_ID)

        val categoryTitle = decodeArgument(
            value = state.get<String>(PARAM_CATEGORY_TITLE),
            defaultValue = "Неизвестная категория"
        )

        val categoryImageUrl = decodeArgument(
            value = state.get<String>(PARAM_CATEGORY_IMAGE_URL),
            defaultValue = ""
        )

        _uiState.update { currentState ->
            currentState.copy(
                category = categoryTitle,
                imageUrl = categoryImageUrl
            )
        }

        if (categoryId == null) {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = false,
                    recipesList = emptyList(),
                    error = "Не удалось определить категорию"
                )
            }

            Log.e(TAG, "Не найден обязательный аргумент $PARAM_CATEGORY_ID")
        } else {
            loadRecipes(categoryId)
        }
    }

    private fun loadRecipes(categoryId: Int) {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val recipes = repository
                    .getRecipesByCategory(categoryId)
                    .map { it.toUiModel() }

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        recipesList = recipes
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка при загрузке рецептов категории $categoryId", e)

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        recipesList = emptyList(),
                        error = "Не удалось загрузить рецепты. Проверьте соединение."
                    )
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun decodeArgument(
        value: String?,
        defaultValue: String
    ): String {
        return if (value.isNullOrBlank()) {
            defaultValue
        } else {
            URLDecoder.decode(value, StandardCharsets.UTF_8)
        }
    }

    private companion object {
        const val TAG = "RecipesViewModel"
    }
}
