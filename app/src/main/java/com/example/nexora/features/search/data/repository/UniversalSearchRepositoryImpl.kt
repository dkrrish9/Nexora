package com.example.nexora.features.search.data.repository

import com.example.nexora.data.repository.UserRepository
import com.example.nexora.features.academics.domain.repository.AcademicsRepository
import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import com.example.nexora.features.community.domain.repository.CommunityRepository
import com.example.nexora.features.dashboard.domain.repository.DashboardRepository
import com.example.nexora.features.events.domain.repository.EventsRepository
import com.example.nexora.features.mess.domain.repository.MessRepository
import com.example.nexora.features.resources.domain.model.ResourceFilter
import com.example.nexora.features.resources.domain.model.ResourceSortOrder
import com.example.nexora.features.resources.domain.repository.ResourceRepository
import com.example.nexora.features.search.data.local.SearchHistoryDao
import com.example.nexora.features.search.data.local.SearchHistoryEntity
import com.example.nexora.features.search.domain.model.SearchCategory
import com.example.nexora.features.search.domain.model.SearchHistory
import com.example.nexora.features.search.domain.model.SearchResult
import com.example.nexora.features.search.domain.repository.UniversalSearchRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UniversalSearchRepositoryImpl @Inject constructor(
    private val searchHistoryDao: SearchHistoryDao,
    private val academicsRepository: AcademicsRepository,
    private val resourceRepository: ResourceRepository,
    private val eventsRepository: EventsRepository,
    private val clubsRepository: ClubsRepository,
    private val communityRepository: CommunityRepository,
    private val messRepository: MessRepository,
    private val dashboardRepository: DashboardRepository,
    private val userRepository: UserRepository,
    private val firebaseAuth: FirebaseAuth
) : UniversalSearchRepository {

    private val scope = CoroutineScope(Dispatchers.IO)
    private val indexedModules = mutableSetOf<SearchCategory>()

    // Cache user branch and semester to avoid repeatedly fetching it
    private var cachedBranch: String = ""
    private var cachedSemester: Int = 1
    
    // We maintain a single flow of ALL local results that automatically updates
    // when any underlying Room database table changes.
    private val allResultsFlow: Flow<List<SearchResult>> = flow {
        // Fetch user context first
        val uid = firebaseAuth.currentUser?.uid
        if (uid != null) {
            val user = userRepository.getUser(uid)
            if (user != null) {
                cachedBranch = user.branch
                cachedSemester = user.semester
            }
        }
        
        // Setup combinations of flows
        val academicsFlow = combine(
            academicsRepository.observeSubjects(cachedBranch, cachedSemester),
            academicsRepository.observeAssignments(cachedBranch, cachedSemester, false)
        ) { subjects, assignments ->
            val subjectResults = subjects.map {
                SearchResult.SubjectResult(
                    id = it.id,
                    title = it.subjectName,
                    subtitle = "Faculty: ${it.facultyName}",
                    matchScore = 0,
                    navigationRoute = "subjects",
                    credits = it.credits
                )
            }
            val assignmentResults = assignments.map {
                SearchResult.AssignmentResult(
                    id = it.id,
                    title = it.title,
                    subtitle = it.subjectName,
                    matchScore = 0,
                    navigationRoute = "assignments",
                    dueDate = it.dueDate
                )
            }
            subjectResults + assignmentResults
        }

        val resourcesFlow = resourceRepository.observeResources(ResourceFilter(), ResourceSortOrder.NEWEST_FIRST).map { resources ->
            resources.map {
                SearchResult.ResourceResult(
                    id = it.resourceId,
                    title = it.title,
                    subtitle = it.subject,
                    matchScore = 0,
                    navigationRoute = "resources_details/${it.resourceId}",
                    fileType = it.resourceType.name
                )
            }
        }

        val eventsFlow = eventsRepository.observeEvents().map { events ->
            events.map {
                SearchResult.EventResult(
                    id = it.eventId,
                    title = it.title,
                    subtitle = it.organizer,
                    matchScore = 0,
                    navigationRoute = "events_details/${it.eventId}",
                    date = it.date
                )
            }
        }

        val clubsFlow = clubsRepository.observeOrganizations().map { clubs ->
            clubs.map {
                SearchResult.ClubResult(
                    id = it.organizationId,
                    title = it.name,
                    subtitle = it.category.name,
                    matchScore = 0,
                    navigationRoute = "organization_detail/${it.organizationId}"
                )
            }
        }

        val communityFlow = communityRepository.getDiscussions().map { discussions ->
            discussions.map {
                val sub = if (it.content.length > 50) it.content.substring(0, 50) + "..." else it.content
                SearchResult.CommunityResult(
                    id = it.id,
                    title = it.title,
                    subtitle = sub,
                    matchScore = 0,
                    navigationRoute = "discussion_details/${it.id}",
                    authorName = it.authorName
                )
            }
        }

        val messFlow = messRepository.observeAnnouncements().map { announcements ->
            announcements.map {
                val sub = if (it.description.length > 50) it.description.substring(0, 50) + "..." else it.description
                SearchResult.MessMenuResult(
                    id = it.announcementId,
                    title = it.title,
                    subtitle = sub,
                    matchScore = 0,
                    navigationRoute = "mess_dashboard",
                    mealType = "Announcement"
                )
            }
        }

        // Combine all flows into a master list
        val masterFlow = combine(
            listOf(academicsFlow, resourcesFlow, eventsFlow, clubsFlow, communityFlow, messFlow)
        ) { flowArray ->
            flowArray.flatMap { it }
        }

        emitAll(masterFlow)
    }

    override fun search(query: String, category: SearchCategory?): Flow<List<SearchResult>> {
        val safeQuery = query.trim().lowercase()
        triggerBackgroundIndexingIfMissing()

        return allResultsFlow.map { allResults ->
            if (safeQuery.isEmpty()) return@map emptyList()

            allResults
                .filter { result ->
                    (category == null || category == SearchCategory.ALL || result.category == category) &&
                    (result.title.lowercase().contains(safeQuery) || result.subtitle.lowercase().contains(safeQuery))
                }
                .map { result ->
                    // Assign a rough match score based on exact matches
                    val titleMatch = result.title.lowercase().contains(safeQuery)
                    val exactMatch = result.title.lowercase() == safeQuery
                    val score = when {
                        exactMatch -> 100
                        titleMatch -> 50
                        else -> 10
                    }
                    
                    // Since data classes are immutable and matchScore is a val inside the sealed interface,
                    // we create a copy with the updated score.
                    when (result) {
                        is SearchResult.SubjectResult -> result.copy(matchScore = score)
                        is SearchResult.AssignmentResult -> result.copy(matchScore = score)
                        is SearchResult.ResourceResult -> result.copy(matchScore = score)
                        is SearchResult.EventResult -> result.copy(matchScore = score)
                        is SearchResult.ClubResult -> result.copy(matchScore = score)
                        is SearchResult.CommunityResult -> result.copy(matchScore = score)
                        is SearchResult.MessMenuResult -> result.copy(matchScore = score)
                        is SearchResult.AnnouncementResult -> result.copy(matchScore = score)
                    }
                }
                .sortedByDescending { it.matchScore } // Sort by match score
        }.flowOn(Dispatchers.Default)
    }

    private fun triggerBackgroundIndexingIfMissing() {
        scope.launch {
            if (!indexedModules.contains(SearchCategory.CLUBS)) {
                clubsRepository.syncOrganizations()
                indexedModules.add(SearchCategory.CLUBS)
            }
            if (!indexedModules.contains(SearchCategory.RESOURCES)) {
                // Not all repositories have explicit sync functions.
                // For ones that don't, collecting the observe flow once ensures
                // their internal init blocks or snapshot listeners fetch the data.
                resourceRepository.observeResources(ResourceFilter(), ResourceSortOrder.NEWEST_FIRST).firstOrNull()
                indexedModules.add(SearchCategory.RESOURCES)
            }
            if (!indexedModules.contains(SearchCategory.EVENTS)) {
                eventsRepository.observeEvents().firstOrNull()
                indexedModules.add(SearchCategory.EVENTS)
            }
            if (!indexedModules.contains(SearchCategory.COMMUNITY)) {
                communityRepository.getDiscussions().firstOrNull()
                indexedModules.add(SearchCategory.COMMUNITY)
            }
            if (!indexedModules.contains(SearchCategory.MESS)) {
                messRepository.observeAnnouncements().firstOrNull()
                indexedModules.add(SearchCategory.MESS)
            }
        }
    }

    override fun observeRecentSearches(): Flow<List<SearchHistory>> {
        return searchHistoryDao.observeRecentSearches().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        searchHistoryDao.insertSearch(SearchHistoryEntity(trimmed, System.currentTimeMillis()))
    }

    override suspend fun clearRecentSearches() {
        searchHistoryDao.clearAll()
    }

    override suspend fun deleteRecentSearch(query: String) {
        searchHistoryDao.deleteSearch(query)
    }
}
