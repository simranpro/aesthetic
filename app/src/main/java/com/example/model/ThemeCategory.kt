package com.example.model

enum class ThemeCategory(val displayName: String) {
    COQUETTE("Coquette"),
    PASTEL("Pastel"),
    PINK("Pink"),
    LAVENDER("Lavender"),
    KAWAII("Kawaii"),
    FLORAL("Floral"),
    MINIMAL("Minimal"),
    BEIGE("Beige"),
    DARK("Dark"),
    GOTHIC("Gothic"),
    GALAXY("Galaxy"),
    NEON("Neon"),
    GAMING("Gaming"),
    GLASSMORPHISM("Glassmorphism"),
    TRANSPARENT("Transparent"),
    LUXURY("Luxury"),
    SEASONAL("Seasonal"),
    COMMUNITY("Community Themes");

    companion object {
        fun fromName(name: String): ThemeCategory =
            entries.firstOrNull {
                it.name.equals(name, ignoreCase = true) ||
                    it.displayName.equals(name, ignoreCase = true)
            } ?: PASTEL
    }
}
