package com.example.nexora.features.clubs.data.mapper

import com.example.nexora.features.clubs.data.local.entities.*
import com.example.nexora.features.clubs.data.remote.dto.*
import com.example.nexora.features.clubs.domain.model.*

fun OrganizationDto.toEntity(): OrganizationEntity = OrganizationEntity(
    organizationId = organizationId,
    name = name,
    description = description,
    bannerUrl = bannerUrl,
    logoUrl = logoUrl,
    category = OrganizationCategory.valueOf(category),
    hasChildren = hasChildren,
    childrenIds = childrenIds.joinToString(","),
    recruitmentOpen = recruitmentOpen,
    recruitmentStatus = if (recruitmentStatus.isNotBlank()) recruitmentStatus
        else if (recruitmentOpen) "OPEN" else "CLOSED",
    currentRecruitmentCycleId = currentRecruitmentCycleId,
    memberCount = memberCount,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun OrganizationEntity.toDomain(): Organization = Organization(
    organizationId = organizationId,
    name = name,
    description = description,
    bannerUrl = bannerUrl,
    logoUrl = logoUrl,
    category = category,
    hasChildren = hasChildren,
    childrenIds = if (childrenIds.isEmpty()) emptyList() else childrenIds.split(","),
    recruitmentOpen = recruitmentOpen,
    recruitmentStatus = runCatching { RecruitmentStatus.valueOf(recruitmentStatus) }
        .getOrDefault(if (recruitmentOpen) RecruitmentStatus.OPEN else RecruitmentStatus.CLOSED),
    currentRecruitmentCycleId = currentRecruitmentCycleId,
    memberCount = memberCount,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ChildOrganizationDto.toEntity(): ChildOrganizationEntity = ChildOrganizationEntity(
    childId = childId,
    parentId = parentId,
    name = name,
    description = description,
    bannerUrl = bannerUrl,
    logoUrl = logoUrl,
    category = category,
    recruitmentOpen = recruitmentOpen,
    recruitmentStatus = if (recruitmentStatus.isNotBlank()) recruitmentStatus
        else if (recruitmentOpen) "OPEN" else "CLOSED",
    currentRecruitmentCycleId = currentRecruitmentCycleId
)

fun ChildOrganizationEntity.toDomain(): ChildOrganization = ChildOrganization(
    childId = childId,
    parentId = parentId,
    name = name,
    description = description,
    bannerUrl = bannerUrl,
    logoUrl = logoUrl,
    category = category,
    recruitmentOpen = recruitmentOpen,
    recruitmentStatus = runCatching { RecruitmentStatus.valueOf(recruitmentStatus) }
        .getOrDefault(if (recruitmentOpen) RecruitmentStatus.OPEN else RecruitmentStatus.CLOSED),
    currentRecruitmentCycleId = currentRecruitmentCycleId
)

fun OrgAnnouncementDto.toEntity(): OrgAnnouncementEntity = OrgAnnouncementEntity(
    id = id,
    orgId = orgId,
    title = title,
    content = content,
    authorName = authorName,
    timestamp = timestamp,
    isPinned = isPinned
)

fun OrgAnnouncementEntity.toDomain(): OrgAnnouncement = OrgAnnouncement(
    id = id,
    orgId = orgId,
    title = title,
    content = content,
    authorName = authorName,
    timestamp = timestamp,
    isPinned = isPinned
)

fun OrgDiscussionDto.toEntity(): OrgDiscussionEntity = OrgDiscussionEntity(
    id = id,
    orgId = orgId,
    authorId = authorId,
    authorName = authorName,
    title = title,
    content = content,
    timestamp = timestamp,
    upvotes = upvotes,
    isPinned = isPinned
)

fun OrgDiscussionEntity.toDomain(): OrgDiscussion = OrgDiscussion(
    id = id,
    orgId = orgId,
    authorId = authorId,
    authorName = authorName,
    title = title,
    content = content,
    timestamp = timestamp,
    upvotes = upvotes,
    isPinned = isPinned
)

fun OrgGalleryMediaDto.toEntity(): OrgGalleryMediaEntity = OrgGalleryMediaEntity(
    id = id,
    orgId = orgId,
    albumName = albumName,
    url = url,
    isVideo = isVideo,
    timestamp = timestamp
)

fun OrgGalleryMediaEntity.toDomain(): OrgGalleryMedia = OrgGalleryMedia(
    id = id,
    orgId = orgId,
    albumName = albumName,
    url = url,
    isVideo = isVideo,
    timestamp = timestamp
)

fun OrgResourceDto.toEntity(): OrgResourceEntity = OrgResourceEntity(
    id = id,
    orgId = orgId,
    title = title,
    description = description,
    subject = subject,
    type = type,
    url = url,
    addedBy = addedBy,
    timestamp = timestamp
)

fun OrgResourceEntity.toDomain(): OrgResource = OrgResource(
    id = id,
    orgId = orgId,
    title = title,
    description = description,
    subject = subject,
    type = type,
    url = url,
    addedBy = addedBy,
    timestamp = timestamp
)

fun OrgProjectDto.toEntity(): OrgProjectEntity = OrgProjectEntity(
    id = id,
    orgId = orgId,
    title = title,
    description = description,
    technologies = technologies.joinToString(","),
    githubUrl = githubUrl,
    demoUrl = demoUrl,
    teamMembers = teamMembers.joinToString(",")
)

fun OrgProjectEntity.toDomain(): OrgProject = OrgProject(
    id = id,
    orgId = orgId,
    title = title,
    description = description,
    technologies = if (technologies.isEmpty()) emptyList() else technologies.split(","),
    githubUrl = githubUrl,
    demoUrl = demoUrl,
    teamMembers = if (teamMembers.isEmpty()) emptyList() else teamMembers.split(",")
)

fun OrgWallOfFameDto.toEntity(): OrgWallOfFameEntity = OrgWallOfFameEntity(
    id = id,
    orgId = orgId,
    title = title,
    studentName = studentName,
    achievement = achievement,
    year = year,
    imageUrl = imageUrl
)

fun OrgWallOfFameEntity.toDomain(): OrgWallOfFame = OrgWallOfFame(
    id = id,
    orgId = orgId,
    title = title,
    studentName = studentName,
    achievement = achievement,
    year = year,
    imageUrl = imageUrl
)

fun OrgMemberDto.toEntity(): OrgMemberEntity = OrgMemberEntity(
    memberId = memberId,
    userId = userId,
    organizationId = organizationId,
    childOrganizationId = childOrganizationId,
    role = role,
    status = status,
    joinedAt = joinedAt,
    approvedBy = approvedBy,
    approvedAt = approvedAt,
    contributionScore = contributionScore,
    attendancePercentage = attendancePercentage,
    displayName = displayName,
    rollNumber = rollNumber,
    branch = branch,
    year = year
)

fun OrgMemberEntity.toDomain(): OrgMember = OrgMember(
    memberId = memberId,
    userId = userId,
    organizationId = organizationId,
    childOrganizationId = childOrganizationId,
    role = OrgRole.valueOf(role),
    status = MemberStatus.valueOf(status),
    joinedAt = joinedAt,
    approvedBy = approvedBy,
    approvedAt = approvedAt,
    contributionScore = contributionScore,
    attendancePercentage = attendancePercentage,
    displayName = displayName,
    rollNumber = rollNumber,
    branch = branch,
    year = year
)

fun OrgApplicationDto.toEntity(): OrgApplicationEntity {
    val json = org.json.JSONObject()
    answers.forEach { (k, v) -> json.put(k, v) }
    return OrgApplicationEntity(
        applicationId = applicationId,
        cycleId = cycleId,
        userId = userId,
        applicantName = applicantName,
        organizationId = organizationId,
        childOrganizationId = childOrganizationId,
        targetRole = targetRole,
        answersJson = json.toString(),
        status = status,
        appliedAt = appliedAt,
        reviewedBy = reviewedBy,
        reviewedAt = reviewedAt,
        rejectionReason = rejectionReason,
        resumeUrl = resumeUrl,
        githubUrl = githubUrl,
        portfolioUrl = portfolioUrl
    )
}

fun OrgApplicationEntity.toDomain(): OrgApplication {
    val map = mutableMapOf<String, String>()
    runCatching {
        val json = org.json.JSONObject(answersJson)
        json.keys().forEach { key ->
            map[key] = json.getString(key)
        }
    }
    return OrgApplication(
        applicationId = applicationId,
        cycleId = cycleId,
        userId = userId,
        applicantName = applicantName,
        organizationId = organizationId,
        childOrganizationId = childOrganizationId,
        targetRole = runCatching { OrgRole.valueOf(targetRole) }.getOrDefault(OrgRole.VOLUNTEER),
        answers = map,
        status = runCatching { ApplicationStatus.valueOf(status) }.getOrDefault(ApplicationStatus.PENDING),
        appliedAt = appliedAt,
        reviewedBy = reviewedBy,
        reviewedAt = reviewedAt,
        rejectionReason = rejectionReason,
        resumeUrl = resumeUrl,
        githubUrl = githubUrl,
        portfolioUrl = portfolioUrl
    )
}

fun RecruitmentCycleDto.toEntity(): RecruitmentCycleEntity {
    val json = org.json.JSONArray()
    customQuestions.forEach { json.put(it) }
    return RecruitmentCycleEntity(
        cycleId = cycleId,
        orgId = orgId,
        status = status,
        targetRole = targetRole,
        requiredCurrentRole = requiredCurrentRole,
        description = description,
        deadline = deadline,
        customQuestionsJson = json.toString(),
        updatedBy = updatedBy,
        updatedAt = updatedAt
    )
}

fun RecruitmentCycleEntity.toDomain(): RecruitmentCycle {
    val questions = mutableListOf<String>()
    runCatching {
        val json = org.json.JSONArray(customQuestionsJson)
        for (i in 0 until json.length()) {
            questions.add(json.getString(i))
        }
    }
    return RecruitmentCycle(
        cycleId = cycleId,
        orgId = orgId,
        status = runCatching { RecruitmentStatus.valueOf(status) }.getOrDefault(RecruitmentStatus.CLOSED),
        targetRole = runCatching { OrgRole.valueOf(targetRole) }.getOrDefault(OrgRole.VOLUNTEER),
        requiredCurrentRole = requiredCurrentRole?.let { runCatching { OrgRole.valueOf(it) }.getOrNull() },
        description = description,
        deadline = deadline,
        customQuestions = questions,
        updatedBy = updatedBy,
        updatedAt = updatedAt
    )
}



// Task Mappers
fun OrgTaskDto.toEntity(): OrgTaskEntity = OrgTaskEntity(
    id = id, orgId = orgId, title = title, description = description,
    assignedTo = assignedTo, assignedToName = assignedToName,
    assignedBy = assignedBy, deadline = deadline, status = status, createdAt = createdAt
)

fun OrgTaskEntity.toDomain(): OrgTask = OrgTask(
    id = id, orgId = orgId, title = title, description = description,
    assignedTo = assignedTo, assignedToName = assignedToName,
    assignedBy = assignedBy, deadline = deadline,
    status = TaskStatus.valueOf(status), createdAt = createdAt
)

// Attendance Session Mappers
fun OrgAttendanceSessionDto.toEntity(): OrgAttendanceSessionEntity = OrgAttendanceSessionEntity(
    id = id, orgId = orgId, title = title,
    sessionType = sessionType, date = date, createdBy = createdBy
)

fun OrgAttendanceSessionEntity.toDomain(): OrgAttendanceSession = OrgAttendanceSession(
    id = id, orgId = orgId, title = title,
    sessionType = AttendanceSessionType.valueOf(sessionType), date = date, createdBy = createdBy
)

// Attendance Record Mappers
fun OrgAttendanceRecordDto.toEntity(): OrgAttendanceRecordEntity = OrgAttendanceRecordEntity(
    id = id, sessionId = sessionId, orgId = orgId, memberId = memberId,
    memberName = memberName, status = status, markedAt = markedAt
)

fun OrgAttendanceRecordEntity.toDomain(): OrgAttendanceRecord = OrgAttendanceRecord(
    id = id, sessionId = sessionId, orgId = orgId, memberId = memberId,
    memberName = memberName, status = AttendanceStatus.valueOf(status), markedAt = markedAt
)

// Contribution Log Mappers
fun OrgContributionDto.toEntity(): OrgContributionEntity = OrgContributionEntity(
    id = id, orgId = orgId, memberId = memberId,
    action = action, points = points, description = description, timestamp = timestamp
)

fun OrgContributionEntity.toDomain(): OrgContributionLog = OrgContributionLog(
    id = id, orgId = orgId, memberId = memberId,
    action = ContributionAction.valueOf(action), points = points,
    description = description, timestamp = timestamp
)

