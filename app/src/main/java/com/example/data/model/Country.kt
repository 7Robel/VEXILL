package com.example.data.model

enum class Difficulty {
    EASY, MEDIUM, HARD, EXPERT
}

enum class FlagStyle {
    HORIZONTAL_STRIPES,
    VERTICAL_STRIPES,
    JAPAN_STYLE,
    BRAZIL_STYLE,
    USA_STYLE,
    CANADA_STYLE,
    CROSS_STYLE, // e.g. Finland, Sweden
    UK_STYLE,    // Red/white saltire & cross on blue
    DIAGONAL_STRIPES, // Seychelles radiating, etc.
    SOUTH_AFRICA_STYLE, // Green Y-shape with triangles
    COMPLEX_STAR, // Star on vertical/horizontal/solid background
}

data class Country(
    val code: String,
    val name: String,
    val capital: String,
    val population: String,
    val continent: String,
    val currency: String,
    val difficulty: Difficulty,
    val flagStyle: FlagStyle,
    val colorHexes: List<String>, // Hex values like "#FF0000"
    val emoji: String,
    val trivia: String
)
