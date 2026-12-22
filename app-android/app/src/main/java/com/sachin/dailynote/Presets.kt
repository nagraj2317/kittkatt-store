package com.sachin.dailynote

data class Preset(
    val name: String,
    val bg: String,
    val ink: String,
    val accent: String,
    val header: String,
    val font: String,
    val decor: String
)

object Presets {
    val list = listOf(
        Preset("Morning Post", "#FFFFFF", "#1F2937", "#B45309", "band", "serif", "none"),
        Preset("Grid Notebook", "#FFFDF7", "#1F2937", "#B45309", "none", "serif", "lines"),
        Preset("Sticky Wall", "#FFF6E5", "#3B2F2F", "#D97706", "ribbon", "sans", "dots"),
        Preset("Terminal", "#0E1116", "#D1FAE5", "#34D399", "topline", "mono", "none"),
        Preset("Editorial", "#FFFFFF", "#111827", "#9F1239", "big", "serif", "none"),
        Preset("Swiss Minimal", "#FFFFFF", "#111111", "#111111", "topline", "sans", "none"),
        Preset("Photo Journal", "#FAFAF9", "#1C1917", "#C2410C", "band", "sans", "none"),
        Preset("Ticket Stub", "#FFFBF0", "#3F3F46", "#7C2D12", "stub", "mono", "dots"),
        Preset("Zine Fold", "#FFFDF5", "#222222", "#DC2626", "topline", "serif", "lines"),
        Preset("Ledger", "#FFFFFF", "#111827", "#0F766E", "topline", "sans", "rules"),
        Preset("Postcard", "#FFF9F0", "#292524", "#B91C1C", "band", "serif", "none"),
        Preset("Poster Bold", "#111111", "#FFFFFF", "#F59E0B", "big", "sans", "none"),
        Preset("Midnight", "#141826", "#E5E7EB", "#818CF8", "band", "sans", "none"),
        Preset("Kraft Paper", "#EFE3CF", "#3F3124", "#8B5E34", "ribbon", "serif", "none"),
        Preset("Rose Diary", "#FFF1F5", "#4C1D24", "#E2557B", "band", "serif", "lines"),
        Preset("Blue Print", "#0B2545", "#E0F2FE", "#38BDF8", "topline", "mono", "grid"),
        Preset("Sticky Yellow", "#FFF9C4", "#3F3F1F", "#F59E0B", "ribbon", "sans", "dots"),
        Preset("Typewriter", "#FBF7EE", "#2B2B2B", "#7C2D12", "topline", "mono", "lines"),
        Preset("Comic Panel", "#FFFFFF", "#111111", "#F97316", "band", "sans", "grid"),
        Preset("Vintage Stamp", "#F5EEDC", "#4A3B2A", "#8B5E34", "stub", "serif", "dots"),
        Preset("Neon Night", "#0A0A0F", "#F5F3FF", "#A855F7", "band", "sans", "none"),
        Preset("Mint Clean", "#F0FDF4", "#14532D", "#16A34A", "topline", "sans", "none"),
        Preset("Warm Sunset", "#FFF4E6", "#3B1F0B", "#EA580C", "big", "serif", "none"),
        Preset("Ink Brush", "#FAFAF7", "#1A1A1A", "#334155", "side", "serif", "none"),
        Preset("Gold Frame", "#FFFDF6", "#2B2118", "#D4AF37", "frame", "serif", "none"),
        Preset("Handwriting", "#FFFDF8", "#1B2A6B", "#B91C1C", "topline", "hand", "lines"),
        Preset("Floral Border", "#FFFFFF", "#1F2937", "#2E7D32", "topline", "serif", "floral"),
        Preset("Autumn Notes", "#F3E0C7", "#4A3728", "#8B5E34", "ribbon", "serif", "leaves"),
        Preset("Schedule Stars", "#EAF6D8", "#1B2A6B", "#F59E0B", "big", "sans", "stars"),
        Preset("Pink Planner", "#F7C6C7", "#5D2A2E", "#C2185B", "big", "serif", "daisies"),
        Preset("Tulip Frame", "#FFFFFF", "#1F2937", "#E91E63", "none", "serif", "tulips"),
        Preset("Monthly Planner", "#FFFFFF", "#1F2937", "#7C8B3A", "none", "serif", "watercolor"),
        Preset("Blue Floral", "#FFFFFF", "#1F2937", "#1A237E", "frame", "serif", "bluefloral"),
        Preset("Lavender Notes", "#F7F2FB", "#4A2C5A", "#8E44AD", "big", "serif", "lavender")
    )
}
