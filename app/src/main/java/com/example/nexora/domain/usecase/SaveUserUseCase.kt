package com.example.nexora.domain.usecase

import com.example.nexora.data.model.User
import com.example.nexora.data.repository.UserRepository
import javax.inject.Inject

import com.example.nexora.features.clubs.domain.repository.ClubsRepository
import com.example.nexora.features.clubs.domain.model.OrgMember
import com.example.nexora.features.clubs.domain.model.OrgRole
import com.example.nexora.features.clubs.domain.model.MemberStatus

class SaveUserUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val clubsRepository: ClubsRepository
) {
    suspend operator fun invoke(user: User): Result<Unit> {
        return try {
            userRepository.saveUser(user)
            
            // Institute-wide rule: 1st Year Students automatically become Axios Volunteers
            if (user.year == "1") {
                val axiosVolunteer = OrgMember(
                    memberId = "${user.uid}_axios_volunteer",
                    userId = user.uid,
                    organizationId = "axios",
                    childOrganizationId = null,
                    role = OrgRole.VOLUNTEER,
                    status = MemberStatus.ACTIVE,
                    joinedAt = System.currentTimeMillis(),
                    approvedBy = "SYSTEM",
                    approvedAt = System.currentTimeMillis()
                )
                clubsRepository.assignRole(axiosVolunteer)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
