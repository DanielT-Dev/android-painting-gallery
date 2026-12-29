
package com.example.android1.data

import com.example.android1.model.Painting

fun Painting.toEntity(): PaintingEntity {
    return PaintingEntity(
        id = requireNotNull(id) { "Painting ID cannot be null" },
        title = title,
        artist = artist,
        year = year,
        estimatedValue = estimatedValue,
        masterpiece = masterpiece,
        creationDate = creationDate,
        conditionGrade = conditionGrade
    )
}

fun PaintingEntity.toPainting(): Painting {
    return Painting(
        id = id,
        title = title,
        artist = artist,
        year = year,
        estimatedValue = estimatedValue,
        masterpiece = masterpiece,
        creationDate = creationDate,
        conditionGrade = conditionGrade
    )
}
