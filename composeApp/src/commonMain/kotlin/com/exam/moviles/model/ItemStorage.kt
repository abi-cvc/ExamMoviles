package com.exam.moviles.model

import kotlinx.serialization.Serializable

@Serializable
data class ItemStorage(val items: List<Item> = emptyList())
