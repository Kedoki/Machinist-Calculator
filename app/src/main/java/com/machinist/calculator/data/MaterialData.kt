package com.machinist.calculator.data

/**
 * Recommended cutting speeds (SFM / m/min) for common workpiece materials
 * and tool types. Values are starting points for HSS and carbide tooling
 * in typical shop conditions. Always adjust for specific setups.
 */
object MaterialData {

    enum class ToolMaterial { HSS, CARBIDE }

    data class MaterialSpeed(
        val material: String,
        val category: String,
        val hssSfm: IntRange,       // SFM range for HSS tooling
        val carbideSfm: IntRange,   // SFM range for carbide tooling
        val notes: String = ""
    )

    val materials: List<MaterialSpeed> = listOf(
        // Aluminum
        MaterialSpeed("Aluminum 6061-T6", "Aluminum", 250..400, 800..1500, "Excellent machinability"),
        MaterialSpeed("Aluminum 7075-T6", "Aluminum", 200..350, 600..1200, "Aerospace grade"),
        MaterialSpeed("Aluminum Cast (356)", "Aluminum", 150..250, 400..800, "Silicon content varies"),

        // Steel
        MaterialSpeed("Steel 1018 (mild)", "Carbon Steel", 80..120, 400..600, "Low carbon, easy machining"),
        MaterialSpeed("Steel 1045", "Carbon Steel", 70..100, 350..500, "Medium carbon"),
        MaterialSpeed("Steel 4140 (pre-hard)", "Alloy Steel", 60..90, 300..450, "Cr-Mo alloy, 28-32 HRC"),
        MaterialSpeed("Steel 4140 (annealed)", "Alloy Steel", 80..110, 400..550, "Soft state"),
        MaterialSpeed("Steel A2 Tool Steel", "Tool Steel", 50..80, 250..400, "Air-hardening, annealed"),
        MaterialSpeed("Steel D2 Tool Steel", "Tool Steel", 40..70, 200..350, "High carbide content"),
        MaterialSpeed("Steel O1 Tool Steel", "Tool Steel", 60..90, 300..450, "Oil-hardening, annealed"),

        // Stainless
        MaterialSpeed("Stainless 303", "Stainless Steel", 60..90, 300..500, "Free-machining grade"),
        MaterialSpeed("Stainless 304", "Stainless Steel", 40..70, 200..400, "Work-hardens — keep feeds up"),
        MaterialSpeed("Stainless 316", "Stainless Steel", 40..70, 200..350, "Moly added — tougher than 304"),
        MaterialSpeed("Stainless 17-4 PH", "Stainless Steel", 50..80, 250..400, "Precipitation hardening"),

        // Other metals
        MaterialSpeed("Brass 360 (free machining)", "Brass/Bronze", 150..300, 600..1200, "Excellent machinability"),
        MaterialSpeed("Bronze 932 (bearing)", "Brass/Bronze", 100..200, 400..800, "Leaded bearing bronze"),
        MaterialSpeed("Copper (pure)", "Copper", 100..200, 400..800, "Gummy — use sharp tools"),
        MaterialSpeed("Cast Iron (gray, Class 30)", "Cast Iron", 80..120, 400..600, "Abrasive — carbide preferred"),
        MaterialSpeed("Cast Iron (ductile)", "Cast Iron", 60..100, 300..500, "Tougher than gray iron"),

        // Plastics
        MaterialSpeed("Delrin / Acetal", "Plastic", 200..400, 600..1500, "Low melting point — watch heat"),
        MaterialSpeed("Nylon 6/6", "Plastic", 150..300, 400..1000, "Can be stringy"),
        MaterialSpeed("HDPE / UHMW", "Plastic", 100..250, 300..800, "Very soft — sharp tools essential"),
        MaterialSpeed("Polycarbonate", "Plastic", 150..300, 400..1000, "Prone to cracking — avoid dull tools"),
        MaterialSpeed("PEEK", "Plastic", 100..200, 300..600, "High-temp engineering plastic"),
        MaterialSpeed("G10 / FR4 (fiberglass)", "Composite", 50..100, 200..400, "Highly abrasive — carbide only")
    )

    fun byCategory(category: String): List<MaterialSpeed> =
        materials.filter { it.category.equals(category, ignoreCase = true) }

    fun search(query: String): List<MaterialSpeed> =
        materials.filter { it.material.contains(query, ignoreCase = true) }

    fun categories(): List<String> = materials.map { it.category }.distinct().sorted()

    /**
     * Get recommended SFM range for a material and tool type.
     */
    fun getSfmRange(material: String, toolMaterial: ToolMaterial): IntRange? {
        val entry = materials.find { it.material.equals(material, ignoreCase = true) } ?: return null
        return when (toolMaterial) {
            ToolMaterial.HSS -> entry.hssSfm
            ToolMaterial.CARBIDE -> entry.carbideSfm
        }
    }
}
