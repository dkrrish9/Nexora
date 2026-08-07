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
    
    private val peopleStateFlow = MutableStateFlow<List<SearchResult.PeopleResult>>(emptyList())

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
                    date = it.startDate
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

        val lostFoundFlow = communityRepository.getLostFoundItems().map { items ->
            items.map {
                val sub = if (it.description.length > 50) it.description.substring(0, 50) + "..." else it.description
                SearchResult.LostFoundResult(
                    id = it.id,
                    title = it.title,
                    subtitle = sub,
                    matchScore = 0,
                    navigationRoute = "lost_found/${it.id}"
                )
            }
        }

        val marketplaceFlow = communityRepository.getMarketplaceListings().map { items ->
            items.map {
                val sub = if (it.description.length > 50) it.description.substring(0, 50) + "..." else it.description
                SearchResult.MarketplaceResult(
                    id = it.id,
                    title = it.title,
                    subtitle = sub,
                    matchScore = 0,
                    navigationRoute = "marketplace/${it.id}"
                )
            }
        }

        val teamsFlow = communityRepository.getTeams().map { teams ->
            teams.map {
                val sub = if (it.description.length > 50) it.description.substring(0, 50) + "..." else it.description
                SearchResult.TeamResult(
                    id = it.id,
                    title = it.projectName,
                    subtitle = sub,
                    matchScore = 0,
                    navigationRoute = "team_details/${it.id}"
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

        val messMenuFlow = messRepository.observeWeeklyMenu().map { meals ->
            meals.map {
                val type = it.type.displayName ?: it.type.name.lowercase().replaceFirstChar { c -> c.uppercase() }
                val day = it.day.name.lowercase().replaceFirstChar { c -> c.uppercase() }
                SearchResult.MessMenuResult(
                    id = it.mealId,
                    title = "$type - $day",
                    subtitle = it.foodItems.joinToString(", "),
                    matchScore = 0,
                    navigationRoute = "mess_dashboard",
                    mealType = type
                )
            }
        }

        val moduleShortcutsFlow = flowOf(
            listOf(
                SearchResult.ModuleResult("mod1", "Mess Dashboard", "Breakfast, Lunch, Dinner Menu, Timings", 0, "mess_dashboard"),
                SearchResult.ModuleResult("mod2", "Lost & Found", "Find lost items or report found items", 0, "lost_found"),
                SearchResult.ModuleResult("mod3", "Marketplace", "Buy and sell items on campus", 0, "marketplace"),
                SearchResult.ModuleResult("mod4", "Team Finder", "Find a team or recruit members", 0, "team_finder"),
                SearchResult.ModuleResult("mod5", "Campus Discussions", "Join the conversation", 0, "discussions"),
                SearchResult.ModuleResult("mod6", "Clubs & Organizations", "Explore campus organizations", 0, "clubs_list"),
                SearchResult.ModuleResult("mod7", "Events", "Upcoming campus events", 0, "events_home"),
                SearchResult.ModuleResult("mod8", "Academics", "View your academic details", 0, "timetable"),
                SearchResult.ModuleResult("mod9", "Timetable", "View your daily classes", 0, "timetable"),
                SearchResult.ModuleResult("mod10", "Attendance", "Track and mark your attendance", 0, "attendance"),
                SearchResult.ModuleResult("mod11", "Assignments", "View your pending assignments", 0, "assignments"),
                SearchResult.ModuleResult("mod12", "Subjects", "View your enrolled subjects", 0, "subjects"),
                SearchResult.ModuleResult("mod13", "CGPA Calculator", "Calculate your grades", 0, "cgpa"),
                SearchResult.ModuleResult("mod14", "Exam Schedule", "View your upcoming exams", 0, "exams"),
                SearchResult.ModuleResult("mod15", "Resources", "Study materials and past papers", 0, "resources_downloads"),
                SearchResult.ModuleResult("mod16", "Notifications", "Your recent alerts", 0, "notifications"),
                SearchResult.ModuleResult("mod17", "Profile Settings", "Manage your account", 0, "profile"),
                SearchResult.ModuleResult("mod18", "People Directory", "Find students and faculty", 0, "people_directory")
            )
        )

        // Combine all flows into a master list
        val masterFlow = combine(
            listOf(
                academicsFlow, resourcesFlow, eventsFlow, clubsFlow, 
                communityFlow, lostFoundFlow, marketplaceFlow, teamsFlow, 
                messFlow, messMenuFlow, moduleShortcutsFlow, peopleStateFlow
            )
        ) { flowArray ->
            flowArray.flatMap { it }
        }

        emitAll(masterFlow)
    }

    override fun search(query: String, category: SearchCategory?): Flow<List<SearchResult>> {
        val safeQuery = query.trim().lowercase()
        val queryWords = safeQuery.split("\\s+".toRegex()).filter { it.isNotBlank() }
        
        triggerBackgroundIndexingIfMissing()

        return allResultsFlow.map { allResults ->
            if (safeQuery.isEmpty()) return@map emptyList()

            allResults
                .filter { result ->
                    val categoryMatch = category == null || category == SearchCategory.ALL || result.category == category
                    val textMatch = queryWords.all { word -> 
                        result.title.lowercase().contains(word) || result.subtitle.lowercase().contains(word)
                    }
                    categoryMatch && textMatch
                }
                .map { result ->
                    val titleLower = result.title.lowercase()
                    val subtitleLower = result.subtitle.lowercase()
                    
                    var score = 0
                    if (titleLower == safeQuery) score += 100
                    else if (titleLower.contains(safeQuery)) score += 50
                    else if (queryWords.any { titleLower.contains(it) }) score += 20
                    
                    if (subtitleLower.contains(safeQuery)) score += 30
                    else if (queryWords.any { subtitleLower.contains(it) }) score += 10
                    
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
                        is SearchResult.ModuleResult -> result.copy(matchScore = score)
                        is SearchResult.LostFoundResult -> result.copy(matchScore = score)
                        is SearchResult.MarketplaceResult -> result.copy(matchScore = score)
                        is SearchResult.TeamResult -> result.copy(matchScore = score)
                        is SearchResult.PeopleResult -> result.copy(matchScore = score)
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
                try {
                    val people = communityRepository.getPeople().map { user ->
                        SearchResult.PeopleResult(
                            id = user.uid,
                            title = user.name,
                            subtitle = "Student • ${user.branch} • Sem ${user.semester}",
                            matchScore = 0,
                            navigationRoute = "people_profile/${user.uid}"
                        )
                    }
                    peopleStateFlow.value = people
                } catch (e: Exception) { }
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
