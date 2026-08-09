package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Ideas : Screen("ideas?category={category}&status={status}&favoriteOnly={favoriteOnly}") {
        fun createRoute(category: String? = null, status: String? = null, favoriteOnly: Boolean = false): String {
            val catParam = if (!category.isNullOrBlank()) "category=$category" else ""
            val statusParam = if (!status.isNullOrBlank()) "status=$status" else ""
            val favParam = if (favoriteOnly) "favoriteOnly=true" else ""
            val queryParams = listOf(catParam, statusParam, favParam).filter { it.isNotEmpty() }.joinToString("&")
            return if (queryParams.isNotEmpty()) "ideas?$queryParams" else "ideas"
        }
    }
    object CreateIdea : Screen("create_idea?ideaId={ideaId}") {
        fun createRoute(ideaId: Long? = null): String {
            return if (ideaId != null && ideaId > 0) "create_idea?ideaId=$ideaId" else "create_idea"
        }
    }
    object IdeaDetails : Screen("idea_details/{ideaId}") {
        fun createRoute(ideaId: Long): String = "idea_details/$ideaId"
    }
    object Tasks : Screen("tasks")
    object Statistics : Screen("statistics")
    object Profile : Screen("profile")
    object RecycleBin : Screen("recycle_bin")
    object ActivityCalendar : Screen("activity_calendar")
}
