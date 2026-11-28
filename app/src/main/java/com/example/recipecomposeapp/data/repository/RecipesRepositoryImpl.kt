package com.example.recipecomposeapp.data.repository

import android.util.Log
import com.example.recipecomposeapp.core.network.api.RecipesApiService
import com.example.recipecomposeapp.data.model.CategoryDto
import com.example.recipecomposeapp.data.model.RecipeDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RecipesRepositoryImpl(
    private val recipesApiService: RecipesApiService
) : RecipesRepository {

    override suspend fun getCategories(): List<CategoryDto> {
        return try {
            withContext(Dispatchers.IO) {
                recipesApiService.getCategories()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка при загрузке категорий", e)
            emptyList()
        }
    }

    override suspend fun getRecipesByCategory(categoryId: Int): List<RecipeDto> {
        return try {
            withContext(Dispatchers.IO) {
                recipesApiService.getRecipesByCategory(categoryId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                TAG,
                "Ошибка при загрузке рецептов категории $categoryId",
                e
            )
            emptyList()
        }
    }

    override suspend fun getRecipe(recipeId: Int): RecipeDto {
        return try {
            withContext(Dispatchers.IO) {
                recipesApiService.getRecipeById(recipeId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                TAG,
                "Ошибка при загрузке рецепта $recipeId",
                e
            )
            throw e
        }
    }

    private companion object {
        const val TAG = "RecipesRepository"
    }
}
