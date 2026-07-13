package com.example.nexora.features.community.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nexora.features.community.presentation.discussions.CreateDiscussionScreen
import com.example.nexora.features.community.presentation.discussions.DiscussionDetailScreen
import com.example.nexora.features.community.presentation.discussions.DiscussionsListScreen
import com.example.nexora.features.community.presentation.lostfound.CreateLostFoundScreen
import com.example.nexora.features.community.presentation.lostfound.LostFoundDetailScreen
import com.example.nexora.features.community.presentation.lostfound.LostFoundListScreen
import com.example.nexora.features.community.presentation.marketplace.CreateListingScreen
import com.example.nexora.features.community.presentation.marketplace.MarketplaceDetailScreen
import com.example.nexora.features.community.presentation.marketplace.MarketplaceListScreen
import com.example.nexora.features.community.presentation.notifications.NotificationsScreen
import com.example.nexora.features.community.presentation.people.PeopleDirectoryScreen
import com.example.nexora.features.community.presentation.people.PeopleProfileScreen
import com.example.nexora.features.community.presentation.search.CommunitySearchScreen
import com.example.nexora.features.community.presentation.teamfinder.CreateTeamScreen
import com.example.nexora.features.community.presentation.teamfinder.TeamDetailScreen
import com.example.nexora.features.community.presentation.teamfinder.TeamFinderListScreen

object CommunityRoutes {
    const val LOST_FOUND = "lost_found"
    const val LOST_FOUND_DETAILS = "lost_found/{id}"
    const val CREATE_LOST_FOUND = "create_lost_found"
    
    const val TEAM_FINDER = "team_finder"
    const val TEAM_DETAILS = "team_details/{id}"
    const val CREATE_TEAM = "create_team"
    
    const val MARKETPLACE = "marketplace"
    const val MARKETPLACE_DETAILS = "marketplace/{id}"
    const val CREATE_LISTING = "create_listing"
    
    const val DISCUSSIONS = "discussions"
    const val DISCUSSION_DETAILS = "discussion_details/{id}?highlightedCommentId={highlightedCommentId}"
    const val CREATE_DISCUSSION = "create_discussion"
    
    const val PEOPLE_DIRECTORY = "people_directory"
    const val PEOPLE_PROFILE = "people_profile/{uid}"
    
    const val COMMUNITY_SEARCH = "community_search"
    const val COMMUNITY_NOTIFICATIONS = "community_notifications"
    const val MODERATION_PANEL = "moderation_panel"
}

fun NavGraphBuilder.communityNavGraph(navController: NavController) {
    // --- Lost & Found ---
    composable(CommunityRoutes.LOST_FOUND) {
        LostFoundListScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToDetails = { id -> navController.navigate("lost_found/$id") },
            onNavigateToCreate = { navController.navigate(CommunityRoutes.CREATE_LOST_FOUND) }
        )
    }
    
    composable(
        route = CommunityRoutes.LOST_FOUND_DETAILS,
        arguments = listOf(navArgument("id") { type = NavType.StringType })
    ) {
        LostFoundDetailScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(CommunityRoutes.CREATE_LOST_FOUND) {
        CreateLostFoundScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // --- Team Finder ---
    composable(CommunityRoutes.TEAM_FINDER) {
        TeamFinderListScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToDetails = { id -> navController.navigate("team_details/$id") },
            onNavigateToCreate = { navController.navigate(CommunityRoutes.CREATE_TEAM) }
        )
    }
    
    composable(
        route = CommunityRoutes.TEAM_DETAILS,
        arguments = listOf(navArgument("id") { type = NavType.StringType })
    ) {
        TeamDetailScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(CommunityRoutes.CREATE_TEAM) {
        CreateTeamScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // --- Marketplace ---
    composable(CommunityRoutes.MARKETPLACE) {
        MarketplaceListScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToDetails = { id -> navController.navigate("marketplace/$id") },
            onNavigateToCreate = { navController.navigate(CommunityRoutes.CREATE_LISTING) }
        )
    }
    
    composable(
        route = CommunityRoutes.MARKETPLACE_DETAILS,
        arguments = listOf(navArgument("id") { type = NavType.StringType })
    ) {
        MarketplaceDetailScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable(CommunityRoutes.CREATE_LISTING) {
        CreateListingScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // --- Campus Discussions ---
    composable(CommunityRoutes.DISCUSSIONS) {
        DiscussionsListScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToDetails = { id -> navController.navigate("discussion_details/$id") },
            onNavigateToCreate = { navController.navigate(CommunityRoutes.CREATE_DISCUSSION) }
        )
    }
    
    composable(
        route = CommunityRoutes.DISCUSSION_DETAILS,
        arguments = listOf(
            navArgument("id") { type = NavType.StringType },
            navArgument("highlightedCommentId") { 
                type = NavType.StringType 
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val highlightedCommentId = backStackEntry.arguments?.getString("highlightedCommentId")
        DiscussionDetailScreen(
            onNavigateBack = { navController.popBackStack() },
            highlightedCommentId = highlightedCommentId
        )
    }
    
    composable(CommunityRoutes.CREATE_DISCUSSION) {
        CreateDiscussionScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // --- People Directory ---
    composable(CommunityRoutes.PEOPLE_DIRECTORY) {
        PeopleDirectoryScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToProfile = { uid -> navController.navigate("people_profile/$uid") }
        )
    }
    
    composable(
        route = CommunityRoutes.PEOPLE_PROFILE,
        arguments = listOf(navArgument("uid") { type = NavType.StringType })
    ) {
        PeopleProfileScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // --- General community utilities ---
    composable(CommunityRoutes.COMMUNITY_SEARCH) {
        CommunitySearchScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToDiscussion = { id -> navController.navigate("discussion_details/$id") },
            onNavigateToLostFound = { id -> navController.navigate("lost_found/$id") },
            onNavigateToTeam = { id -> navController.navigate("team_details/$id") },
            onNavigateToMarketplace = { id -> navController.navigate("marketplace/$id") },
            onNavigateToUser = { uid -> navController.navigate("people_profile/$uid") }
        )
    }
    
    composable(CommunityRoutes.COMMUNITY_NOTIFICATIONS) {
        NotificationsScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToTarget = { targetId, targetType ->
                when (targetType) {
                    "DISCUSSION" -> navController.navigate("discussion_details/$targetId")
                    "LOST_FOUND" -> navController.navigate("lost_found/$targetId")
                    "TEAM" -> navController.navigate("team_details/$targetId")
                    "MARKETPLACE" -> navController.navigate("marketplace/$targetId")
                }
            }
        )
    }

    composable(CommunityRoutes.MODERATION_PANEL) {
        com.example.nexora.features.community.presentation.moderation.ModerationPanelScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToDiscussion = { discussionId, highlightedCommentId ->
                val baseRoute = "discussion_details/$discussionId"
                if (highlightedCommentId != null) {
                    navController.navigate("$baseRoute?highlightedCommentId=$highlightedCommentId")
                } else {
                    navController.navigate(baseRoute)
                }
            }
        )
    }
}
