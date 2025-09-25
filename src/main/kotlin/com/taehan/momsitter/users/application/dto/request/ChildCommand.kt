package com.taehan.momsitter.users.application.dto.request

class ChildCommand {
    data class CreateChild(
        val userId: Long,
        val childName: String,
        val childBirthDate: String,
        val childGender: String,
        val specialNotes: String?
    )

    data class UpdateChild(
        val userId: Long,
        val childId: Long,
        val childName: String?,
        val childBirthDate: String?,
        val childGender: String?,
        val specialNotes: String?
    )
}