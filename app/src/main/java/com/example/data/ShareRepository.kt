package com.example.model

class ShareRepository {
    fun getInitialFiles(): List<ShareItem> {
        return listOf(
            ShareItem("1", "WhatsApp_v2.24.apk", "48.2 MB", FileCategory.APP, "Today"),
            ShareItem("2", "Instagram_Pro.apk", "62.5 MB", FileCategory.APP, "Yesterday"),
            ShareItem("3", "Spotify_Music.apk", "35.1 MB", FileCategory.APP, "3 days ago"),
            ShareItem("4", "IMG_20261219_WA001.jpg", "4.2 MB", FileCategory.PHOTO, "10 min ago"),
            ShareItem("5", "Vacation_Sunset.png", "8.9 MB", FileCategory.PHOTO, "Today"),
            ShareItem("6", "Family_Gathering.jpg", "5.6 MB", FileCategory.PHOTO, "Yesterday"),
            ShareItem("7", "Dubai_Trip_4K.mp4", "340.0 MB", FileCategory.VIDEO, "2 days ago"),
            ShareItem("8", "Tutorial_Android.mp4", "180.5 MB", FileCategory.VIDEO, "3 days ago"),
            ShareItem("9", "Relaxing_LoFi_Beats.mp3", "9.4 MB", FileCategory.MUSIC, "Today"),
            ShareItem("10", "Acoustic_Guitar_Live.mp3", "12.1 MB", FileCategory.MUSIC, "Yesterday"),
            ShareItem("11", "Project_Proposal.pdf", "2.3 MB", FileCategory.FILE, "Today"),
            ShareItem("12", "Financial_Report_Q4.xlsx", "1.5 MB", FileCategory.FILE, "4 days ago")
        )
    }

    fun getInitialHistory(): List<TransferRecord> {
        // Fresh install should have empty history
        return emptyList()
    }
}
