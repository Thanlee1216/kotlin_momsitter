package com.taehan.momsitter.users.application.dto.response

class ChildResult {
    data class CreateChild(
        val success: Boolean,
        val message: String,
        val childId: Long?
    )

    data class UpdateChild(
        val success: Boolean,
        val message: String
    )
    
    data class GetChildren(
        val success: Boolean,
        val children: List<ChildInfo>
    )
    
    data class GetChild(
        val success: Boolean,
        val child: ChildInfo?
    )
    
    data class ChildInfo(
        val childId: Long,
        val childName: String,
        val childBirthDate: String,
        val childGender: String,
        val specialNotes: String?
    )
}