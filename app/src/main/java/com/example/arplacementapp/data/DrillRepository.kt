package com.example.arplacementapp.data


object DrillRepository {
    val drills = listOf(
        Drill("drill_1", "Drill Alpha", "Description for Drill Alpha: Focus on precision.", "Tip: Keep your stance balanced.", "placeholder_image"),
        Drill("drill_2", "Drill Beta", "Description for Drill Beta: Speed and agility.", "Tip: Explode from the start.", "placeholder_image"),
        Drill("drill_3", "Drill Gamma", "Description for Drill Gamma: Endurance challenge.", "Tip: Pace yourself effectively.", "placeholder_image")
    )

    fun getDrillById(id: String?): Drill? {
        return drills.find { it.id == id }
    }
}