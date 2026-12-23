package com.example.data

import androidx.annotation.DrawableRes

enum class AppLanguage(val code: String) {
    AR("ar"),
    EN("en");

    val isArabic: Boolean get() = this == AR
}

enum class AppDestination(val route: String) {
    HOME("home"),
    FACILITIES("facilities"),
    COURSES("courses"),
    BOOKINGS("bookings"),
    PROFILE("profile")
}

enum class FacilityCategory(
    val id: String,
    val labelAr: String,
    val labelEn: String
) {
    ALL("all", "كل التصنيفات", "All Categories"),
    MULTI_PURPOSE("Multi-purpose", "متعدد الأغراض", "Multi-purpose"),
    SPORT("Sport", "رياضة", "Sport"),
    SCIENTIFIC("Scientific & Educational", "علمي وتعليمي", "Scientific & Educational"),
    TOURISM("Tourism & Accommodation", "إقامة وسياحة", "Tourism & Accommodation");

    fun label(isArabic: Boolean): String = if (isArabic) labelAr else labelEn
}

data class Facility(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val municipalityAr: String,
    val municipalityEn: String,
    val category: FacilityCategory,
    val descriptionAr: String,
    val descriptionEn: String,
    val hoursAr: String,
    val hoursEn: String,
    val tags: List<String>,
    val activitiesAr: List<String>,
    val activitiesEn: List<String>,
    val isPopular: Boolean = false,
    @DrawableRes val imageRes: Int
) {
    fun name(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
    fun municipality(isArabic: Boolean): String = if (isArabic) municipalityAr else municipalityEn
    fun description(isArabic: Boolean): String = if (isArabic) descriptionAr else descriptionEn
    fun hours(isArabic: Boolean): String = if (isArabic) hoursAr else hoursEn
    fun activities(isArabic: Boolean): List<String> = if (isArabic) activitiesAr else activitiesEn
}

data class TrainingCourse(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val dateAr: String,
    val dateEn: String,
    val locationAr: String,
    val locationEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val participantsLabelAr: String,
    val participantsLabelEn: String,
    @DrawableRes val imageRes: Int
) {
    fun title(isArabic: Boolean): String = if (isArabic) titleAr else titleEn
    fun date(isArabic: Boolean): String = if (isArabic) dateAr else dateEn
    fun location(isArabic: Boolean): String = if (isArabic) locationAr else locationEn
    fun description(isArabic: Boolean): String = if (isArabic) descriptionAr else descriptionEn
    fun participantsLabel(isArabic: Boolean): String =
        if (isArabic) participantsLabelAr else participantsLabelEn
}

data class SportActivity(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val filterTag: String,
    @DrawableRes val imageRes: Int
) {
    fun name(isArabic: Boolean): String = if (isArabic) nameAr else nameEn
}
