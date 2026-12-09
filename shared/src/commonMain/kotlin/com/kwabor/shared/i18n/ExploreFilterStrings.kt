package com.kwabor.shared.i18n

data class ExploreFilterStrings(
    val title: String,
    val active: String,
    val apply: String,
    val reset: String,
    val minimumPrice: String,
    val maximumPrice: String,
    val invalidPrice: String,
    val allDates: String,
    val today: String,
    val weekend: String,
    val thisWeek: String,
    val thisMonth: String,
    val nextMonth: String,
    val emptyTitle: String,
)

internal val frenchExploreFilterStrings = ExploreFilterStrings(
    title = "Filtres",
    active = "Filtres actifs",
    apply = "Appliquer",
    reset = "Réinitialiser",
    minimumPrice = "Prix min. (F)",
    maximumPrice = "Prix max. (F)",
    invalidPrice = "Saisissez des montants entiers positifs ou nuls, avec le minimum avant le maximum.",
    allDates = "Toutes les dates",
    today = "Aujourd’hui",
    weekend = "Ce week-end",
    thisWeek = "Cette semaine",
    thisMonth = "Ce mois",
    nextMonth = "Mois prochain",
    emptyTitle = "Aucun résultat — élargissez vos filtres",
)
