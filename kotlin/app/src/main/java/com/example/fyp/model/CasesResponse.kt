package com.example.fyp.model

data class CasesResponse(
    val success: Boolean,
    val from_date: String,
    val to_date: String,
    val students: List<CaseStudent>,
    val total_students: Int
)

data class CaseStudent(
    val regno: String,
    val name: String,
    val case_count: Int
)
