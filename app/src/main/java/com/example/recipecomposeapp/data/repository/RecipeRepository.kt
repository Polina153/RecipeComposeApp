package com.example.recipecomposeapp.data.repository

import com.example.recipecomposeapp.data.model.RecipeDto

interface RecipeRepository {
    fun getRecipeById(recipeId: Int): RecipeDto?
}
