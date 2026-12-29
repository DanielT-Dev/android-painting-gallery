package com.example.android1.model

data class Painting(
    val id: Long? = null,
    val title: String = "",
    val artist: String = "",
    val year: Int? = null,
    val estimatedValue: Double? = null,
    val masterpiece: Boolean? = null,
    val creationDate: String? = null,
    val conditionGrade: String? = null
)
