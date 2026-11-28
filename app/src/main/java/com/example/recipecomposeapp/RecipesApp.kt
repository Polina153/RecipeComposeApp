package com.example.recipecomposeapp

//import com.example.recipecomposeapp.Constants.KEY_RECIPE_OBJECT
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.recipecomposeapp.Constants.PARAM_CATEGORY_ID
import com.example.recipecomposeapp.Constants.PARAM_CATEGORY_IMAGE_URL
import com.example.recipecomposeapp.Constants.PARAM_CATEGORY_TITLE
import com.example.recipecomposeapp.Constants.PARAM_RECIPE_ID
import com.example.recipecomposeapp.core.network.RecipesNetwork
import com.example.recipecomposeapp.data.repository.RecipesRepositoryImpl
import com.example.recipecomposeapp.features.categories.ui.CategoriesScreen
import com.example.recipecomposeapp.features.details.presentation.RecipeDetailsViewModel
import com.example.recipecomposeapp.features.details.ui.RecipeDetailsScreen
import com.example.recipecomposeapp.features.favorites.ui.FavoritesScreen
import com.example.recipecomposeapp.features.recipes.presentation.RecipesViewModel
import com.example.recipecomposeapp.features.recipes.ui.RecipesScreen
import com.example.recipecomposeapp.ui.navigation.BottomNavigation
import com.example.recipecomposeapp.ui.theme.RecipeComposeAppTheme
import com.example.recipecomposeapp.util.FavoriteDataStoreManager

@Composable
fun RecipesApp(deepLinkIntent: Intent?) {

    val navController = rememberNavController()
    val repository =
        remember { RecipesRepositoryImpl(recipesApiService = RecipesNetwork.apiService) }

    // Обрабатываем deep link
    LaunchedEffect(deepLinkIntent) {
        deepLinkIntent?.data?.let { uri: Uri ->
            // Извлекаем id рецепта из URI
            // URI вида: recipeapp://recipe/123 или https://recipes.androidsprint.ru/recipe/123
            val recipeId = uri.lastPathSegment?.toIntOrNull()
            if (recipeId != null) {
                navController.navigate(Destination.Details.createRoute(recipeId)) {
                    // Убираем из back stack промежуточные экраны,
                    // чтобы при «назад» не возвращаться на пустой Categories
                    popUpTo(Destination.Categories.route) { inclusive = false }
                }
            }
        }
    }

    RecipeComposeAppTheme() {
        Scaffold(
            bottomBar = { BottomNavigation(navController) }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Destination.Categories.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(
                    Destination.Categories.route
                ) {
                    CategoriesScreen(
                        onCategoryClick = { categoryId, categoryTitle, categoryImageUrl ->
                            navController.navigate(
                                Destination.Recipes.createRoute(
                                    categoryId,
                                    categoryTitle,
                                    categoryImageUrl
                                )
                            )
                        }
                    )

                }
                composable(
                    Destination.Favorites.route
                ) {
                    FavoritesScreen(
                        onRecipeClick = { recipeId ->
                            navController.navigate(Destination.Details.createRoute(recipeId))
                        }
                    )
                }
                composable(
                    Destination.Recipes.route,
                    arguments = listOf(
                        navArgument(PARAM_CATEGORY_ID) { type = NavType.IntType },
                        navArgument(PARAM_CATEGORY_TITLE) {
                            type =
                                NavType.StringType
                        },
                        navArgument(PARAM_CATEGORY_IMAGE_URL) {
                            type = NavType.StringType
                        })
                ) { backStackEntry ->
                    val recipesViewModel = remember(backStackEntry) {
                        RecipesViewModel(
                            state = backStackEntry.savedStateHandle,
                            repository = repository
                        )
                    }
                    RecipesScreen(
                        modifier = Modifier,
                        onRecipeClick = { recipeId, recipe ->
                            // navController.currentBackStackEntry?.savedStateHandle[KEY_RECIPE_OBJECT] =
                            //   recipe
                            navController.navigate(Destination.Details.createRoute(recipeId))
                        },
                        viewModel = recipesViewModel
                    )
                }
                composable(
                    Destination.Details.route,
                    arguments = listOf(navArgument(PARAM_RECIPE_ID) { type = NavType.IntType }),
                    deepLinks = listOf(navDeepLink {
                        uriPattern = "recipeapp://recipe/{$PARAM_RECIPE_ID}"
                    })
                ) { backStackEntry ->
                    //val recipeId =
                    //backStackEntry.arguments?.getInt(PARAM_RECIPE_ID) ?: return@composable
                    //val recipe = getRecipeById(recipeId)?.toUiModel()
                    val context = LocalContext.current
                    val viewModel = remember(backStackEntry) {
                        RecipeDetailsViewModel(
                            context.applicationContext as Application,
                            backStackEntry.savedStateHandle,
                            repository,
                            favoriteDataStoreManager = FavoriteDataStoreManager(context)
                        )
                    }
                    RecipeDetailsScreen(
                        modifier = Modifier,
                        //viewModel(factory = RecipeDetailsViewModel.Factory)
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
