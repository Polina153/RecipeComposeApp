package com.example.recipecomposeapp.features.details.presentation

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.recipecomposeapp.Constants.PARAM_RECIPE_ID
import com.example.recipecomposeapp.data.repository.RecipesRepository
import com.example.recipecomposeapp.features.details.presentation.model.RecipeDetailsUiState
import com.example.recipecomposeapp.features.recipes.presentation.model.IngredientUiModel
import com.example.recipecomposeapp.features.recipes.presentation.model.toUiModel
import com.example.recipecomposeapp.util.FavoriteDataStoreManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

const val TAG = "Exception"

class RecipeDetailsViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle,
    private val repository: RecipesRepository,
    private val favoriteDataStoreManager: FavoriteDataStoreManager
) : AndroidViewModel(application) {

    private val recipeId: Int = checkNotNull(
        savedStateHandle[PARAM_RECIPE_ID]
    ) {
        "В маршруте Details отсутствует обязательный параметр $PARAM_RECIPE_ID"
    }

    // Базовое состояние — объявляем ДО uiState
    private val _baseState = MutableStateFlow(RecipeDetailsUiState())

    // Объединяем базовое состояние и поток избранного
    val uiState: StateFlow<RecipeDetailsUiState> =
        combine(
            _baseState,
            favoriteDataStoreManager.isFavoriteFlow(recipeId)
        ) { state, isFavorite ->
            state.copy(
                isFavorite = isFavorite,
                scaledIngredients = state.recipe
                    ?.scaleIngredients(state.currentPortions)
                    .orEmpty()
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = RecipeDetailsUiState()
        )

    init {
        loadRecipe()
    }

    fun loadRecipe() {
        viewModelScope.launch {
            try {
                _baseState.update {
                    it.copy(isLoading = true, error = null)
                }

                val recipe = repository.getRecipe(recipeId)?.toUiModel()

                if (recipe == null) {
                    _baseState.update {
                        it.copy(
                            isLoading = false,
                            error = "Рецепт с ID $recipeId не найден"
                        )
                    }
                    return@launch
                }

                _baseState.update {
                    it.copy(
                        recipe = recipe,
                        currentPortions = recipe.servings,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e(
                    TAG,
                    "Не удалось загрузить рецепт \$recipeId"
                )
                _baseState.update {
                    it.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
            }

        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            favoriteDataStoreManager.toggleFavorite(recipeId)
        }
    }

    fun updatePortions(count: Int) {
        _baseState.update { state ->
            state.copy(
                currentPortions = count.coerceIn(
                    MIN_PORTIONS,
                    MAX_PORTIONS
                )
            )
        }
    }

    companion object {
        const val MIN_PORTIONS = 1
        const val MAX_PORTIONS = 12
    }
}

private fun com.example.recipecomposeapp.features.recipes.presentation.model.RecipeUiModel.scaleIngredients(
    portions: Int
): List<IngredientUiModel> {
    if (servings <= 0 || portions <= 0) return ingredients

    val multiplier = portions.toDouble() / servings

    return ingredients.map { ingredient ->
        ingredient.copy(
            amount = ingredient.amount?.let { amount ->
                (amount * multiplier * 100).roundToInt() / 100.0
            }
        )
    }
}
