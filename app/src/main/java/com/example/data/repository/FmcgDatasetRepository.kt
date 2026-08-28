package com.example.data.repository

import com.example.data.model.FmcgItem

object FmcgDatasetRepository {

    val items: List<FmcgItem> = listOf(
        FmcgItem(1, "HIDE & SEEK®", "PARLE", "BISCUIT", "COOKIES", "REFINED WHEAT FLOUR (MAIDA), CHOCOLATE (23%), SUGAR, COCOA SOLIDS, COCOA BUTTER, DEXTROSE, SOY LECITHIN", 100.0, 479.0, 73.4, 5.9, 18.0, 9.4, 0.0, 32.5, 114.0, 30.0),
        FmcgItem(2, "Britannia Nutrichoice Digestive High-Fibre Biscuits", "BRITANNIA", "BISCUIT", "DIGESTIVE BISCUIT", "WHEAT FLOUR (ATTA) (65.5%), REFINED PALM OIL, SUGAR, WHEAT BRAN (2.6%), MALTODEXTRIN, MILK SOLIDS", 100.0, 483.0, 68.0, 9.3, 20.8, 10.3, 0.0, 12.7, 362.0, 20.0),
        FmcgItem(3, "Sunfeast Dark Fantasy Choco Fills, Original Filled Cookies", "SUNFEAST", "BISCUIT", "CHOCO FILLS", "SUGAR, REFINED PALMOLEIN, COCOA SOLIDS, MAIDA, BUTTER, MILK SOLIDS, IODIZED SALT", 100.0, 507.0, 61.1, 7.3, 27.3, 12.7, 0.1, 35.7, 181.5, 170.0),
        FmcgItem(4, "Sunfeast Baked Creations Rich Choco Chip Cookies", "SUNFEAST", "BISCUIT", "COOKIES", "MAIDA, DARK CHOCOLATE CHIPS (24.8%), BELGIUM DARK CHOCOLATE (0.1%), SUGAR, BUTTER", 20.0, 105.0, 12.6, 1.2, 5.5, 3.2, 0.03, 6.8, 35.1, 25.0),
        FmcgItem(5, "Sunfeast Dark Fantasy Bourbon, Classic Biscuit Made With Real Chocolate", "SUNFEAST", "BISCUIT", "CREAME", "Cocoa Solids (2.3%), Refined Wheat Flour (Maida), Sugar (32.3%), Refined Palm Oil", 108.0, 445.0, 77.4, 9.1, 11.0, 5.6, 0.07, 21.3, 292.4, 35.0),
        FmcgItem(6, "Britannia Good Day Cashew Cookies Family Pack", "BRITANNIA", "BISCUIT", "COOKIES", "Butter (0.6%), Cashew Nuts (4.5%), Refined Wheat Flour (Maida), Sugar, Palm Oil", 100.0, 512.0, 67.0, 7.0, 24.0, 11.0, 0.0, 22.0, 0.0, 25.0),
        FmcgItem(7, "The Baker's Dozen Zero Maida Coconut and Oats Biscuits Cookies", "THE BAKER'S DOZEN", "BISCUIT", "COOKIES", "Butter, Desiccated Coconut (16%), Oats (8%), Wholewheat Flour (Atta), Sugar", 100.0, 538.0, 56.0, 10.0, 30.0, 14.0, 0.0, 25.0, 160.0, 165.0),
        FmcgItem(8, "Britannia The Original Bourbon", "BRITANNIA", "BISCUIT", "CREAME", "Refined Wheat Flour, Sugar, Refined Palm Oil, Cocoa Solids, Milk Solids, Iodised Salt", 100.0, 493.5, 72.7, 5.0, 20.3, 10.1, 0.0, 38.3, 119.0, 25.0),
        FmcgItem(9, "Nutrisum Oats Cookies", "NUTRISUM", "BISCUIT", "COOKIES", "Oats Flour (25%), Wheat Flour (Atta) (25%), Cashew 5%, Almonds 2%, Pistachio 1%", 100.0, 516.9, 15.4, 8.2, 27.3, 11.8, 0.0, 5.0, 203.7, 95.0),
        FmcgItem(10, "Britannia Good Day Pista Badam", "BRITANNIA", "BISCUIT", "COOKIES", "Refined Wheat Flour (Maida), Sugar, Edible Vegetable Oil, Cashew, Almonds, Pista, Milk Solids, Butter", 100.0, 512.0, 67.0, 7.0, 24.0, 11.0, 0.0, 22.0, 0.0, 25.0),
        FmcgItem(11, "Britannia Treat Jimjam Cream Biscuits", "BRITANNIA", "BISCUIT", "CREAME", "Refined Wheat Flour (Maida), Sugar, Refined Palm Oil, Dextrose, Milk Solids, Fruit Products", 100.0, 483.0, 73.0, 5.0, 19.0, 9.5, 0.0, 33.5, 214.0, 25.0),
        FmcgItem(12, "UNIBIC Danish Coconut Cookies", "UNIBIC", "BISCUIT", "COOKIES", "Desiccated Coconut Powder (30%), Edible Vegetable Oil (Palm), Milk Solids, Refined Wheat Flour", 100.0, 532.0, 60.3, 6.5, 29.4, 6.04, 0.0, 34.7, 260.0, 165.0),
        FmcgItem(13, "Orion Choco Pie - Chocolate Coated Soft Biscuit", "ORION", "BISCUIT", "PIE", "Cocoa Mass, Cocoa Powder, Hydrolysed Pea Protein, Milk Solids, Wheat Flour, Sugar", 100.0, 437.2, 69.8, 3.8, 15.9, 10.8, 0.2, 40.0, 243.5, 170.0),
        FmcgItem(14, "Britannia Nutrichoice Oats Cookies Diabetic Friendly", "BRITANNIA", "BISCUIT", "COOKIES", "Almonds (2%), Wheat Flour (Atta) (53%), Rolled Oats (7%), Foxtail Millet Flour (1%)", 100.0, 464.0, 68.6, 9.4, 19.0, 8.5, 0.0, 2.1, 404.0, 70.0),
        FmcgItem(15, "Britannia Good Day Butter Cookies", "BRITANNIA", "BISCUIT", "BUTTER COOKIES", "Butter (2%), Edible Vegetable Oil (Palm), Iodised Salt, Invert Syrup, Milk Solids, Refined Wheat Flour", 100.0, 494.0, 67.0, 7.0, 22.0, 11.0, 0.0, 22.0, 0.0, 25.0),
        FmcgItem(65, "Parle-G Original Gluco Biscuits", "PARLE", "BISCUIT", "BISCUIT", "Refined Wheat Flour (Maida) (68%), Sugar, Refined Palm Oil, Invert Sugar Syrup, Milk Solids", 100.0, 454.0, 77.3, 6.3, 13.0, 6.0, 0.0, 25.5, 296.0, 30.0),
        FmcgItem(104, "Frooti Mango Fruit Juice", "FROOTI", "JUICE", "FRUIT BEVERAGE", "Water, Sugar, Mango Pulp (11.2%), Acidity Regulators INS 330, INS 331(iii)", 100.0, 62.9, 15.7, 0.0, 0.0, 0.0, 0.0, 15.6, 25.4, 20.0),
        FmcgItem(109, "Maaza Mango Fruit Juice", "MAAZA", "JUICE", "FRUIT BEVERAGE", "Water, Mango Pulp (19.5%), Sugar, Acidity Regulators INS 300, INS 331(iii)", 100.0, 63.0, 15.8, 0.0, 0.0, 0.0, 0.0, 14.9, 21.9, 42.0),
        FmcgItem(113, "Coca-Cola Zero Sugar Soft Drink", "COKE ZERO", "JUICE", "SODA", "Carbonated water, acidity regulators 338, acidity regulators 331(iii), sweeteners 955", 100.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 7.5, 160.0),
        FmcgItem(120, "Dabur Fruit Power Mixed Fruit Juice", "DABUR REAL", "JUICE", "FRUIT BEVERAGE", "Concentrated Mixed Fruit Juice (1.6%), Guava Pulp (1%), Mango Pulp (1%), Sugar, Water", 100.0, 49.0, 12.3, 0.0, 0.0, 0.0, 0.0, 12.3, 14.0, 100.0),
        FmcgItem(158, "Appy Fizz Apple Soft Drink", "APPY", "JUICE", "SODA", "Water, Sugar, Carbonating Agent (Ins 290), Acidity Regulators Ins 296, Apple Juice", 100.0, 51.8, 12.95, 0.0, 0.0, 0.0, 0.0, 12.9, 21.2, 40.0),
        FmcgItem(191, "Red Bull Energy Drink", "RED BULL", "JUICE", "SODA", "Water, Sucrose, Glucose, Acidulant (Citric Acid), Taurine (0.4%), Caffeine (0.03%)", 100.0, 45.0, 11.0, 0.0, 0.0, 0.0, 0.0, 11.0, 41.0, 165.0),
        FmcgItem(261, "Lay's American Cream & Onion Potato Chips", "LAY'S", "SNACKS", "POTATOCHIPS", "Potato, Edible Vegetable Oil, Seasoning (Sugar, Iodised Salt, Milk Solids, Cheese Powder)", 100.0, 537.0, 53.0, 6.7, 33.1, 12.5, 0.1, 3.4, 643.0, 20.0),
        FmcgItem(265, "Lay's India's Magic Masala Potato Chips", "LAY'S", "SNACKS", "POTATOCHIPS", "Potato, Edible Vegetable Oil, Seasoning (Spices and Condiments, Iodised Salt, Black Salt)", 100.0, 539.0, 53.4, 6.9, 33.1, 12.5, 0.1, 2.5, 826.0, 20.0),
        FmcgItem(313, "Pringles Potato Chips Original Flavour", "PRINGLES", "SNACKS", "CHIPS", "Corn Flour, Dried Potato, Edible Vegetable Oil (Palm Oil), Maltodextrin, Salt, Wheat Starch", 100.0, 523.0, 62.8, 5.0, 27.9, 14.0, 0.3, 0.4, 469.0, 190.0),
        FmcgItem(334, "Haldiram's Mixture", "HALDIRAMS", "SNACKS", "MIXTURE", "Split Pulse Bengal Gram (25%), Refined Palmolein Oil, Besan (10%), Peanuts (7%), Spices", 100.0, 533.0, 46.44, 16.03, 31.49, 13.22, 0.0, 0.0, 834.82, 88.0),
        FmcgItem(356, "Cadbury Dairy Milk Chocolate Bar", "CADBURY", "CHOCOLATE", "CHOCOLATE BAR", "Sugar, Milk Solids (23%), Cocoa Butter, Cocoa Solids, Emulsifiers (442, 476)", 100.0, 531.0, 60.4, 7.9, 29.0, 19.6, 0.1, 57.0, 129.0, 30.0),
        FmcgItem(357, "Ferrero Rocher", "FERRERO ROCHER", "CHOCOLATE", "MILK CHOCOLATE", "Milk Chocolate (30%), Hazelnuts (28.5%), Sugar, Palm Oil, Refined Wheat Flour", 100.0, 595.0, 44.4, 8.2, 42.7, 0.0, 0.0, 39.9, 0.0, 950.0),
        FmcgItem(372, "Snickers Peanut Filled CHOCOLATE BAR", "SNICKERS", "CHOCOLATE", "CHOCOLATE BAR", "Sugar, Milk Solids, Cocoa Butter, Cocoa Solids, Liquid Glucose, Peanuts, Iodized Salt", 100.0, 491.0, 57.43, 8.83, 25.1, 10.1, 0.1, 51.84, 222.0, 50.0),
        FmcgItem(635, "MAGGI 2-Minute Instant Noodles", "MAGGI", "INSTANT FOOD", "NOODLES", "Refined wheat flour (Maida), Palm oil, Iodized salt, Wheat gluten, Mixed Spices (26.2%)", 100.0, 384.0, 59.6, 8.2, 12.5, 8.2, 0.13, 1.8, 1000.0, 15.0),
        FmcgItem(732, "Kissan Fresh Tomato Ketchup", "KISSAN", "SAUCE", "KETCHUP", "Water, Tomato Paste (28%), Sugar, Iodised Salt, Acidity Regulator - E260, Spices", 100.0, 133.0, 31.0, 1.1, 0.4, 0.03, 0.0, 29.2, 948.0, 100.0),
        FmcgItem(751, "Nutella Hazelnut Spread with Cocoa", "NUTELLA", "SPREAD", "CHOCOLATESPREAD", "Sugar, Palm Oil, Hazelnuts (13%), Skimmed Milk Powder (8.7%), Low Fat Cocoa Powder (7.4%)", 100.0, 539.0, 57.5, 6.3, 30.9, 10.6, 0.1, 56.3, 0.0, 399.0),
        FmcgItem(809, "Amul Salted Butter", "AMUL", "DAIRY", "BUTTER", "Butter, iodized salt, natural colour (annatto)", 100.0, 724.0, 0.0, 1.0, 80.0, 48.0, 0.0, 0.0, 955.0, 305.0),
        FmcgItem(816, "Arun VANILLA CAKE Ice Cream Tub", "ARUN", "ICEREAMES", "ICECREAM", "Milk Solids, Refined Sugar, Water, Liquid Glucose, Emulsifiers (471, 477), Artificial Flavor", 100.0, 307.0, 34.2, 6.1, 16.2, 10.4, 0.0, 0.0, 0.0, 80.0)
    )

    fun findMatchingProduct(productName: String, brandName: String = ""): FmcgItem? {
        val query = "$brandName $productName".lowercase()
        return items.firstOrNull { item ->
            val nameLower = item.itemName.lowercase()
            val brandLower = item.brandName.lowercase()
            query.contains(brandLower) && (query.contains(nameLower) || nameLower.contains(productName.lowercase().take(5)))
        } ?: items.firstOrNull { item ->
            val nameLower = item.itemName.lowercase()
            productName.lowercase().split(" ").any { word -> word.length > 3 && nameLower.contains(word) }
        }
    }
}
