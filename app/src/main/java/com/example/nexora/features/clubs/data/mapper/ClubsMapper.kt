package com.example.nexora.features.clubs.data.mapper

import com.example.nexora.features.clubs.data.local.entities.*
import com.example.nexora.features.clubs.data.remote.dto.*
import com.example.nexora.features.clubs.domain.model.*
import org.json.JSONObject

fun Map<String, String>.toJsonString(): String {
    val jsonObject = JSONObject()
    this.forEach { (key, value) -> jsonObject.put(key, value) }
    return jsonObject.toString()
}

fun String.toMap(): Map<String, String> {
    if (this.isBlank()) return emptyMap()
    val map = mutableMapOf<String, String>()
    try {
        val jsonObject = JSONObject(this)
        jsonObject.keys().forEach { key ->
            map[key] = jsonObject.getString(key)
        }
    } catch (e: Exception) {
        // Handle gracefully
    }
    return map
}

fun ClubDto.toEntity(): ClubEntity {
    return ClubEntity(
        id = id,
        name = name,
        category = category,
        parentOrganization = parentOrganization,
        description = description,
        vision = vision,
        mission = mission,
        bannerUrl = bannerUrl,
        logoUrl = logoUrl,
        facultyCoordinatorName = facultyCoordinatorName,
        facultyCoordinatorEmail = facultyCoordinatorEmail,
        contactEmail = contactEmail,
        socialLinks = socialLinks.toJsonString(),
        recruitmentStatus = try { RecruitmentStatus.valueOf(recruitmentStatus) } catch (e: Exception) { RecruitmentStatus.CLOSED },
        membersCount = membersCount
    )
}

fun ClubEntity.toDomain(): Club {
    return Club(
        id = id,
        name = name,
        category = category,
        parentOrganization = parentOrganization,
        description = description,
        vision = vision,
        mission = mission,
        bannerUrl = bannerUrl,
        logoUrl = logoUrl,
        facultyCoordinatorName = facultyCoordinatorName,
        facultyCoordinatorEmail = facultyCoordinatorEmail,
        contactEmail = contactEmail,
        socialLinks = socialLinks.toMap(),
        recruitmentStatus = recruitmentStatus,
        membersCount = membersCount
    )
}

fun ClubAnnouncementDto.toEntity(): ClubAnnouncementEntity {
    return ClubAnnouncementEntity(
        id = id,
        clubId = clubId,
        title = title,
        content = content,
        timestamp = timestamp,
        authorId = authorId,
        authorName = authorName
    )
}

fun ClubAnnouncementEntity.toDomain(): ClubAnnouncement {
    return ClubAnnouncement(
        id = id,
        clubId = clubId,
        title = title,
        content = content,
        timestamp = timestamp,
        authorId = authorId,
        authorName = authorName
    )
}

fun ClubGalleryMediaDto.toEntity(): ClubGalleryEntity {
    return ClubGalleryEntity(
        id = id,
        clubId = clubId,
        url = url,
        publicId = publicId,
        isVideo = isVideo,
        timestamp = timestamp
    )
}

fun ClubGalleryEntity.toDomain(): ClubGalleryMedia {
    return ClubGalleryMedia(
        id = id,
        clubId = clubId,
        url = url,
        publicId = publicId,
        isVideo = isVideo,
        timestamp = timestamp
    )
}

fun ClubApplicationDto.toDomain(): ClubApplication {
    return ClubApplication(
        id = id,
        clubId = clubId,
        applicantId = applicantId,
        applicantName = applicantName,
        rollNumber = rollNumber,
        branch = branch,
        year = year,
        phone = phone,
        whyJoin = whyJoin,
        previousExperience = previousExperience,
        status = try { ApplicationStatus.valueOf(status) } catch (e: Exception) { ApplicationStatus.PENDING },
        timestamp = timestamp
    )
}

fun ClubMemberDto.toDomain(): ClubMember {
    return ClubMember(
        id = id,
        clubId = clubId,
        userId = userId,
        name = name,
        profilePictureUrl = profilePictureUrl,
        role = try { ClubRole.valueOf(role) } catch (e: Exception) { ClubRole.MEMBER },
        timestamp = timestamp
    )
}
