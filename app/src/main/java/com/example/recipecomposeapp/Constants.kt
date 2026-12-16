package com.example.recipecomposeapp

object Constants {
    const val ASSETS_URI_PREFIX = "file:///android_asset/"
        //const val KEY_RECIPE_OBJECT = "Key recipe object"

    const val IMAGES_BASE_URL = "https://recipes.aisprints.ru/api/images/"

    // Deep Links
    const val DEEP_LINK_BASE_URL = "https://recipes.androidsprint.ru"
    const val PARAM_RECIPE_ID = "recipeId"
    const val PARAM_CATEGORY_ID = "categoryId"
    const val PARAM_CATEGORY_TITLE = "categoryTitle"
    const val PARAM_CATEGORY_IMAGE_URL = "categoryImageUrl"

    const val PREF_KEY = "recipe_app_prefs"

    const val DEFAULT_PORTIONS: Int = 1

    fun createRecipeDeepLink(recipeId: Int): String {
        return "$DEEP_LINK_BASE_URL/recipe/$recipeId"
    }

    fun String.toImageUrl(): String = when {
        isBlank() -> ""
        startsWith("http") -> this
        else -> IMAGES_BASE_URL + trimStart('/')
    }
}
