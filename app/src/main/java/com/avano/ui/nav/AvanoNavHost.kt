package com.avano.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.avano.AvanoApp
import com.avano.di.AppContainer
import com.avano.ui.screens.diet.DietScreen
import com.avano.ui.screens.admin.AdminScreen
import com.avano.ui.screens.exercises.ExercisesScreen
import com.avano.ui.screens.home.HomeScreen
import com.avano.ui.screens.lesson.LessonScreen
import com.avano.ui.screens.module.ModuleScreen
import com.avano.ui.screens.profile.ProfileScreen
import com.avano.ui.screens.quiz.QuizScreen
import com.avano.ui.screens.science.ScienceArticleScreen
import com.avano.ui.screens.science.ScienceLibraryScreen
import com.avano.ui.screens.settings.SettingsScreen

@Composable
fun AvanoNavHost(navController: NavHostController = rememberNavController()) {
    val container: AppContainer = (LocalContext.current.applicationContext as AvanoApp).container

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                container = container,
                onOpenModule = { navController.navigate(Routes.module(it)) },
                onOpenDiet = { navController.navigate(Routes.DIET) },
                onOpenProfile = { navController.navigate(Routes.PROFILE) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                onOpenScience = { navController.navigate(Routes.SCIENCE) }
            )
        }
        composable(
            Routes.MODULE,
            arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
        ) { back ->
            val moduleId = back.arguments?.getString("moduleId").orEmpty()
            ModuleScreen(
                container = container,
                moduleId = moduleId,
                onBack = { navController.popBackStack() },
                onOpenLesson = { navController.navigate(Routes.lesson(it)) }
            )
        }
        composable(
            Routes.LESSON,
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { back ->
            val lessonId = back.arguments?.getString("lessonId").orEmpty()
            LessonScreen(
                container = container,
                lessonId = lessonId,
                onBack = { navController.popBackStack() },
                onStartQuiz = { navController.navigate(Routes.quiz(lessonId)) }
            )
        }
        composable(
            Routes.QUIZ,
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { back ->
            val lessonId = back.arguments?.getString("lessonId").orEmpty()
            QuizScreen(
                container = container,
                lessonId = lessonId,
                onBack = { navController.popBackStack() },
                onGoToExercises = { moduleId ->
                    navController.navigate(Routes.exercises(lessonId, moduleId)) {
                        popUpTo(Routes.quiz(lessonId)) { inclusive = true }
                    }
                }
            )
        }
        composable(
            Routes.EXERCISES,
            arguments = listOf(
                navArgument("lessonId") { type = NavType.StringType },
                navArgument("moduleId") { type = NavType.StringType }
            )
        ) { back ->
            val lessonId = back.arguments?.getString("lessonId").orEmpty()
            val moduleId = back.arguments?.getString("moduleId").orEmpty()
            ExercisesScreen(
                container = container,
                lessonId = lessonId,
                onBack = { navController.popBackStack(Routes.module(moduleId), inclusive = false) },
                onFinished = { navController.popBackStack(Routes.module(moduleId), inclusive = false) }
            )
        }
        composable(Routes.DIET) {
            DietScreen(
                container = container,
                onBack = { navController.popBackStack() },
                onEditProfile = { navController.navigate(Routes.PROFILE) }
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                container = container,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                container = container,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ADMIN) {
            AdminScreen(
                container = container,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SCIENCE) {
            ScienceLibraryScreen(
                onBack = { navController.popBackStack() },
                onOpenArticle = { navController.navigate(Routes.scienceArticle(it)) }
            )
        }
        composable(
            Routes.SCIENCE_ARTICLE,
            arguments = listOf(navArgument("articleId") { type = NavType.StringType })
        ) { back ->
            val articleId = back.arguments?.getString("articleId").orEmpty()
            ScienceArticleScreen(
                articleId = articleId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
