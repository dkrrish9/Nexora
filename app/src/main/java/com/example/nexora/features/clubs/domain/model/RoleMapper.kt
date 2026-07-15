package com.example.nexora.features.clubs.domain.model

object RoleMapper {

    fun resolveRole(orgId: String, childOrgId: String?, globalRoles: List<String>): OrgRole? {
        // Super admin or Developer gets OVERALL_COORDINATOR for any org
        if (globalRoles.any { it.equals("super_admin", ignoreCase = true) || it.equals("Developer", ignoreCase = true) }) {
            return OrgRole.OVERALL_COORDINATOR
        }

        when (orgId) {
            "axios" -> {
                if (globalRoles.any { it.equals("axios_overall_coordinator", ignoreCase = true) }) return OrgRole.OVERALL_COORDINATOR
                
                // If checking for a specific wing
                if (childOrgId != null && childOrgId != "none") {
                    if (globalRoles.any { it.equals("coordinator_axios_$childOrgId", ignoreCase = true) }) return OrgRole.WING_COORDINATOR
                    if (globalRoles.any { it.equals("senior_member_axios_$childOrgId", ignoreCase = true) }) return OrgRole.SENIOR_MEMBER
                    if (globalRoles.any { it.equals("member_axios_$childOrgId", ignoreCase = true) }) return OrgRole.MEMBER
                    if (globalRoles.any { it.equals("volunteer_axios_$childOrgId", ignoreCase = true) }) return OrgRole.VOLUNTEER
                    if (globalRoles.any { it.equals("applicant_axios_$childOrgId", ignoreCase = true) }) return OrgRole.APPLICANT
                }
            }
            "cultural" -> {
                if (globalRoles.any { it.equals("cultural_overall_coordinator", ignoreCase = true) }) return OrgRole.OVERALL_COORDINATOR
                
                // If checking for a specific club
                if (childOrgId != null && childOrgId != "none") {
                    if (globalRoles.any { it.equals("coordinator_$childOrgId", ignoreCase = true) }) return OrgRole.WING_COORDINATOR
                    if (globalRoles.any { it.equals("senior_member_$childOrgId", ignoreCase = true) }) return OrgRole.SENIOR_MEMBER
                    if (globalRoles.any { it.equals("member_$childOrgId", ignoreCase = true) }) return OrgRole.MEMBER
                    if (globalRoles.any { it.equals("volunteer_$childOrgId", ignoreCase = true) }) return OrgRole.VOLUNTEER
                    if (globalRoles.any { it.equals("applicant_$childOrgId", ignoreCase = true) }) return OrgRole.APPLICANT
                }
            }
            "placement" -> {
                if (globalRoles.any { it.equals("placement_coordinator", ignoreCase = true) }) return OrgRole.OVERALL_COORDINATOR
                if (globalRoles.any { it.equals("placement_incharge", ignoreCase = true) }) return OrgRole.WING_COORDINATOR
            }
            "ecell" -> {
                // Not requested to change for now, maintaining basic fallback
                if (globalRoles.any { it.equals("ecell_coordinator", ignoreCase = true) }) return OrgRole.OVERALL_COORDINATOR
                if (globalRoles.any { it.equals("ecell_core_member", ignoreCase = true) }) return OrgRole.WING_COORDINATOR
                if (globalRoles.any { it.equals("ecell_member", ignoreCase = true) }) return OrgRole.MEMBER
            }
        }

        return null
    }
}
