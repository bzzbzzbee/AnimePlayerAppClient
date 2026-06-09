package com.example.myapplication.data.model

sealed class AppError : Exception() {
    data object NetworkConnection : AppError() // Нет интернета / Таймаут
    data object ServerUnavailable : AppError() // Ошибка 500 / Сервер Kodik или бэкенд упал
    data object Unauthorized : AppError()      // Протух JWT-токен (нужно перелогинить)
    data object NotFound : AppError()          // Аниме удалено / Серия не найдена в торрентах
    data class Unknown(val msg: String) : AppError() // Критическая непредвиденная ошибка


    val localizedMessageText: String
        get() = when (this) {
            NetworkConnection -> "Отсутствует подключение к интернету. Проверьте сеть."
            ServerUnavailable -> "Сервер временно недоступен. Попробуйте позже."
            Unauthorized -> "Сессия устарела. Пожалуйста, войдите в аккаунт заново."
            NotFound -> "Запрашиваемый материал не найден."
            is Unknown -> "Произошла непредвиденная ошибка: $msg"
        }
}