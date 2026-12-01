package com.example.data.repository

import com.example.data.model.AlphabetMapEntry
import com.example.data.model.MrXCharacter

object MrXCharacterRepository {

    val customSmallLetters: List<String> = listOf(
        "𝛂", "𝛃", "ɕ", "𝛛", "𝛆", "ƒ⃪", "ɠ", "ⱶ֟ؖ꧊", "𝝸⃪", "ʆ֟፝", "꧊༨", "ɭ", "ϻ֟፝", "η", "σ֟", "թ", "զ", "ɼ֟፝", "ʂ", "ʈ", "ʊ", "𝛎", "ω", "✗", "ɣ", "ʑ፝֟"
    )

    val greekAndMath: List<String> = listOf(
        "𝜜", "𝜝", "𝜞", "𝜟", "𝜠", "𝜡", "𝜢", "𝜣", "𝜤", "𝜥", "𝜦", "𝜧", "𝜨", "𝜩", "𝜱", "𝜰", "𝜯", "𝜮", "𝜭", "𝜬", "𝜫", "𝜪", "𝜲", "𝜳", "𝜴", "𝜵",
        "𝜶", "𝜷", "𝜸", "𝜹", "𝝁", "𝝀", "𝜿", "𝜾", "𝜽", "𝜼", "𝜻", "𝜾", "𝜿", "𝝀", "𝝁", "𝝉", "𝝈", "𝝇", "𝝆", "𝝅", "𝝄", "𝝃", "𝝂", "𝝊", "𝝋", "𝝌", "𝝍", "𝝎", "𝝏", "𝝐", "𝝑", "𝝒", "𝝓", "𝝔", "𝝕"
    )

    val stylishCharacters: List<String> = listOf(
        "ɑ", "𝛂", "𝛂ꪸ", "ƅ", "𝛃", "ɕɕ", "𝛛", "𝛆𝝴", "ƒ⃪", "⨍", "𝗀", "𝐠", "ӈ", "ꜧ", "ͱ꧊", "𝗂֟፝", "𝝸⃪", "ı֟፝݊", "ʆ֟፝", "ʞ𝆭", "꧊༨", "ɭ", "ɱ֟፝", "ϻ", "η", "ղ֟፝", "𝚯", "๏", "ꪮ", "℘", "թ", "ҩ", "ᑫ", "ɼ", "ɽ", "།ꝛ", "ɼ֟፝", "𝛅", "ʂ", "ʈ", "ʊ", "ʋ", "ѵ", "⋎", "Ꮿ", "ω", "ฝ", "✗", "ꭘ", "ɣ", "ꭚ", "ʑ"
    )

    val decorativeSymbols: List<String> = listOf(
        "𓆩֓⤹⤸֓𓆪",
        "𓆩«»𓆪",
        "𓆩»ً»ً𓆪",
        "⋆˚꩜｡",
        "⎯꯭𝆭ⱶ֟ؖ",
        "⟶ »ً⸙",
        "𐙚",
        "ᯓ",
        "𝀈᪳𝆺𝅥𝆬᷼",
        "𝀈𝆺𝅥𝆬᷼",
        "⋆ 𝆺𝅥𝆬×",
        "—𝆺𝅥𝆬𓍢ִ໋⋆.",
        "ꜛ⤸𝅦",
        "𓂃𐚁๋"
    )

    val alphabetMappings: List<AlphabetMapEntry> = listOf(
        AlphabetMapEntry('A', listOf("𝐀", "ɑ", "ᴀ", "𝛂", "Ʌ")),
        AlphabetMapEntry('B', listOf("𝐁", "ʙ", "Ᏸ", "ც")),
        AlphabetMapEntry('C', listOf("𝐂", "ᴄ", "Ꮯ", "ƈ")),
        AlphabetMapEntry('D', listOf("𝐃", "ᴅ", "Ꭰ", "ძ")),
        AlphabetMapEntry('E', listOf("𝐄", "ᴇ", "Ꭼ", "ε")),
        AlphabetMapEntry('F', listOf("𝐅", "ꜰ", "ᖴ", "ʄ")),
        AlphabetMapEntry('G', listOf("𝐆", "ɢ", "Ꮐ", "ց")),
        AlphabetMapEntry('H', listOf("𝐇", "ʜ", "Ꮋ", "հ")),
        AlphabetMapEntry('I', listOf("𝐈", "ɪ", "Ꮖ", "𝙞")),
        AlphabetMapEntry('J', listOf("𝐉", "ᴊ", "Ꭻ", "ʝ")),
        AlphabetMapEntry('K', listOf("𝐊", "ᴋ", "Ꮶ", "ƙ")),
        AlphabetMapEntry('L', listOf("𝐋", "ʟ", "Ꮮ", "Ӏ")),
        AlphabetMapEntry('M', listOf("𝐌", "ᴍ", "Ꮇ", "ʍ")),
        AlphabetMapEntry('N', listOf("𝐍", "ɴ", "Ꮑ", "ղ")),
        AlphabetMapEntry('O', listOf("𝐎", "ᴏ", "Ꮎ", "օ")),
        AlphabetMapEntry('P', listOf("𝐏", "ᴘ", "Ꮲ", "ք")),
        AlphabetMapEntry('Q', listOf("𝐐", "𝙤", "Ꭴ", "զ")),
        AlphabetMapEntry('R', listOf("𝐑", "ʀ", "Ꮢ", "ɾ")),
        AlphabetMapEntry('S', listOf("𝐒", "ꜱ", "Ꮪ", "Տ")),
        AlphabetMapEntry('T', listOf("𝐓", "ᴛ", "Ꭲ", "Ե")),
        AlphabetMapEntry('U', listOf("𝐔", "ᴜ", "Ꮜ", "մ")),
        AlphabetMapEntry('V', listOf("𝐕", "ᴠ", "Ꮩ", "ν")),
        AlphabetMapEntry('W', listOf("𝐖", "ᴡ", "Ꮤ", "ա")),
        AlphabetMapEntry('X', listOf("𝐗", "𝙭", "ጀ", "×")),
        AlphabetMapEntry('Y', listOf("𝐘", "ʏ", "Ꭹ", "վ")),
        AlphabetMapEntry('Z', listOf("𝐙", "ᴢ", "ፚ", "𝙯"))
    )

    val urduAndArabicMarks: List<String> = listOf(
        "ــّْــ",
        "ـْؔـْؔؔـْؔؔـْؔ",
        "ـ٘ـۤـۤـۤᷱ᪳ـۤـۤـۤـۤـۤـۤـ٘",
        "ــٰٰ۬ـٰ۬ـٖـ",
        "ـٓـٓٓـٓٓٓـٓٓ",
        "ــ֟፝ــٖ",
        "ـۛٓۤۛـ𝆊ـ𝆭",
        "ــّۡـ_",
        "ــؔـۧۛـ۬",
        "ــ٘ـــ",
        "ــ֟፝ـــ",
        "ــࣻـــ",
        "ـᰮـᰮ᷼ـᰮ",
        "ـٜـٜ۬ـٰٜ۬ـٰٰٜ۬ـٰٜ۬ـٜ۬ـٜـٜـٜ",
        "ـٰٰـٰ֪۬ـٰ۬ـٰٰ֢ـٜ",
        "ــٓـٓٓـٓٓٓـٓٓـٰٰ۬"
    )

    fun getAllCategories(): Map<String, List<String>> = mapOf(
        "Custom Small" to customSmallLetters,
        "Greek & Math" to greekAndMath,
        "Stylish Characters" to stylishCharacters,
        "Decorative Symbols" to decorativeSymbols,
        "Urdu & Arabic Marks" to urduAndArabicMarks
    )
}
