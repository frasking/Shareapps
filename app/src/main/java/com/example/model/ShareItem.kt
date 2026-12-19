package com.example.model

enum class FileCategory {
    APP, PHOTO, VIDEO, MUSIC, FILE
}

data class ShareItem(
    val id: String,
    val name: String,
    val size: String,
    val category: FileCategory,
    val date: String,
    val isSelected: Boolean = false,
    val thumbnailRes: String = ""
)
