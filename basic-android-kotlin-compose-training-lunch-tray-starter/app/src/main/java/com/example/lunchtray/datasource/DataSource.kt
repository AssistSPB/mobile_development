/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.lunchtray.datasource

import com.example.lunchtray.model.MenuItem.AccompanimentItem
import com.example.lunchtray.model.MenuItem.EntreeItem
import com.example.lunchtray.model.MenuItem.SideDishItem

/**
 * Map of available menu items to be displayed in the menu fragments.
 */
object DataSource {

    val entreeMenuItems = listOf(
        EntreeItem(
            name = "Цветная капуста",
            description = "Целая цветная капуста, замаринованная, запечённая и обжаренная во фритюре",
            price = 7.00,
        ),
        EntreeItem(
            name = "Трёхбобовое чили",
            description = "Чёрные, красные и почковидные бобы, долго томлённые с луком",
            price = 4.00,
        ),
        EntreeItem(
            name = "Паста с грибами",
            description = "Пенне с грибами, базиликом и сливовидными томатами в чесночном " +
                    "оливковом масле",
            price = 5.50,
        ),
        EntreeItem(
            name = "Острая сковорода с бобами",
            description = "Сезонные овощи, чёрные бобы, фирменная смесь специй, авокадо " +
                    "и маринованный лук",
            price = 5.50,
        )
    )

    val sideDishMenuItems = listOf(
        SideDishItem(
            name = "Летний салат",
            description = "Томаты, сливочный салат, персики, авокадо и бальзамическая заправка",
            price = 2.50,
        ),
        SideDishItem(
            name = "Суп из тыквы",
            description = "Запечённая тыква, запечённый перец и чили-масло",
            price = 3.00,
        ),
        SideDishItem(
            name = "Острый картофель",
            description = "Молодой картофель, запечённый и обжаренный с фирменными специями",
            price = 2.00,
        ),
        SideDishItem(
            name = "Кокосовый рис",
            description = "Рис, кокосовое молоко, лайм и сахар",
            price = 1.50,
        )
    )

    val accompanimentMenuItems = listOf(
        AccompanimentItem(
            name = "Булочка к обеду",
            description = "Свежая булочка собственной выпечки",
            price = 0.50,
        ),
        AccompanimentItem(
            name = "Ягодная смесь",
            description = "Клубника, голубика, малина и черника",
            price = 1.00,
        ),
        AccompanimentItem(
            name = "Маринованные овощи",
            description = "Домашние маринованные огурцы и морковь",
            price = 0.50,
        )
    )
}
