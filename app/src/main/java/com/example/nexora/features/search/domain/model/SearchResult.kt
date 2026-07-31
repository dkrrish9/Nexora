package com.example.nexora.features.search.domain.model

sealed interface SearchResult {
    val id: String
    val title: String
    val subtitle: String
    val category: SearchCategory
    val matchScore: Int
    val navigationRoute: String

    data class SubjectResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String,
        val credits: Int
    ) : SearchResult {
        override val category = SearchCategory.ACADEMICS
    }

    data class AssignmentResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String,
        val dueDate: Long
    ) : SearchResult {
        override val category = SearchCategory.ACADEMICS
    }

    data class ResourceResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String,
        val fileType: String
    ) : SearchResult {
        override val category = SearchCategory.RESOURCES
    }

    data class EventResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String,
        val date: String
    ) : SearchResult {
        override val category = SearchCategory.EVENTS
    }

    data class ClubResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String
    ) : SearchResult {
        override val category = SearchCategory.CLUBS
    }

    data class CommunityResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String,
        val authorName: String
    ) : SearchResult {
        override val category = SearchCategory.COMMUNITY
    }

    data class MessMenuResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String,
        val mealType: String
    ) : SearchResult {
        override val category = SearchCategory.MESS
    }

    data class AnnouncementResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String,
        val timestamp: Long
    ) : SearchResult {
        override val category = SearchCategory.ANNOUNCEMENTS
    }

    data class ModuleResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String
    ) : SearchResult {
        override val category = SearchCategory.MODULES
    }

    data class LostFoundResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String
    ) : SearchResult {
        override val category = SearchCategory.COMMUNITY
    }

    data class MarketplaceResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String
    ) : SearchResult {
        override val category = SearchCategory.COMMUNITY
    }

    data class TeamResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String
    ) : SearchResult {
        override val category = SearchCategory.COMMUNITY
    }

    data class PeopleResult(
        override val id: String,
        override val title: String,
        override val subtitle: String,
        override val matchScore: Int,
        override val navigationRoute: String
    ) : SearchResult {
        override val category = SearchCategory.COMMUNITY
    }
}
