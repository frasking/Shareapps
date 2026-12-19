package com.example.model

enum class TransferType {
    SENT, RECEIVED
}

enum class TransferStatus {
    COMPLETED, TRANSFERRING, FAILED
}

data class TransferRecord(
    val id: String,
    val fileName: String,
    val fileSize: String,
    val type: TransferType,
    val peerName: String,
    val speed: String,
    val timestamp: String,
    val status: TransferStatus
)
