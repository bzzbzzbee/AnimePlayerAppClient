package com.example.myapplication.presentation.root

sealed interface NavEvent {
    data class OpenDetails(val animeId: Int) : NavEvent
    data object Close : NavEvent
    data object OpenAuthTab : NavEvent
}