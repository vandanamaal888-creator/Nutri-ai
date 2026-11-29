package com.example.data

data class IndianFoodItem(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val categoryEn: String,
    val categoryHi: String,
    val foodGroupEn: String,
    val foodGroupHi: String,
    val highlightEn: String,
    val highlightHi: String,
    val servingTipEn: String,
    val servingTipHi: String,
    val allergens: List<String>,
    val tags: List<String>
) {
    fun name(isHindi: Boolean) = if (isHindi) nameHi else nameEn
    fun category(isHindi: Boolean) = if (isHindi) categoryHi else categoryEn
    fun foodGroup(isHindi: Boolean) = if (isHindi) foodGroupHi else foodGroupEn
    fun highlight(isHindi: Boolean) = if (isHindi) highlightHi else highlightEn
    fun servingTip(isHindi: Boolean) = if (isHindi) servingTipHi else servingTipEn
}

data class CuratedRecipe(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val cuisineEn: String,
    val cuisineHi: String,
    val mealTypeEn: String,
    val mealTypeHi: String,
    val prepMinutes: Int,
    val ingredientsEn: List<String>,
    val ingredientsHi: List<String>,
    val stepsEn: List<String>,
    val stepsHi: List<String>,
    val highlightEn: String,
    val highlightHi: String,
    val allergens: List<String>
) {
    fun title(isHindi: Boolean) = if (isHindi) titleHi else titleEn
    fun cuisine(isHindi: Boolean) = if (isHindi) cuisineHi else cuisineEn
    fun mealType(isHindi: Boolean) = if (isHindi) mealTypeHi else mealTypeEn
    fun ingredients(isHindi: Boolean) = if (isHindi) ingredientsHi else ingredientsEn
    fun steps(isHindi: Boolean) = if (isHindi) stepsHi else stepsEn
    fun highlight(isHindi: Boolean) = if (isHindi) highlightHi else highlightEn
}

data class AllergenCategory(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val examplesEn: String,
    val examplesHi: String,
    val keywords: List<String>
) {
    fun label(isHindi: Boolean) = if (isHindi) labelHi else labelEn
    fun examples(isHindi: Boolean) = if (isHindi) examplesHi else examplesEn
}

object IndianFoodCatalog {

    val allergenCategories: List<AllergenCategory> = listOf(
        AllergenCategory(
            id = "Peanuts",
            labelEn = "Peanuts",
            labelHi = "मूंगफली",
            examplesEn = "Peanuts, groundnut oil, peanut chutney",
            examplesHi = "मूंगफली, मूंगफली तेल, चटनी",
            keywords = listOf("peanut", "peanuts", "groundnut", "singdana", "मूंगफली")
        ),
        AllergenCategory(
            id = "Dairy",
            labelEn = "Dairy & Milk",
            labelHi = "डेयरी और दूध",
            examplesEn = "Milk, paneer, curd/dahi, ghee, butter, raita",
            examplesHi = "दूध, पनीर, दही, घी, मक्खन, रायता",
            keywords = listOf("dairy", "milk", "paneer", "curd", "dahi", "ghee", "butter", "cheese", "cream", "yogurt", "raita", "buttermilk", "दूध", "पनीर", "दही", "घी", "रायता")
        ),
        AllergenCategory(
            id = "Gluten",
            labelEn = "Gluten & Wheat",
            labelHi = "ग्लूटेन और गेहूँ",
            examplesEn = "Wheat roti, rava/suji, daliya, atta, paratha",
            examplesHi = "गेहूँ की रोटी, सूजी, दलिया, आटा, पराठा",
            keywords = listOf("gluten", "wheat", "roti", "phulka", "rava", "semolina", "suji", "daliya", "maida", "atta", "paratha", "thepla", "गेहूँ", "रोटी", "सूजी", "दलिया")
        ),
        AllergenCategory(
            id = "Soy",
            labelEn = "Soy",
            labelHi = "सोया",
            examplesEn = "Soybeans, tofu, soya chunks, soy sauce",
            examplesHi = "सोयाबीन, टोफू, सोया चंक्स",
            keywords = listOf("soy", "soya", "tofu", "edamame", "सोया", "टोफू")
        ),
        AllergenCategory(
            id = "Tree Nuts",
            labelEn = "Tree Nuts",
            labelHi = "मेवे (नट्स)",
            examplesEn = "Almonds, cashews, walnuts, pistachios",
            examplesHi = "बादाम, काजू, अखरोट, पिस्ता",
            keywords = listOf("tree nut", "tree nuts", "almond", "cashew", "walnut", "pistachio", "badam", "kaju", "बादाम", "काजू", "अखरोट", "पिस्ता")
        ),
        AllergenCategory(
            id = "Eggs",
            labelEn = "Eggs",
            labelHi = "अंडे",
            examplesEn = "Eggs, omelette, egg bhurji",
            examplesHi = "अंडा, ऑमलेट, एग भुर्जी",
            keywords = listOf("egg", "eggs", "omelette", "अंडा", "अंडे")
        ),
        AllergenCategory(
            id = "Sesame",
            labelEn = "Sesame",
            labelHi = "तिल",
            examplesEn = "Sesame seeds (til), sesame oil, tahini",
            examplesHi = "सफेद/काला तिल, तिल का तेल",
            keywords = listOf("sesame", "til", "tahini", "तिल")
        ),
        AllergenCategory(
            id = "Mustard",
            labelEn = "Mustard",
            labelHi = "राई / सरसों",
            examplesEn = "Mustard seeds (rai), mustard oil (sarson)",
            examplesHi = "राई, सरसों के दाने, सरसों का तेल",
            keywords = listOf("mustard", "rai", "sarson", "राई", "सरसों")
        ),
        AllergenCategory(
            id = "Shellfish",
            labelEn = "Shellfish",
            labelHi = "शेलफिश",
            examplesEn = "Prawns, shrimp, crab, lobster",
            examplesHi = "झींगा, केकड़ा",
            keywords = listOf("shellfish", "shrimp", "prawn", "crab", "lobster", "झींगा")
        )
    )

    val commonAllergens: List<String> = allergenCategories.map { it.id }

    val commonDietaryRestrictions = listOf(
        "High Protein",
        "Balanced Carbs",
        "Low Sodium",
        "No Onion & Garlic",
        "Satvik",
        "Lactose Free",
        "Gluten Free",
        "Home-Style Light Oil"
    )

    fun matchingAllergens(itemAllergens: List<String>, userAllergies: List<String>): List<String> {
        if (userAllergies.isEmpty() || itemAllergens.isEmpty()) return emptyList()
        val normalizedUser = userAllergies.map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        return itemAllergens.filter { allergen ->
            val low = allergen.lowercase()
            normalizedUser.any { u ->
                low.contains(u) || u.contains(low) ||
                    (u == "milk" && low == "dairy") ||
                    (u == "wheat" && low == "gluten") ||
                    (u == "nuts" && (low == "tree nuts" || low == "peanuts"))
            }
        }
    }

    fun findAllergenMatchesInText(text: String, userAllergies: List<String>): List<String> {
        if (userAllergies.isEmpty() || text.isBlank()) return emptyList()
        val lowerText = text.lowercase()
        val hits = linkedSetOf<String>()
        for (rawAllergy in userAllergies) {
            val allergy = rawAllergy.trim()
            if (allergy.isEmpty()) continue
            val lowAllergy = allergy.lowercase()
            val category = allergenCategories.firstOrNull { cat ->
                cat.id.equals(allergy, ignoreCase = true) ||
                    cat.labelEn.equals(allergy, ignoreCase = true) ||
                    cat.labelHi == allergy ||
                    cat.keywords.any { it == lowAllergy }
            }
            if (category != null) {
                if (category.keywords.any { kw -> lowerText.contains(kw) }) {
                    hits.add(category.id)
                }
            } else if (lowerText.contains(lowAllergy)) {
                hits.add(allergy)
            }
        }
        return hits.toList()
    }

    fun recipeAllergenMatches(recipe: CuratedRecipe, userAllergies: List<String>): List<String> {
        if (userAllergies.isEmpty()) return emptyList()
        val tagHits = matchingAllergens(recipe.allergens, userAllergies)
        val combinedText = buildString {
            append(recipe.titleEn).append(' ')
            append(recipe.titleHi).append(' ')
            append(recipe.ingredientsEn.joinToString(" ")).append(' ')
            append(recipe.ingredientsHi.joinToString(" "))
        }
        val textHits = findAllergenMatchesInText(combinedText, userAllergies)
        return (tagHits + textHits).distinct()
    }

    fun savedRecipeAllergenMatches(recipe: SavedRecipe, userAllergies: List<String>): List<String> {
        if (userAllergies.isEmpty()) return emptyList()
        val combinedText = buildString {
            append(recipe.title).append(' ')
            append(recipe.ingredients.joinToString(" "))
        }
        return findAllergenMatchesInText(combinedText, userAllergies)
    }

    fun mealPlanAllergenMatches(plan: SavedMealPlan, userAllergies: List<String>): List<String> {
        if (userAllergies.isEmpty()) return emptyList()
        val combinedText = buildString {
            append(plan.title).append(' ')
            append(plan.breakfast).append(' ')
            append(plan.lunch).append(' ')
            append(plan.snacks).append(' ')
            append(plan.dinner)
        }
        return findAllergenMatchesInText(combinedText, userAllergies)
    }

    fun foodAllergenMatches(food: IndianFoodItem, userAllergies: List<String>): List<String> {
        if (userAllergies.isEmpty()) return emptyList()
        val tagHits = matchingAllergens(food.allergens, userAllergies)
        val textHits = findAllergenMatchesInText("${food.nameEn} ${food.nameHi} ${food.highlightEn}", userAllergies)
        return (tagHits + textHits).distinct()
    }

    val foods: List<IndianFoodItem> = listOf(
        IndianFoodItem(
            id = "roti",
            nameEn = "Whole-Wheat Roti (Phulka)",
            nameHi = "गेहूँ की रोटी (फुल्का)",
            categoryEn = "Grains & Breads",
            categoryHi = "अनाज और रोटी",
            foodGroupEn = "Whole Grain • Complex Carbs & Fiber",
            foodGroupHi = "साबुत अनाज • फाइबर और जटिल कार्ब्स",
            highlightEn = "A staple whole-wheat flatbread providing steady energy and dietary fiber.",
            highlightHi = "साबुत गेहूँ से बनी पारंपरिक रोटी जो स्थिर ऊर्जा और फाइबर देती है।",
            servingTipEn = "Pair with a bowl of dal, leafy sabzi, and fresh kachumber salad.",
            servingTipHi = "इसे एक कटोरी दाल, हरी सब्ज़ी और ताज़ा सलाद के साथ परोसें।",
            allergens = listOf("Gluten"),
            tags = listOf("Veg", "Vegan", "North Indian", "Staple")
        ),
        IndianFoodItem(
            id = "moong_dal",
            nameEn = "Yellow Moong Dal Tadka",
            nameHi = "पीली मूंग दाल तड़का",
            categoryEn = "Lentils & Pulses",
            categoryHi = "दाल और दलहन",
            foodGroupEn = "Plant Protein • Easy to Digest",
            foodGroupHi = "वनस्पति प्रोटीन • सुपाच्य",
            highlightEn = "Light, comforting split lentil rich in plant protein and gentle on digestion.",
            highlightHi = "हल्की और सुपाच्य दाल जो वनस्पति प्रोटीन का बेहतरीन स्रोत है।",
            servingTipEn = "Add a squeeze of fresh lemon to brighten flavor and support iron absorption.",
            servingTipHi = "स्वाद और आयरन अवशोषण के लिए ऊपर से ताज़ा नींबू निचोड़ें।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "High Protein")
        ),
        IndianFoodItem(
            id = "rice",
            nameEn = "Steamed Rice (Basmati / Hand-Pounded)",
            nameHi = "उबला चावल (बासमती / ब्राउन राइस)",
            categoryEn = "Grains & Breads",
            categoryHi = "अनाज और रोटी",
            foodGroupEn = "Energy Grain • Naturally Gluten-Free",
            foodGroupHi = "ऊर्जा अनाज • ग्लूटेन-मुक्त",
            highlightEn = "Naturally gluten-free grain that forms a complete amino acid pair when eaten with dal.",
            highlightHi = "प्राकृतिक रूप से ग्लूटेन-मुक्त अनाज जो दाल के साथ मिलकर संपूर्ण प्रोटीन बनाता है।",
            servingTipEn = "Balance the plate with generous dal, sambar, and sautéed seasonal vegetables.",
            servingTipHi = "थाली में भरपूर दाल, सांबर और मौसमी सब्ज़ियों के साथ संतुलित करें।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "Staple")
        ),
        IndianFoodItem(
            id = "paneer",
            nameEn = "Fresh Paneer (Indian Cottage Cheese)",
            nameHi = "ताज़ा पनीर",
            categoryEn = "Dairy & Protein",
            categoryHi = "डेयरी और प्रोटीन",
            foodGroupEn = "Vegetarian Protein • Calcium Source",
            foodGroupHi = "शाकाहारी प्रोटीन • कैल्शियम स्रोत",
            highlightEn = "Wholesome vegetarian protein and calcium source versatile for bhurji, tikka, or palak paneer.",
            highlightHi = "पौष्टिक शाकाहारी प्रोटीन और कैल्शियम का स्रोत — भुर्जी या पालक पनीर के लिए उत्तम।",
            servingTipEn = "Cook with spinach, bell peppers, or tomatoes using minimal oil and aromatic spices.",
            servingTipHi = "कम तेल में पालक, शिमला मिर्च या टमाटर के साथ पकाएं।",
            allergens = listOf("Dairy"),
            tags = listOf("Veg", "High Protein", "Gluten-Free", "North Indian")
        ),
        IndianFoodItem(
            id = "idli",
            nameEn = "Steamed Idli with Sambar",
            nameHi = "भाप में पकी इडली और सांबर",
            categoryEn = "South Indian Classics",
            categoryHi = "दक्षिण भारतीय व्यंजन",
            foodGroupEn = "Fermented Grain & Lentil • Gut-Friendly",
            foodGroupHi = "किण्वित अनाज-दाल • पाचन मित्र",
            highlightEn = "Oil-free steamed fermented rice-urad cakes paired with vegetable-rich lentil sambar.",
            highlightHi = "बिना तेल भाप में पकी इडली और सब्ज़ियों से भरपूर सांबर एक हल्का संतुलित भोजन है।",
            servingTipEn = "Include extra drumstick, carrot, and pumpkin pieces in sambar for fiber.",
            servingTipHi = "फाइबर के लिए सांबर में सहजन, गाजर और कद्दू शामिल करें।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "South Indian")
        ),
        IndianFoodItem(
            id = "dosa",
            nameEn = "Crisp Moong or Classic Dosa",
            nameHi = "क्रिस्पी मूंग या क्लासिक डोसा",
            categoryEn = "South Indian Classics",
            categoryHi = "दक्षिण भारतीय व्यंजन",
            foodGroupEn = "Fermented Lentil Crepe • Balanced Meal",
            foodGroupHi = "किण्वित दाल-चावल चीला",
            highlightEn = "Light, fermented South Indian crepe; adding moong or ragi increases plant protein and fiber.",
            highlightHi = "हल्का किण्वित डोसा; मूंग या रागी मिलाने से प्रोटीन और फाइबर बढ़ता है।",
            servingTipEn = "Serve with vegetable sambar and freshly ground coconut-coriander chutney.",
            servingTipHi = "सब्ज़ी वाले सांबर और ताज़ी नारियल-धनिया चटनी के साथ खाएं।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "South Indian")
        ),
        IndianFoodItem(
            id = "palak_sabzi",
            nameEn = "Palak & Seasonal Green Sabzi",
            nameHi = "पालक और मौसमी हरी सब्ज़ी",
            categoryEn = "Vegetables",
            categoryHi = "हरी सब्ज़ियाँ",
            foodGroupEn = "Leafy Greens • Iron, Folate & Fiber",
            foodGroupHi = "पत्तेदार सब्ज़ी • आयरन और फाइबर",
            highlightEn = "Nutrient-dense dark leafy greens packed with vitamins A, C, K, folate, and dietary fiber.",
            highlightHi = "आयरन, फोलेट, विटामिन और फाइबर से भरपूर मौसमी हरी पत्तेदार सब्ज़ियाँ।",
            servingTipEn = "Lightly sauté with garlic, cumin, or green peas to keep vibrant color and nutrients.",
            servingTipHi = "जीरा और हल्के मसालों के साथ कम समय पकाकर पोषक तत्व सुरक्षित रखें।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "Vegetables")
        ),
        IndianFoodItem(
            id = "poha",
            nameEn = "Vegetable Kanda / Matar Poha",
            nameHi = "सब्ज़ी वाला पोहा",
            categoryEn = "Wholesome Breakfasts",
            categoryHi = "पौष्टिक नाश्ता",
            foodGroupEn = "Flattened Rice • Light Morning Energy",
            foodGroupHi = "चपटा चावल • हल्की सुबह की ऊर्जा",
            highlightEn = "Quick, wholesome breakfast rich in iron when tossed with peas, carrots, curry leaves, and lemon.",
            highlightHi = "मटर, गाजर, करी पत्ता और नींबू के साथ झटपट बनने वाला हल्का पौष्टिक नाश्ता।",
            servingTipEn = "Skip peanuts if allergic; add sprouted moong or roasted pumpkin seeds instead.",
            servingTipHi = "मूंगफली एलर्जी हो तो उसे हटाकर अंकुरित मूंग डालें।",
            allergens = listOf("Peanuts"),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "Breakfast")
        ),
        IndianFoodItem(
            id = "rajma",
            nameEn = "Rajma (Red Kidney Bean Curry)",
            nameHi = "राजमा मसाला",
            categoryEn = "Lentils & Pulses",
            categoryHi = "दाल और दलहन",
            foodGroupEn = "Legumes • High Fiber & Plant Protein",
            foodGroupHi = "फलियाँ • उच्च फाइबर और प्रोटीन",
            highlightEn = "Hearty North Indian legume dish providing sustained energy, fiber, and plant-based protein.",
            highlightHi = "फाइबर और वनस्पति प्रोटीन से भरपूर पारंपरिक उत्तर भारतीय व्यंजन।",
            servingTipEn = "Soak overnight and pair with steamed rice and crunchy onion-cucumber salad.",
            servingTipHi = "रात भर भिगोकर पकाएं और चावल व ताज़ा सलाद के साथ खाएं।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "High Protein", "North Indian")
        ),
        IndianFoodItem(
            id = "khichdi",
            nameEn = "Moong Dal Vegetable Khichdi",
            nameHi = "मूंग दाल सब्ज़ी खिचड़ी",
            categoryEn = "Balanced One-Pot Meals",
            categoryHi = "संपूर्ण एक-बर्तन भोजन",
            foodGroupEn = "Complete Grain + Lentil Comfort Bowl",
            foodGroupHi = "अनाज + दाल संतुलित भोजन",
            highlightEn = "Warm, nourishing combination of rice, moong dal, turmeric, and seasonal vegetables.",
            highlightHi = "चावल, मूंग दाल, हल्दी और मौसमी सब्ज़ियों का सुपाच्य और पौष्टिक मेल।",
            servingTipEn = "Add lauki, carrot, and peas directly while pressure cooking for extra fiber.",
            servingTipHi = "अतिरिक्त फाइबर के लिए लौकी, गाजर और मटर साथ में पकाएं।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "Dinner")
        ),
        IndianFoodItem(
            id = "dahi",
            nameEn = "Homemade Curd (Dahi) / Raita",
            nameHi = "घर का दही / रायता",
            categoryEn = "Dairy & Protein",
            categoryHi = "डेयरी और प्रोटीन",
            foodGroupEn = "Probiotic Dairy • Gut Health & Calcium",
            foodGroupHi = "प्रोबायोटिक डेयरी • पाचन और कैल्शियम",
            highlightEn = "Cooling probiotic accompaniment supporting gut wellness and refreshing Indian meals.",
            highlightHi = "पाचन को सहारा देने वाला प्राकृतिक प्रोबायोटिक और कैल्शियम युक्त दही।",
            servingTipEn = "Mix with grated cucumber, roasted cumin, and mint for a refreshing raita.",
            servingTipHi = "कद्दूकस खीरा, भुना जीरा और पुदीना मिलाकर रायता बनाएं।",
            allergens = listOf("Dairy"),
            tags = listOf("Veg", "Gluten-Free", "Probiotic")
        ),
        IndianFoodItem(
            id = "bhindi_lauki",
            nameEn = "Lauki & Bhindi Home-Style Sabzi",
            nameHi = "लौकी और भिंडी की सब्ज़ी",
            categoryEn = "Vegetables",
            categoryHi = "हरी सब्ज़ियाँ",
            foodGroupEn = "Hydrating Seasonal Vegetables • Fiber",
            foodGroupHi = "मौसमी सब्ज़ियाँ • जल और फाइबर",
            highlightEn = "Everyday Indian vegetables rich in hydration, soluble fiber, and gentle micronutrients.",
            highlightHi = "रोज़मर्रा की हल्की, फाइबर और नमी से भरपूर भारतीय सब्ज़ियाँ।",
            servingTipEn = "Cook in a covered kadhai with minimal oil, turmeric, and coriander powder.",
            servingTipHi = "कम तेल, हल्दी और धनिया पाउडर के साथ ढककर पकाएं।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "Vegetables")
        ),
        IndianFoodItem(
            id = "besan_chilla",
            nameEn = "Vegetable Besan Chilla",
            nameHi = "सब्ज़ी बेसन चीला",
            categoryEn = "Wholesome Breakfasts",
            categoryHi = "पौष्टिक नाश्ता",
            foodGroupEn = "Chickpea Flour • High Plant Protein",
            foodGroupHi = "चने का बेसन • उच्च वनस्पति प्रोटीन",
            highlightEn = "Savory chickpea-flour pancake loaded with grated veggies, ajwain, and fresh coriander.",
            highlightHi = "कद्दूकस सब्ज़ियों, अजवाइन और धनिया से बना प्रोटीन युक्त स्वादिष्ट चीला।",
            servingTipEn = "Enjoy with mint-coriander chutney for a filling breakfast or evening snack.",
            servingTipHi = "पुदीना-धनिया चटनी के साथ नाश्ते या शाम के स्नैक में खाएं।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "High Protein")
        ),
        IndianFoodItem(
            id = "sprouts_chaat",
            nameEn = "Sprouted Moong & Chana Chaat",
            nameHi = "अंकुरित मूंग और चना चाट",
            categoryEn = "Healthy Snacks",
            categoryHi = "स्वस्थ स्नैक्स",
            foodGroupEn = "Living Legumes • Protein & Vitamin C",
            foodGroupHi = "अंकुरित दलहन • प्रोटीन और फाइबर",
            highlightEn = "Crunchy, refreshing snack combining steamed sprouts, tomato, cucumber, and lemon.",
            highlightHi = "भाप में हल्के पके अंकुरित मूंग-चना, टमाटर, खीरा और नींबू का पौष्टिक स्नैक।",
            servingTipEn = "Lightly steam sprouts for 3 minutes for gentler digestion.",
            servingTipHi = "आसान पाचन के लिए अंकुरित अनाज को 3 मिनट हल्का भाप दें।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "High Protein")
        ),
        IndianFoodItem(
            id = "makhana",
            nameEn = "Roasted Makhana (Fox Nuts)",
            nameHi = "भुना मखाना",
            categoryEn = "Healthy Snacks",
            categoryHi = "स्वस्थ स्नैक्स",
            foodGroupEn = "Whole Seed Snack • Light & Crunchy",
            foodGroupHi = "हल्का और कुरकुरा स्नैक",
            highlightEn = "A wholesome evening tea-time alternative to deep-fried snacks, seasoned with turmeric or mint.",
            highlightHi = "तले हुए स्नैक्स का बेहतरीन विकल्प — हल्दी या पुदीना के साथ भुना मखाना।",
            servingTipEn = "Dry-roast on low heat until crisp and season lightly with rock salt and pepper.",
            servingTipHi = "धीमी आँच पर कुरकुरा भूनें और सेंधा नमक व काली मिर्च छिड़कें।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "Snack")
        ),
        IndianFoodItem(
            id = "daliya",
            nameEn = "Vegetable Daliya (Cracked Wheat)",
            nameHi = "सब्ज़ी दलिया",
            categoryEn = "Wholesome Breakfasts",
            categoryHi = "पौष्टिक नाश्ता",
            foodGroupEn = "Whole Grain • Sustained Satiety",
            foodGroupHi = "साबुत अनाज • भरपूर फाइबर",
            highlightEn = "Slow-releasing whole-grain porridge cooked with carrots, beans, peas, and mild spices.",
            highlightHi = "गाजर, बीन्स और मटर के साथ बना फाइबर युक्त धीरे ऊर्जा देने वाला भोजन।",
            servingTipEn = "Add yellow moong dal while cooking for a balanced grain-and-lentil bowl.",
            servingTipHi = "संतुलित प्रोटीन के लिए पकाते समय थोड़ी मूंग दाल मिलाएं।",
            allergens = listOf("Gluten"),
            tags = listOf("Veg", "Vegan", "North Indian", "Breakfast")
        ),
        IndianFoodItem(
            id = "ragi_malt",
            nameEn = "Ragi (Finger Millet) Malt / Roti",
            nameHi = "रागी माल्ट या रागी रोटी",
            categoryEn = "Grains & Breads",
            categoryHi = "अनाज और रोटी",
            foodGroupEn = "Ancient Millet • Calcium & Iron",
            foodGroupHi = "प्राचीन श्रीअन्न • कैल्शियम और आयरन",
            highlightEn = "Traditional Indian millet valued for natural calcium, iron, and slow-digesting fiber.",
            highlightHi = "प्राकृतिक कैल्शियम, आयरन और फाइबर से भरपूर पारंपरिक भारतीय श्रीअन्न।",
            servingTipEn = "Prepare savory ragi buttermilk malt with cumin and curry leaves.",
            servingTipHi = "छाछ, जीरा और करी पत्ता के साथ नमकीन रागी माल्ट बनाएं।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "South Indian")
        ),
        IndianFoodItem(
            id = "kachumber",
            nameEn = "Fresh Kachumber Salad",
            nameHi = "ताज़ा कचूमर सलाद",
            categoryEn = "Vegetables",
            categoryHi = "हरी सब्ज़ियाँ",
            foodGroupEn = "Raw Produce • Hydration & Crunch",
            foodGroupHi = "कच्ची सब्ज़ियाँ • ताज़गी और फाइबर",
            highlightEn = "Crisp diced cucumber, tomato, radish, coriander, and lemon adding freshness to every thali.",
            highlightHi = "खीरा, टमाटर, मूली, धनिया और नींबू का ताज़ा सलाद हर थाली को संतुलित बनाता है।",
            servingTipEn = "Eat alongside lunch and dinner to boost daily vegetable diversity.",
            servingTipHi = "रोज़ाना दोपहर और रात के भोजन के साथ एक कटोरी सलाद लें।",
            allergens = emptyList(),
            tags = listOf("Veg", "Vegan", "Gluten-Free", "Vegetables")
        )
    )

    val curatedRecipes: List<CuratedRecipe> = listOf(
        CuratedRecipe(
            id = "rec_moong_chilla",
            titleEn = "Spinach & Moong Dal Chilla",
            titleHi = "पालक और मूंग दाल चीला",
            cuisineEn = "North Indian",
            cuisineHi = "उत्तर भारतीय",
            mealTypeEn = "Breakfast",
            mealTypeHi = "नाश्ता",
            prepMinutes = 20,
            ingredientsEn = listOf(
                "1 cup yellow moong dal (soaked 3 hours)",
                "1 cup chopped fresh spinach (palak)",
                "1 inch ginger & 1 green chili (optional)",
                "1/2 tsp cumin seeds & pinch of turmeric",
                "Fresh coriander, salt to taste, 1 tsp cold-pressed oil"
            ),
            ingredientsHi = listOf(
                "1 कप पीली मूंग दाल (3 घंटे भिगोई हुई)",
                "1 कप बारीक कटा ताज़ा पालक",
                "1 इंच अदरक और 1 हरी मिर्च (ऐच्छिक)",
                "1/2 छोटा चम्मच जीरा और चुटकी भर हल्दी",
                "ताज़ा धनिया, स्वादानुसार नमक, 1 छोटा चम्मच तेल"
            ),
            stepsEn = listOf(
                "Blend soaked moong dal, spinach, ginger, and a splash of water into a smooth batter.",
                "Stir in cumin seeds, turmeric, chopped coriander, and salt.",
                "Heat a non-stick or cast-iron tawa, pour a ladle of batter, and spread evenly.",
                "Cook both sides on medium heat until crisp and golden. Serve warm with mint chutney."
            ),
            stepsHi = listOf(
                "भीगी मूंग दाल, पालक और अदरक को थोड़े पानी के साथ चिकना पीस लें।",
                "घोल में जीरा, हल्दी, बारीक धनिया और नमक मिलाएं।",
                "गर्म तवे पर एक करछुल घोल फैलाएं और हल्का तेल लगाएं।",
                "दोनों तरफ से सुनहरा सेंक लें और पुदीना चटनी के साथ गरमा-गरम परोसें।"
            ),
            highlightEn = "Rich in plant protein, iron-rich greens, and naturally gluten-free.",
            highlightHi = "वनस्पति प्रोटीन और आयरन युक्त पालक से भरपूर, प्राकृतिक रूप से ग्लूटेन-मुक्त।",
            allergens = emptyList()
        ),
        CuratedRecipe(
            id = "rec_oats_idli",
            titleEn = "Vegetable Oats & Rava Idli",
            titleHi = "सब्ज़ी ओट्स और रवा इडली",
            cuisineEn = "South Indian",
            cuisineHi = "दक्षिण भारतीय",
            mealTypeEn = "Breakfast",
            mealTypeHi = "नाश्ता",
            prepMinutes = 25,
            ingredientsEn = listOf(
                "1 cup dry-roasted rolled oats (powdered)",
                "1/2 cup fine semolina (rava)",
                "3/4 cup fresh curd (or plant yogurt for dairy-free)",
                "1/2 cup grated carrot & chopped beans",
                "1 tsp mustard seeds, curry leaves, pinch of baking soda"
            ),
            ingredientsHi = listOf(
                "1 कप भुने हुए ओट्स का आटा",
                "1/2 कप बारीक सूजी (रवा)",
                "3/4 कप ताज़ा दही (या प्लांट योगर्ट)",
                "1/2 कप कद्दूकस गाजर और बारीक बीन्स",
                "1 छोटा चम्मच राई, करी पत्ता, चुटकी भर बेकिंग सोडा"
            ),
            stepsEn = listOf(
                "Whisk oats flour, rava, curd, and water into a thick idli batter; rest 15 minutes.",
                "Temper mustard seeds and curry leaves, then fold into batter with grated veggies.",
                "Spoon into greased idli molds and steam for 12–14 minutes until fluffy.",
                "Serve warm with hot lentil sambar."
            ),
            stepsHi = listOf(
                "ओट्स आटा, सूजी, दही और पानी मिलाकर गाढ़ा घोल बनाएं और 15 मिनट रखें।",
                "राई व करी पत्ते का तड़का और कद्दूकस सब्ज़ियाँ घोल में मिलाएं।",
                "इडली साँचों में डालकर 12–14 मिनट भाप में पकाएं।",
                "गरमा-गरम सांबर के साथ परोसें।"
            ),
            highlightEn = "Oil-free steamed breakfast delivering soluble oat fiber and colorful vegetables.",
            highlightHi = "भाप में पका हुआ फाइबर और सब्ज़ियों से भरपूर हल्का नाश्ता।",
            allergens = listOf("Dairy", "Gluten", "Mustard")
        ),
        CuratedRecipe(
            id = "rec_palak_paneer",
            titleEn = "Light Home-Style Palak Paneer",
            titleHi = "हल्का घर जैसा पालक पनीर",
            cuisineEn = "North Indian",
            cuisineHi = "उत्तर भारतीय",
            mealTypeEn = "Lunch / Dinner",
            mealTypeHi = "लंच / डिनर",
            prepMinutes = 25,
            ingredientsEn = listOf(
                "250g fresh spinach leaves, washed",
                "150g fresh paneer cubes",
                "1 tomato, 1 small onion, 2 cloves garlic, 1/2 inch ginger",
                "1 tsp cumin, 1/2 tsp coriander powder, pinch of garam masala",
                "1 tsp ghee or oil, lemon juice"
            ),
            ingredientsHi = listOf(
                "250 ग्राम ताज़ा पालक, अच्छे से धुला हुआ",
                "150 ग्राम ताज़ा पनीर के टुकड़े",
                "1 टमाटर, 1 छोटा प्याज़, 2 कली लहसुन, 1/2 इंच अदरक",
                "1 छोटा चम्मच जीरा, 1/2 छोटा चम्मच धनिया पाउडर, चुटकी भर गरम मसाला",
                "1 छोटा चम्मच घी या तेल, नींबू का रस"
            ),
            stepsEn = listOf(
                "Blanch spinach for 2 minutes, cool in cold water, and blend into a bright green puree.",
                "Sauté cumin, ginger, garlic, onion, and tomato in 1 tsp oil until soft.",
                "Add spinach puree and spices, simmering gently for 5 minutes.",
                "Fold in paneer cubes, simmer 2 minutes, finish with lemon juice, and serve with roti."
            ),
            stepsHi = listOf(
                "पालक को 2 मिनट उबालकर ठंडे पानी में डालें और हरी प्यूरी पीस लें।",
                "1 चम्मच तेल में जीरा, अदरक, लहसुन, प्याज़ और टमाटर नरम होने तक भूनें।",
                "पालक प्यूरी और मसाले मिलाकर 5 मिनट धीमी आँच पर पकाएं।",
                "पनीर मिलाकर 2 मिनट पकाएं, नींबू रस डालें और रोटी के साथ परोसें।"
            ),
            highlightEn = "Creamy texture from pureed spinach without heavy cream — balanced protein and greens.",
            highlightHi = "बिना भारी क्रीम के पालक की स्वाभाविक मलाईदार ग्रेवी — प्रोटीन और हरी सब्ज़ी का संतुलन।",
            allergens = listOf("Dairy")
        ),
        CuratedRecipe(
            id = "rec_veg_khichdi",
            titleEn = "Comforting Moong & Millet Khichdi",
            titleHi = "पौष्टिक मूंग और बाजरा/चावल खिचड़ी",
            cuisineEn = "Pan-Indian",
            cuisineHi = "अखिल भारतीय",
            mealTypeEn = "Dinner",
            mealTypeHi = "रात का भोजन",
            prepMinutes = 25,
            ingredientsEn = listOf(
                "1/2 cup rice or foxtail millet",
                "1/2 cup yellow moong dal",
                "1 cup mixed diced veggies (lauki, carrot, peas)",
                "1/2 tsp turmeric, 1 tsp cumin seeds, pinch of hing",
                "3.5 cups water and fresh coriander"
            ),
            ingredientsHi = listOf(
                "1/2 कप चावल या कंगनी बाजरा",
                "1/2 कप पीली मूंग दाल",
                "1 कप कटी सब्ज़ियाँ (लौकी, गाजर, मटर)",
                "1/2 छोटा चम्मच हल्दी, 1 छोटा चम्मच जीरा, चुटकी भर हींग",
                "3.5 कप पानी और ताज़ा हरा धनिया"
            ),
            stepsEn = listOf(
                "Rinse grain and moong dal thoroughly and soak 15 minutes.",
                "In a pressure cooker, bloom cumin and hing in 1 tsp oil, then toss veggies and turmeric.",
                "Add grain, dal, salt, and water; pressure cook for 3 whistles until soft and comforting.",
                "Garnish with fresh coriander and pair with cucumber salad."
            ),
            stepsHi = listOf(
                "अनाज और मूंग दाल को अच्छे से धोकर 15 मिनट भिगो दें।",
                "कुकर में 1 चम्मच तेल में जीरा व हींग चटकाएं, फिर सब्ज़ियाँ और हल्दी भूनें।",
                "दाल, चावल, नमक और पानी डालकर 3 सीटी आने तक पकाएं।",
                "ताज़े धनिये से सजाएं और खीरे के सलाद के साथ परोसें।"
            ),
            highlightEn = "Gentle, soothing one-pot meal delivering complete amino acids and hydrating vegetables.",
            highlightHi = "सुपाच्य संपूर्ण भोजन जो अनाज, दाल और सब्ज़ियों का संतुलन देता है।",
            allergens = emptyList()
        ),
        CuratedRecipe(
            id = "rec_sprouts_bowl",
            titleEn = "Warm Lemon-Mint Sprouts Bowl",
            titleHi = "नींबू-पुदीना अंकुरित मूंग बाउल",
            cuisineEn = "Pan-Indian",
            cuisineHi = "अखिल भारतीय",
            mealTypeEn = "Snack",
            mealTypeHi = "शाम का नाश्ता",
            prepMinutes = 10,
            ingredientsEn = listOf(
                "1.5 cups sprouted green moong",
                "1/2 cup diced cucumber & tomato",
                "2 tbsp pomegranate seeds",
                "Fresh mint, coriander, roasted cumin powder, lemon juice"
            ),
            ingredientsHi = listOf(
                "1.5 कप अंकुरित हरी मूंग",
                "1/2 कप बारीक कटा खीरा और टमाटर",
                "2 बड़े चम्मच अनार के दाने",
                "ताज़ा पुदीना, धनिया, भुना जीरा पाउडर, नींबू का रस"
            ),
            stepsEn = listOf(
                "Steam sprouted moong for 3–4 minutes until tender-crisp.",
                "Toss with diced cucumber, tomato, pomegranate, and chopped herbs.",
                "Finish with roasted cumin powder, black salt, and fresh lemon juice."
            ),
            stepsHi = listOf(
                "अंकुरित मूंग को 3–4 मिनट हल्का भाप में पकाएं।",
                "खीरा, टमाटर, अनार और कटा पुदीना-धनिया मिलाएं।",
                "भुना जीरा, काला नमक और ताज़ा नींबू रस डालकर तुरंत परोसें।"
            ),
            highlightEn = "Refreshing plant-protein evening snack naturally free from common allergens.",
            highlightHi = "ताज़गी भरा वनस्पति-प्रोटीन स्नैक जो आम एलर्जी से मुक्त है।",
            allergens = emptyList()
        )
    )
}
