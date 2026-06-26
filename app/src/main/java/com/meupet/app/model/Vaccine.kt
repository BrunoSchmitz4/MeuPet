package com.meupet.app.model
data class Vaccine(
    val id: String = "",
    val petId: String = "",
    val name: String = "",
    val type: String = "",
    val appliedDate: Long = 0L,
    val nextDoseDate: Long = 0L
)
