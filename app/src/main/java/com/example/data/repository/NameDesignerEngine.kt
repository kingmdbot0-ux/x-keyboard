package com.example.data.repository

import com.example.data.repository.FontRepository

data class GeneratedDesign(
    val id: String,
    val styledText: String,
    val styleTitle: String,
    val category: String
)

object NameDesignerEngine {

    // Rare encoded characters mapping from Mr X's authentic sequence specifications
    val encodedUpperMap: Map<Char, String> = mapOf(
        'A' to "𝚨", 'B' to "𝛃", 'C' to "ɕ", 'D' to "𝛛", 'E' to "𝛆",
        'F' to "ƒ⃪", 'G' to "Ᏻ̔̎", 'H' to "ⱶ֟ؖ", 'I' to "𝝸⃪", 'J' to "ʆ֟፝",
        'K' to "꧊༨", 'L' to "ɭ", 'M' to "𝚳", 'N' to "𝚴", 'O' to "σ֟",
        'P' to "թ", 'Q' to "զ", 'R' to "ɼ֟፝", 'S' to "Ꮥ", 'T' to "𝚻",
        'U' to "𝛖", 'V' to "ѵ֟፝", 'W' to "ω", 'X' to "✗", 'Y' to "𝚼", 'Z' to "ʑ፝֟"
    )

    val encodedLowerMap: Map<Char, String> = mapOf(
        'a' to "𝛂", 'b' to "𝛃", 'c' to "ɕ", 'd' to "𝛛", 'e' to "𝛆",
        'f' to "ƒ⃪", 'g' to "ɠ", 'h' to "ⱶ֟ؖ꧊", 'i' to "𝝸⃪", 'j' to "ʆ֟፝",
        'k' to "꧊༨", 'l' to "ɭ", 'm' to "ϻ֟፝", 'n' to "η", 'o' to "σ֟",
        'p' to "թ", 'q' to "զ", 'r' to "ɼ֟፝", 's' to "ʂ֟፝", 't' to "ʈ",
        'u' to "ʊ", 'v' to "𝛎", 'w' to "ω", 'x' to "✗", 'y' to "ɣ", 'z' to "ʑ፝֟"
    )

    // Alternative encoded symbols from Mr X's newest sequences
    val altEncodedMap: Map<Char, String> = mapOf(
        'A' to "꘍", 'B' to "ᛧ", 'C' to "᭔", 'D' to "᎔", 'E' to "૰",
        'F' to "𖣃̵", 'G' to "𑀘", 'H' to "᎙", 'I' to "ı", 'J' to "𝁛݇",
        'K' to "𖾘", 'L' to "᎑", 'M' to "𖾝", 'N' to "𖾖", 'O' to "𖾗",
        'P' to "𞅄", 'Q' to "𖾕", 'R' to "ꧏ̴", 'S' to "ᘥ", 'T' to "𖾓",
        'U' to "𖾜", 'V' to "𖾔", 'W' to "ᚗ", 'X' to "𖾛", 'Y' to "𖾟", 'Z' to "𝀎"
    )

    fun toSmallEncoded(text: String, useAlt: Boolean = false): String {
        val sb = StringBuilder()
        for (ch in text) {
            val upperCh = ch.uppercaseChar()
            if (useAlt && altEncodedMap.containsKey(upperCh)) {
                sb.append(altEncodedMap[upperCh])
            } else if (ch in 'A'..'Z') {
                sb.append(encodedUpperMap[ch] ?: ch.toString())
            } else if (ch in 'a'..'z') {
                sb.append(encodedLowerMap[ch] ?: ch.toString())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Primary generator creating hundreds of distinctive, valid stylish designs.
     */
    fun generateAllDesigns(rawInput: String): List<GeneratedDesign> {
        val input = rawInput.trim().ifBlank { "Mr X" }
        val results = ArrayList<GeneratedDesign>(300)
        var idCounter = 1

        fun add(styled: String, title: String, cat: String) {
            results.add(GeneratedDesign("des_${idCounter++}", styled, title, cat))
        }

        // 1. UNICODE NAME GENERATOR (Pure Letter Transformations)
        val unicodeStyleIds = listOf(
            "bold_serif" to "Bold Serif 💗",
            "bold_sans" to "Bold Sans",
            "italic_serif" to "Italic Serif",
            "bold_italic" to "Bold Italic",
            "bold_script" to "Bold Calligraphy",
            "cursive_script" to "Flowing Script",
            "bold_gothic" to "Royal Gothic",
            "gothic_fraktur" to "Gothic Fraktur",
            "double_struck" to "Mathematical Double",
            "small_caps" to "Small Capitals",
            "circled" to "Circled Lettering",
            "squared_dark" to "Inverted Squared",
            "vaporwave" to "Vaporwave Aesthetic",
            "bubble_filled" to "Bubble Black",
            "monospace" to "Retro Monospace",
            "superscript" to "Tiny High Script"
        )

        for ((styleId, name) in unicodeStyleIds) {
            val transformed = FontRepository.transformText(input, styleId)
            add(transformed, name, "Unicode Designs")
        }

        // Combining mark Unicode variations
        add(applyCombining(input, "̸"), "Slash Strikethrough", "Unicode Designs")
        add(applyCombining(input, "̲"), "Underline Accent", "Unicode Designs")
        add(applyCombining(input, "̅"), "Overline Accent", "Unicode Designs")
        add(applyCombining(input, "̇"), "Dotted Lettering", "Unicode Designs")
        add(applyCombining(input, "̶"), "Cross Strike", "Unicode Designs")
        add(applyCombining(input, "̴"), "Tilde Wave Mark", "Unicode Designs")

        // 2. EXCLUSIVE SMALL ENCODED DESIGNER
        val encStandard = toSmallEncoded(input, useAlt = false)
        val encAlt = toSmallEncoded(input, useAlt = true)

        add(encStandard, "Exclusive Small Encoded A–Z 💗", "Small Encoded")
        add(encAlt, "Rare Cuneiform-Encoded", "Small Encoded")
        add("𓆩💀𓆪᭔ $encStandard 𐫶", "Mr X Dark Skull Sequence", "Small Encoded")
        add("⌯ ָ࣪ ꢜ $encStandard ᎔ᛧ", "Aesthetic Glyph Cluster", "Small Encoded")
        add("𝆬ı᎔ $encStandard ට̸𖾝", "Ancient Rune Encoded", "Small Encoded")
        add("𝐃૰᎔՛ $encStandard 𝁛݇᮰", "Royal Seal Encoded", "Small Encoded")
        add("𓆩»ً»ً𓆪 $encStandard 𓆩«»𓆪", "Mr X Wing Encoded", "Small Encoded")
        add("—𝆺𝅥𝆬𓍢ִ໋⋆. $encStandard .⋆", "Aesthetic Star Encoded", "Small Encoded")
        add("𝚳𖾝 $encStandard ֟፝⃕⃔꘍", "Phonetic Grapheme Style", "Small Encoded")
        add("し૰ࣷ $encStandard ℘𖾔", "Japanese Script Encoded", "Small Encoded")
        add("𖣃̵૰ $encStandard ᛧ𓏲🌷", "Flower Kasheeda Encoded", "Small Encoded")
        add("𞅄 $encStandard ꘍᎔꘍", "Medefaidrin Matrix", "Small Encoded")

        // 3. DECORATIVE & HEARTS / FLOWERS
        val bSerif = FontRepository.transformText(input, "bold_serif")
        val sCaps = FontRepository.transformText(input, "small_caps")
        val bScript = FontRepository.transformText(input, "bold_script")
        val bGoth = FontRepository.transformText(input, "bold_gothic")
        val circ = FontRepository.transformText(input, "circled")

        add("𓆩♡𓆪 $bSerif 𓆩♡𓆪", "Angelic Heart Frame", "Hearts & Flowers")
        add("ᥫ᭡ $bScript ᥫ᭡", "Romantic Curving Love", "Hearts & Flowers")
        add("༺♡༻ $sCaps ༺♡༻", "Royal Heart Crest", "Hearts & Flowers")
        add("『♡』 $bSerif 『♡』", "Cute Japanese Heart", "Hearts & Flowers")
        add("˚₊‧꒰ა ♡ $input ♡ ໒꒱‧₊˚", "Angel Wings Cloud", "Hearts & Flowers")
        add("𓆩❤︎𓆪 $bGoth 𓆩❤︎𓆪", "Dark Romance Heart", "Hearts & Flowers")
        add("ﮩ٨ـﮩﮩ٨ـ♡ﮩ٨ـﮩﮩ٨ـ $sCaps", "Heartbeat Pulse Wave", "Hearts & Flowers")
        add("₊˚⊹♡ $bScript ♡⊹˚₊", "Sparkling Love Melody", "Hearts & Flowers")
        add("ᰔᩚ $bSerif ᰔᩚ", "Minimalist Korean Heart", "Hearts & Flowers")
        add("ᡣ𐭩 $sCaps ᡣ𐭩", "Aesthetic Bow Ribbon", "Hearts & Flowers")
        add("𐙚 $bScript 𐙚", "Cute Coquette Ribbon", "Hearts & Flowers")
        add("ᥫ᭡🌷 $bSerif 🌷ᥫ᭡", "Tulip Garden Love", "Hearts & Flowers")
        add("𓂃🌻 $sCaps 🌻𓂃", "Sunflower Gentle Breeze", "Hearts & Flowers")
        add("𓍢ִ໋🌷͙֒ $bScript 𓍢ִ໋🌷͙֒", "Spring Flower Bouquet", "Hearts & Flowers")
        add("✿*:･ﾟ $input ﾟ･:*✿", "Cherry Blossom Aura", "Hearts & Flowers")
        add("˚ ༘♡ ⋆｡˚ ❀ $sCaps ❀ ˚｡⋆ ♡ ༘˚", "Floral Aesthetic Tale", "Hearts & Flowers")
        add("꒰ঌ💗໒꒱ $bSerif ꒰ঌ💗໒꒱", "Glowing Pink Halo", "Hearts & Flowers")
        add("୨୧ $bScript ୨୧", "Silky French Ribbon", "Hearts & Flowers")
        add("⋆˚࿔💌 $sCaps 💌࿔˚⋆", "Love Letter Secret", "Hearts & Flowers")
        add("୨୧🫶🏻 $bSerif 🫶🏻୨୧", "Warm Heart Embrace", "Hearts & Flowers")

        // 4. GAMING, CYBER & SOCIAL MEDIA BIOS
        add("亗 ＭＲ Ｘ • $input 亗", "Sultan Emperor Pro", "Gaming & Bio")
        add("꧁༺ $input ༻꧂", "King Phoenix Wings", "Gaming & Bio")
        add("★彡[$bSerif]彡★", "Dark Katana Star", "Gaming & Bio")
        add("⚡️$bGoth • $input⚡️", "Venom Cyberstrike", "Gaming & Bio")
        add("👑 QUEEN / KING • $sCaps 👑", "Imperial Monarch Crown", "Gaming & Bio")
        add("𓊈𒆜 $bSerif 𒆜𓊉", "Grand Champion Badge", "Gaming & Bio")
        add("༒☬ $bGoth ☬༒", "Mythic Warrior Clan", "Gaming & Bio")
        add("么 $input 么", "Ninja Clan Signature", "Gaming & Bio")
        add("乡 $bSerif 乡", "Samurai Shadow Legend", "Gaming & Bio")
        add("×͜× $sCaps", "Smile Killer Demon", "Gaming & Bio")
        add("ɪ ᴀᴍ • $sCaps ⚡️", "Instagram Verified Bio", "Gaming & Bio")
        add("✦ 𝑾𝒆𝒍𝒄𝒐𝒎𝒆 𝒕𝒐 $bScript'𝒔 𝒘𝒐𝒓𝒍𝒅 ✨\n📍 Exploring Life\n🖤 $input\n📩 DM for Collabs", "Complete Instagram Bio", "Gaming & Bio")
        add("• $bSerif •\nType Without Limits\n𓆩 𝕏 𓆪", "TikTok Creator Bio", "Gaming & Bio")
        add("⚡️𓆩 𝕏 𓆪 $input 𓆩 𝕏 𓆪⚡️", "Official X-KEYBOARD Gamer", "Gaming & Bio")

        // 5. STARS & COSMIC SYMBOLS
        add("ᯓ★ $bSerif ★ᯓ", "Shooting Star Speed", "Decorative")
        add("⋆˚࿔ $bScript ࿔˚⋆", "Milky Way Galaxy", "Decorative")
        add("⋆˚꩜｡ $input ｡꩜˚⋆", "Cosmic Stardust Nebula", "Decorative")
        add("✧･ﾟ $sCaps ﾟ･✧", "Fairy Stardust Gleam", "Decorative")
        add("ִ ࣪𖤐 $bGoth ִ ࣪𖤐", "Gothic Star Emblem", "Decorative")
        add("˗ˏˋ ★ $input ★ ˎˊ˗", "Shining Spotlight Star", "Decorative")
        add("⋆｡ﾟ☁︎｡⋆ $bSerif ⋆｡ﾟ☾ ﾟ｡⋆", "Dreamy Moonlight Clouds", "Decorative")
        add("𓆩✧𓆪 $sCaps 𓆩✧𓆪", "Radiant Star Wings", "Decorative")
        add("✦•······················•✦\n   $bSerif\n✦•······················•✦", "Star Border Frame", "Decorative")
        add("•┈┈┈┈┈┈┈┈┈୨୧┈┈┈┈┈┈┈┈┈•\n   $sCaps\n•┈┈┈┈┈┈┈┈┈୨୧┈┈┈┈┈┈┈┈┈•", "Aesthetic Ribbon Separator", "Decorative")
        add("─── ⋆⋅☆⋅⋆ ───\n   $bScript\n─── ⋆⋅☆⋅⋆ ───", "Constellation Banner", "Decorative")

        // 6. MR X ORIGINAL SEQUENCES & ARABIC/URDU KASHEEDA
        add("ـْؔـْؔؔـ $input ـْؔؔـْؔ", "Classic Urdu Kasheeda", "Mr X Originals")
        add("ــ֟፝ــ $bSerif ــ֟፝ــ", "High Kasheeda Crown", "Mr X Originals")
        add("ــٰٰ۬ـ $sCaps ـٰ۬ـٖـ", "Ornate Calligraphic Marks", "Mr X Originals")
        add("ــّْــ $input ــّْــ", "Tashdeed Linear Balance", "Mr X Originals")
        add("𓆩֓⤹$input⤸֓𓆪", "Mr X Angelic Sequence", "Mr X Originals")
        add("—𝆺𝅥𝆬𓍢ִ໋⋆. $sCaps", "Mr X Minimalist Tale", "Mr X Originals")
        add("⎯꯭𝆭ⱶ֟ؖ $input ⟶ »ً⸙", "Mr X Ancient Symbol Banner", "Mr X Originals")
        add("𓆩💀𓆪 $input 𓆩💀𓆪", "Mr X Skull Signature", "Mr X Originals")
        add("𐙚 $input ᥫ᭡", "Mr X Signature Duet", "Mr X Originals")
        add("👑 𓆩 𝕏 𓆪 $bSerif 𓆩 𝕏 𓆪 👑", "Mr X Royal Sovereign", "Mr X Originals")

        return results
    }

    private fun applyCombining(text: String, mark: String): String {
        val sb = StringBuilder()
        for (ch in text) {
            sb.append(ch)
            if (ch != ' ') {
                sb.append(mark)
            }
        }
        return sb.toString()
    }
}
