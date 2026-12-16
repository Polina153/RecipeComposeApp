package com.example.recipecomposeapp.features.categories.presentation.model

import androidx.compose.runtime.Immutable
import com.example.recipecomposeapp.Constants.toImageUrl
import com.example.recipecomposeapp.data.model.CategoryDto

@Immutable
data class CategoryUiModel(
    val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String
)

fun CategoryDto.toUiModel(): CategoryUiModel {
    return CategoryUiModel(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl.toImageUrl(),
    )

}
