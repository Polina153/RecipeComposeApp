package com.example.recipecomposeapp.data.repository

import com.example.recipecomposeapp.core.network.api.RecipesApiService
import com.example.recipecomposeapp.data.model.CategoryDto
import com.example.recipecomposeapp.data.model.RecipeDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RecipesRepositoryImpl(val recipesApiService: RecipesApiService) : RecipesRepository {
    override suspend fun getCategories(): List<CategoryDto>? {
        return safeCall { recipesApiService.getCategories() }
    }

    override suspend fun getRecipesByCategory(categoryId: Int): List<RecipeDto>? {
        return safeCall { recipesApiService.getRecipesByCategory(categoryId) }
    }

    override suspend fun getRecipe(recipeId: Int): RecipeDto? {
        return safeCall { recipesApiService.getRecipeById(recipeId) }
    }

    private suspend fun <T> safeCall(block: suspend () -> T?): T? = try {
        withContext(Dispatchers.IO) {
            block()
        }
    } catch (e: Exception) {
        null
    }
}
