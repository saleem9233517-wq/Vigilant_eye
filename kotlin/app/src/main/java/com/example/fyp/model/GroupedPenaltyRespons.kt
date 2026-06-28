package com.example.fyp.model

data class GroupedPenaltyResponse(
    val pending: List<PenaltyModel>,
    val resolved: List<PenaltyModel>
)