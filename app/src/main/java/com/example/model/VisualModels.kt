package com.example.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visual_descriptions")
data class VisualDescriptionEntity(
    @PrimaryKey val id: String, // e.g. "VT-5060", "VP-0676"
    val number: String = "",
    val medium: String = "", // رسم بياني زمني, صورة مجهرية, خريطة مفاهيم
    val tool: String = "", // رسم تخطيطي, 3D Render, رسم طبي
    val descArabic: String = "",
    val promptEnglish: String = "",
    val sourceFile: String = "",
    val componentType: String = "نظري", // "نظري", "عملي", "مرئي", "أسئلة"
    val status: String = "pending", // "pending", "generated"
    val unitNumber: Int = 1,
    val localImageUri: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
