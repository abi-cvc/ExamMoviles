package com.exam.moviles.model

import kotlinx.serialization.Serializable

@Serializable
data class Item(
    val id: Long = 0L,
    val name: String,
    val description: String = ""
)
