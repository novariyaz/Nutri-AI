package com.build.nutriai.data.local

/**
 * Local JSON-like database for common foods.
 * Used for guided food input and offline searching.
 */
object LocalFoodDatabase {

    data class FoodItem(
        val name: String,
        val calories: Int,
        val protein: Int,
        val carbs: Int,
        val fat: Int,
        val category: String
    )

    val items = listOf(
        FoodItem("Rice (1 bowl)", 200, 4, 45, 0, "Carbs"),
        FoodItem("Roti (1 pc)", 80, 3, 15, 1, "Carbs"),
        FoodItem("Egg (1 pc)", 70, 6, 0, 5, "Protein"),
        FoodItem("Chicken Breast (100g)", 165, 31, 0, 4, "Protein"),
        FoodItem("Paneer (100g)", 265, 18, 1, 20, "Protein"),
        FoodItem("Oats (100g)", 390, 17, 66, 7, "Carbs"),
        FoodItem("Dal (1 bowl)", 150, 7, 20, 4, "Protein"),
        FoodItem("Milk (250ml)", 150, 8, 12, 8, "Dairy"),
        FoodItem("Banana (1 pc)", 105, 1, 27, 0, "Fruit"),
        FoodItem("Apple (1 pc)", 95, 0, 25, 0, "Fruit"),
        FoodItem("Almonds (10 pcs)", 70, 3, 2, 6, "Healthy Fats"),
        FoodItem("Peanut Butter (1 tbsp)", 95, 4, 3, 8, "Healthy Fats"),
        FoodItem("Whey Protein (1 scoop)", 120, 25, 3, 1, "Supplement"),
        FoodItem("Sweet Potato (100g)", 86, 2, 20, 0, "Carbs")
    )

    fun search(query: String): List<FoodItem> {
        val lower = query.lowercase()
        return items.filter { it.name.lowercase().contains(lower) || it.category.lowercase().contains(lower) }
    }
}
