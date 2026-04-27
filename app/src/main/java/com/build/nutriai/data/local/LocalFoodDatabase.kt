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
        // Grains & Carbs
        FoodItem("Rice (Cooked)", 130, 3, 28, 0, "Carbs"),
        FoodItem("Brown Rice", 110, 3, 23, 1, "Carbs"),
        FoodItem("Roti / Chapati", 80, 3, 15, 1, "Carbs"),
        FoodItem("Oats", 389, 17, 66, 7, "Carbs"),
        FoodItem("Sweet Potato", 86, 2, 20, 0, "Carbs"),
        FoodItem("Bread (White)", 265, 9, 49, 3, "Carbs"),
        FoodItem("Bread (Brown)", 247, 13, 41, 3, "Carbs"),
        FoodItem("Quinoa", 120, 4, 21, 2, "Carbs"),
        FoodItem("Pasta (Cooked)", 131, 5, 25, 1, "Carbs"),
        
        // Proteins
        FoodItem("Chicken Breast (Grilled)", 165, 31, 0, 4, "Protein"),
        FoodItem("Egg (Large)", 70, 6, 0, 5, "Protein"),
        FoodItem("Egg White", 17, 4, 0, 0, "Protein"),
        FoodItem("Paneer", 265, 18, 1, 20, "Protein"),
        FoodItem("Tofu", 76, 8, 2, 5, "Protein"),
        FoodItem("Fish (Salmon)", 208, 20, 0, 13, "Protein"),
        FoodItem("Fish (Tilapia)", 128, 26, 0, 3, "Protein"),
        FoodItem("Beef (Lean)", 250, 26, 0, 15, "Protein"),
        FoodItem("Dal (Lentils)", 116, 9, 20, 0, "Protein"),
        FoodItem("Soy Chunks", 345, 52, 33, 1, "Protein"),

        // Fruits
        FoodItem("Banana", 89, 1, 23, 0, "Fruit"),
        FoodItem("Apple", 52, 0, 14, 0, "Fruit"),
        FoodItem("Mango", 60, 1, 15, 0, "Fruit"),
        FoodItem("Orange", 47, 1, 12, 0, "Fruit"),
        FoodItem("Grapes", 67, 1, 17, 0, "Fruit"),
        FoodItem("Watermelon", 30, 1, 8, 0, "Fruit"),
        FoodItem("Papaya", 43, 0, 11, 0, "Fruit"),
        FoodItem("Pineapple", 50, 1, 13, 0, "Fruit"),
        FoodItem("Guava", 68, 3, 14, 1, "Fruit"),
        FoodItem("Pomegranate", 83, 2, 19, 1, "Fruit"),
        FoodItem("Strawberry", 33, 1, 8, 0, "Fruit"),
        FoodItem("Blueberry", 57, 1, 14, 0, "Fruit"),
        FoodItem("Kiwi", 61, 1, 15, 1, "Fruit"),

        // Dairy & Fats
        FoodItem("Milk (Full Cream)", 62, 3, 5, 3, "Dairy"),
        FoodItem("Milk (Skimmed)", 34, 3, 5, 0, "Dairy"),
        FoodItem("Curd / Yogurt", 61, 3, 5, 4, "Dairy"),
        FoodItem("Greek Yogurt", 59, 10, 4, 0, "Dairy"),
        FoodItem("Almonds", 579, 21, 22, 50, "Healthy Fats"),
        FoodItem("Walnuts", 654, 15, 14, 65, "Healthy Fats"),
        FoodItem("Peanut Butter", 588, 25, 20, 50, "Healthy Fats"),
        FoodItem("Olive Oil (1 tbsp)", 119, 0, 0, 14, "Healthy Fats"),
        FoodItem("Avocado", 160, 2, 9, 15, "Healthy Fats")
    )

    fun search(query: String): List<FoodItem> {
        val lower = query.lowercase()
        return items.filter { it.name.lowercase().contains(lower) || it.category.lowercase().contains(lower) }.sortedBy { it.name }
    }
}
