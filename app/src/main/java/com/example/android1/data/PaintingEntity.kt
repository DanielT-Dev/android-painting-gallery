
package com.example.android1.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "paintings")
data class PaintingEntity(
    @PrimaryKey
    val id: Long,

    val title: String,
    val artist: String,
    val year: Int?,
    val estimatedValue: Double?,
    val masterpiece: Boolean?,
    val creationDate: String?,
    val conditionGrade: String?
)
