package com.example.data.model

object CountryData {
    val countries: List<Country> = listOf(
        // === EASY DIFFICULTY ===
        Country(
            code = "JP",
            name = "Japan",
            capital = "Tokyo",
            population = "124 Million",
            continent = "Asia",
            currency = "Japanese Yen (¥)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.JAPAN_STYLE,
            colorHexes = listOf("#FFFFFF", "#BC002D"),
            emoji = "🇯🇵",
            trivia = "Known as the 'Land of the Rising Sun', Japan has the world's highest proportion of elderly citizens and is made up of over 6,800 islands."
        ),
        Country(
            code = "US",
            name = "United States of America",
            capital = "Washington D.C.",
            population = "333 Million",
            continent = "Americas",
            currency = "US Dollar ($)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.USA_STYLE,
            colorHexes = listOf("#0A3161", "#B31942", "#FFFFFF"),
            emoji = "🇺🇸",
            trivia = "The flag has 50 stars representing the 50 states and 13 stripes representing the original thirteen British colonies that declared independence."
        ),
        Country(
            code = "CA",
            name = "Canada",
            capital = "Ottawa",
            population = "38 Million",
            continent = "Americas",
            currency = "Canadian Dollar ($)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.CANADA_STYLE,
            colorHexes = listOf("#FF0000", "#FFFFFF"),
            emoji = "🇨🇦",
            trivia = "Canada contains over 60% of the world's lakes. Its national flag features the iconic 11-pointed maple leaf, adopted in 1965."
        ),
        Country(
            code = "BR",
            name = "Brazil",
            capital = "Brasília",
            population = "214 Million",
            continent = "Americas",
            currency = "Brazilian Real (R$)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.BRAZIL_STYLE,
            colorHexes = listOf("#009B3A", "#FEDF00", "#002776", "#FFFFFF"),
            emoji = "🇧🇷",
            trivia = "Brazil is the largest country in South America and covers nearly half of the continent. The blue sphere on its flag represents the night sky over Rio de Janeiro on Nov 15, 1889."
        ),
        Country(
            code = "FR",
            name = "France",
            capital = "Paris",
            population = "67 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.VERTICAL_STRIPES,
            colorHexes = listOf("#0050A4", "#FFFFFF", "#EF4135"),
            emoji = "🇫🇷",
            trivia = "France is the most visited country in the world. The French Tricolor was adopted during the French Revolution, combining the colors of Paris (blue & red) with the royal white."
        ),
        Country(
            code = "DE",
            name = "Germany",
            capital = "Berlin",
            population = "83 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.HORIZONTAL_STRIPES,
            colorHexes = listOf("#000000", "#FF0000", "#FFCC00"),
            emoji = "🇩🇪",
            trivia = "Germany is Europe's largest economy. The black, red, and gold flag colors originate from the uniforms of the Lützow Free Corps in the early 19th century."
        ),
        Country(
            code = "IT",
            name = "Italy",
            capital = "Rome",
            population = "59 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.VERTICAL_STRIPES,
            colorHexes = listOf("#009246", "#F1F2F1", "#CE2B37"),
            emoji = "🇮🇹",
            trivia = "Italy has three active volcanoes: Etna, Stromboli, and Vesuvius. Its flag is inspired by the French Tricolor, replacing blue with green (representing hope or the Italian landscape)."
        ),
        Country(
            code = "GB",
            name = "United Kingdom",
            capital = "London",
            population = "67 Million",
            continent = "Europe",
            currency = "British Pound (£)",
            difficulty = Difficulty.EASY,
            flagStyle = FlagStyle.UK_STYLE,
            colorHexes = listOf("#00247D", "#FFFFFF", "#CF142B"),
            emoji = "🇬🇧",
            trivia = "The 'Union Jack' combines the crosses of three patron saints: Saint George (England), Saint Andrew (Scotland), and Saint Patrick (Ireland)."
        ),

        // === MEDIUM DIFFICULTY ===
        Country(
            code = "HR",
            name = "Croatia",
            capital = "Zagreb",
            population = "4 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.COMPLEX_STAR, // Modified to draw red/white shield on horizontal stripes
            colorHexes = listOf("#FF0000", "#FFFFFF", "#171796"),
            emoji = "🇭🇷",
            trivia = "Croatia is the homeland of the necktie (cravat). Its flag features red, white, and blue horizontal stripes with the coat of arms topped by five regional shields."
        ),
        Country(
            code = "SK",
            name = "Slovakia",
            capital = "Bratislava",
            population = "5.4 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.COMPLEX_STAR, // Red/white/blue with crest on hoist
            colorHexes = listOf("#FFFFFF", "#0B3C98", "#D00C27"),
            emoji = "🇸🇰",
            trivia = "Slovakia has the world's highest number of castles and chateaux per capita. The flag features a double cross standing on three peaks represent the Alps/Tatra mountains."
        ),
        Country(
            code = "EC",
            name = "Ecuador",
            capital = "Quito",
            population = "18 Million",
            continent = "Americas",
            currency = "US Dollar ($)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.HORIZONTAL_STRIPES, // Wide yellow, then blue, red
            colorHexes = listOf("#FFCC00", "#00247D", "#CF142B"),
            emoji = "🇪🇨",
            trivia = "Named after the Equator, which runs directly through the country. Mt. Chimborazo's peak is the closest point on Earth to the moon due to the equatorial bulge."
        ),
        Country(
            code = "LT",
            name = "Lithuania",
            capital = "Vilnius",
            population = "2.8 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.HORIZONTAL_STRIPES,
            colorHexes = listOf("#FDB913", "#006A44", "#C1272D"),
            emoji = "🇱🇹",
            trivia = "Lithuanian is one of the oldest living Indo-European languages. The flag colors represent golden sun/fields (yellow), forests/nature (green), and blood/courage (red)."
        ),
        Country(
            code = "GR",
            name = "Greece",
            capital = "Athens",
            population = "10.4 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.CROSS_STYLE, // Nine stripes + light blue cross
            colorHexes = listOf("#0D5EAF", "#FFFFFF"),
            emoji = "🇬🇷",
            trivia = "Greece's 9 stripes correspond to the 9 syllables of its national motto: 'Eleftheria i thanatos' (Freedom or Death)."
        ),
        Country(
            code = "ZA",
            name = "South Africa",
            capital = "Pretoria",
            population = "60 Million",
            continent = "Africa",
            currency = "South African Rand (R)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.SOUTH_AFRICA_STYLE,
            colorHexes = listOf("#E23C34", "#0D2A54", "#1C743E", "#FFFFFF", "#000000", "#EAA41D"),
            emoji = "🇿🇦",
            trivia = "Known as the 'Rainbow Nation' with 11 official languages. Its unique flag was adopted in 1994, symbolizing unity and progress after apartheid."
        ),
        Country(
            code = "IN",
            name = "India",
            capital = "New Delhi",
            population = "1.4 Billion",
            continent = "Asia",
            currency = "Indian Rupee (₹)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.COMPLEX_STAR, // Tri-color with Ashoka Chakra circle
            colorHexes = listOf("#FF9933", "#FFFFFF", "#138808", "#000080"),
            emoji = "🇮🇳",
            trivia = "India is the world's most populous democracy. The central wheel (Ashoka Chakra) has 24 spokes representing 24 hours of progression and duty."
        ),
        Country(
            code = "AU",
            name = "Australia",
            capital = "Canberra",
            population = "26 Million",
            continent = "Oceania",
            currency = "Australian Dollar ($)",
            difficulty = Difficulty.MEDIUM,
            flagStyle = FlagStyle.UK_STYLE, // Base dark navy, Union Jack, and Southern Cross stars
            colorHexes = listOf("#000033", "#FFFFFF", "#E5002D"),
            emoji = "🇦🇺",
            trivia = "Australia is home to the world's largest living structure, the Great Barrier Reef, and unique marsupials. The Southern Cross stars symbolize its Southern Hemisphere position."
        ),

        // === HARD DIFFICULTY (SIMILAR DESIGNS) ===
        Country(
            code = "TD",
            name = "Chad",
            capital = "N'Djamena",
            population = "17 Million",
            continent = "Africa",
            currency = "Central African CFA franc (FCFA)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.VERTICAL_STRIPES,
            colorHexes = listOf("#00205B", "#F9D616", "#C8102E"),
            emoji = "🇹🇩",
            trivia = "Nearly identical to Romania's flag. Chad's blue stripe represents sky and hope; yellow represents the desert and sun; red represents blood and sacrifice."
        ),
        Country(
            code = "RO",
            name = "Romania",
            capital = "Bucharest",
            population = "19 Million",
            continent = "Europe",
            currency = "Romanian Leu (lei)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.VERTICAL_STRIPES,
            colorHexes = listOf("#002B7F", "#FCD116", "#CE1126"),
            emoji = "🇷🇴",
            trivia = "Its flag is almost identical to Chad's. To differentiate, Romania's blue is slightly lighter. Romania is home to Dracula's legendary castle in Transylvania."
        ),
        Country(
            code = "ML",
            name = "Mali",
            capital = "Bamako",
            population = "21 Million",
            continent = "Africa",
            currency = "West African CFA franc (CFA)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.VERTICAL_STRIPES,
            colorHexes = listOf("#14B53A", "#FCD116", "#CE1126"),
            emoji = "🇲🇱",
            trivia = "Mali's green, yellow, and red vertical stripes represent agricultural fertility, mineral wealth, and the blood shed for independence. Very similar to Guinea."
        ),
        Country(
            code = "GN",
            name = "Guinea",
            capital = "Conakry",
            population = "13.5 Million",
            continent = "Africa",
            currency = "Guinean Franc (FG)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.VERTICAL_STRIPES,
            colorHexes = listOf("#CE1126", "#FCD116", "#14B53A"),
            emoji = "🇬🇳",
            trivia = "Shares Mali's colors but in reversed order (red, yellow, green). Guinea is the world's second-largest producer of bauxite (aluminum ore)."
        ),
        Country(
            code = "ID",
            name = "Indonesia",
            capital = "Jakarta",
            population = "273 Million",
            continent = "Asia",
            currency = "Indonesian Rupiah (Rp)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.HORIZONTAL_STRIPES, // Red & white
            colorHexes = listOf("#FF0000", "#FFFFFF"),
            emoji = "🇮🇩",
            trivia = "Vectored horizontal red and white bands. It is identical in design to Monaco's flag but has a wider aspect ratio. Indonesia consists of over 17,000 islands."
        ),
        Country(
            code = "MC",
            name = "Monaco",
            capital = "Monaco",
            population = "39 Thousand",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.HORIZONTAL_STRIPES, // Red & white
            colorHexes = listOf("#E60000", "#FFFFFF"),
            emoji = "🇲🇨",
            trivia = "Monaco is the world's second-smallest country. Its flag is visually identical to Indonesia's but has a smaller, boxier aspect ratio (4:5 vs 2:3)."
        ),
        Country(
            code = "PL",
            name = "Poland",
            capital = "Warsaw",
            population = "38 Million",
            continent = "Europe",
            currency = "Polish Zloty (zł)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.HORIZONTAL_STRIPES, // White & red (inverse of ID/MC)
            colorHexes = listOf("#FFFFFF", "#DC143C"),
            emoji = "🇵🇱",
            trivia = "The flag features horizontal bands of white and red - identical to Monaco and Indonesia but upside down. Poland has the world's largest castle by land area (Malbork)."
        ),
        Country(
            code = "IE",
            name = "Ireland",
            capital = "Dublin",
            population = "5 Million",
            continent = "Europe",
            currency = "Euro (€)",
            difficulty = Difficulty.HARD,
            flagStyle = FlagStyle.VERTICAL_STRIPES,
            colorHexes = listOf("#169B62", "#FFFFFF", "#FF883E"),
            emoji = "🇮🇪",
            trivia = "Green represents Irish Catholics, orange represents minority Protestants, and white represents hope for a lasting peace between them. Easily confused with Côte d'Ivoire."
        ),

        // === EXPERT DIFFICULTY (TERRITORIES & RARE DESIGNS) ===
        Country(
            code = "KI",
            name = "Kiribati",
            capital = "South Tarawa",
            population = "119 Thousand",
            continent = "Oceania",
            currency = "Kiribati Dollar ($)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.DIAGONAL_STRIPES, // Styled wavy blue/white stripes with gold bird and sun
            colorHexes = listOf("#CE1126", "#FFFFFF", "#00247D", "#FCD116"),
            emoji = "🇰🇮",
            trivia = "Kiribati is the only country in the world to fall into all four hemispheres. Its unique flag depicts a golden frigatebird flying over a rising sun and ocean waves."
        ),
        Country(
            code = "TV",
            name = "Tuvalu",
            capital = "Funafuti",
            population = "11 Thousand",
            continent = "Oceania",
            currency = "Tuvaluan Dollar ($)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.COMPLEX_STAR, // Light blue, Union Jack, and unique scattered stars
            colorHexes = listOf("#4AAED5", "#FFFFFF", "#C8102E", "#FCD116"),
            emoji = "🇹🇻",
            trivia = "One of the most low-lying nations; the rising sea level threatens its existence. The 9 stars represent the country's 9 coral islands."
        ),
        Country(
            code = "KM",
            name = "Comoros",
            capital = "Moroni",
            population = "800 Thousand",
            continent = "Africa",
            currency = "Comorian Franc (CF)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.HORIZONTAL_STRIPES, // 4 horizontal stripes + green hoist triangle with crescent/stars
            colorHexes = "#FFD100,#FFFFFF,#CE1126,#002B7F,#3A753B".split(","),
            emoji = "🇰🇲",
            trivia = "The flag has yellow (Mohéli), white (Mayotte), red (Anjouan), blue (Grande Comore) stripes, and a green triangle representing Islam, holding a white crescent and four stars."
        ),
        Country(
            code = "VU",
            name = "Vanuatu",
            capital = "Port Vila",
            population = "300 Thousand",
            continent = "Oceania",
            currency = "Vanuatu Vatu (VT)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.SOUTH_AFRICA_STYLE, // Black Y-shape outlined in gold dividing red, green
            colorHexes = listOf("#D21034", "#009543", "#000000", "#FDCE12"),
            emoji = "🇻🇺",
            trivia = "Known for active volcanoes and the birthplace of land-diving (bungee jumping precursor). The boars tusk and cycad leaves are depicted in the hoist emblem."
        ),
        Country(
            code = "SC",
            name = "Seychelles",
            capital = "Victoria",
            population = "98 Thousand",
            continent = "Africa",
            currency = "Seychellois Rupee (SR)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.DIAGONAL_STRIPES, // Five radiating obliques
            colorHexes = "#003F87,#FCD116,#D11919,#FFFFFF,#007A3D".split(","),
            emoji = "🇸🇨",
            trivia = "Features five rays radiating from the bottom-left corner, symbolizing a dynamic new country moving into the future. Seychelles is the least populous sovereign African nation."
        ),
        Country(
            code = "BT",
            name = "Bhutan",
            capital = "Thimphu",
            population = "770 Thousand",
            continent = "Asia",
            currency = "Bhutanese Ngultrum (Nu.)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.DIAGONAL_STRIPES, // Yellow & orange divided diagonally with a white dragon
            colorHexes = listOf("#FFD100", "#FF4E00", "#FFFFFF"),
            emoji = "🇧🇹",
            trivia = "Bhutan is famous for measuring Gross National Happiness rather than GDP, and is uniquely a carbon-negative nation. The flag dragon represents the Thunder Dragon (Druk)."
        ),
        Country(
            code = "DM",
            name = "Dominica",
            capital = "Roseau",
            population = "72 Thousand",
            continent = "Americas",
            currency = "Eastern Caribbean Dollar ($)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.COMPLEX_STAR, // Green base, tri-color cross, purple parrot in central red circle!
            colorHexes = "#006B3F,#FFD100,#000000,#FFFFFF,#E11B22,#4E1C61".split(","),
            emoji = "🇩🇲",
            trivia = "One of only two national flags to feature purple (representing the Imperial Amazon parrot on the crest). Known as the 'Nature Isle of the Caribbean'."
        ),
        Country(
            code = "SR",
            name = "Suriname",
            capital = "Paramaribo",
            population = "590 Thousand",
            continent = "Americas",
            currency = "Surinamese Dollar ($)",
            difficulty = Difficulty.EXPERT,
            flagStyle = FlagStyle.COMPLEX_STAR, // Green, white, red horizontal with centered gold star
            colorHexes = listOf("#007B3A", "#FFFFFF", "#D21034", "#FFD100"),
            emoji = "🇸🇷",
            trivia = "Suriname is the smallest sovereign state in South America and is covered in 93% tropical rainforest. The large gold star represents the unity of all ethnic groups."
        )
    )
}
