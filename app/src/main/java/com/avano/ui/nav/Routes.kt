package com.avano.ui.nav

object Routes {
    const val HOME = "home"
    const val MODULE = "module/{moduleId}"
    const val LESSON = "lesson/{lessonId}"
    const val QUIZ = "quiz/{lessonId}"
    const val EXERCISES = "exercises/{lessonId}/{moduleId}"
    const val DIET = "diet"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
    const val ADMIN = "admin"
    const val SCIENCE = "science"
    const val SCIENCE_ARTICLE = "science/{articleId}"

    fun module(id: String) = "module/$id"
    fun lesson(id: String) = "lesson/$id"
    fun quiz(id: String) = "quiz/$id"
    fun exercises(lessonId: String, moduleId: String) = "exercises/$lessonId/$moduleId"
    fun scienceArticle(id: String) = "science/$id"
}
