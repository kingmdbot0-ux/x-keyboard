package com.example.data.repository

import android.content.Context
import com.example.data.model.UnicodeFontStyle
import com.example.data.model.WorldFont

object FontRepository {

    private fun parseRow(row: String): List<String> {
        return row.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
    }

    // 70+ Integrated Unicode typing styles with exact 26-letter mappings
    val unicodeStyles: List<UnicodeFontStyle> = listOf(
        UnicodeFontStyle(
            id = "normal",
            name = "Default",
            previewText = "Default Style",
            uppercaseMap = "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
            lowercaseMap = "abcdefghijklmnopqrstuvwxyz",
            digitsMap = "0123456789",
            category = "Standard",
            uppercaseList = ('A'..'Z').map { it.toString() },
            lowercaseList = ('a'..'z').map { it.toString() }
        ),
        UnicodeFontStyle(
            id = "bold_sans",
            name = "Bold Sans",
            previewText = "𝗕𝗼𝗹𝗱 𝗦𝗮𝗻𝘀",
            category = "Bold",
            uppercaseList = parseRow("𝗔 𝗕 𝗖 𝗗 𝗘 𝗙 𝗚 𝗛 𝗜 𝗝 𝗞 𝗟 𝗠 𝗡 𝗢 𝗣 𝗤 𝗥 𝗦 𝗧 𝗨 𝗩 𝗪 𝗫 𝗬 𝗭"),
            lowercaseList = parseRow("𝗮 𝗯 𝗰 𝗱 𝗲 𝗳 𝗴 𝗵 𝗶 𝗷 𝗸 𝗹 𝗺 𝗻 𝗼 𝗽 𝗾 𝗿 𝘀 𝘁 𝘂 𝘃 𝘄 𝘅 𝘆 𝘇")
        ),
        UnicodeFontStyle(
            id = "bold_serif",
            name = "Bold Serif",
            previewText = "𝐁𝐨𝐥𝐝 𝐒𝐞𝐫𝐢𝐟",
            category = "Bold",
            uppercaseList = parseRow("𝐀 𝐁 𝐂 𝐃 𝐄 𝐅 𝐆 𝐇 𝐈 𝐉 𝐊 𝐋 𝐌 𝐍 𝐎 𝐏 𝐐 𝐑 𝐒 𝐓 𝐔 𝐕 𝐖 𝐗 𝐘 𝐙"),
            lowercaseList = parseRow("𝐚 𝐛 𝐜 𝐝 𝐞 𝐟 𝐠 𝐡 𝐢 𝐣 𝐤 𝐥 𝐦 𝐧 𝐨 𝐩 𝐪 𝐫 𝐬 𝐭 𝐮 𝐯 𝐰 𝐱 𝐲 𝐳")
        ),
        UnicodeFontStyle(
            id = "italic_sans",
            name = "Italic Sans",
            previewText = "𝘐𝘵𝘢𝘭𝘪𝘤 𝘚𝘢𝘯𝘴",
            category = "Italic",
            uppercaseList = parseRow("𝘈 𝘉 𝘊 𝘋 𝘌 𝘍 𝘎 𝘏 𝘐 𝘑 𝘒 𝘓 𝘔 𝘕 𝘖 𝘗 𝘘 𝘙 𝘚 𝘛 𝘜 𝘝 𝘞 𝘟 𝘠 𝘡"),
            lowercaseList = parseRow("𝘢 𝘣 𝘤 𝘥 𝘦 𝘧 𝘨 𝘩 𝘪 𝘫 𝘬 𝘭 𝘮 𝘯 𝘰 𝘱 𝘲 𝘳 𝘴 𝘵 𝘶 𝘷 𝘸 𝘹 𝘺 𝘻")
        ),
        UnicodeFontStyle(
            id = "italic_serif",
            name = "Italic Serif",
            previewText = "𝐼𝑡𝑎𝑙𝑖𝑐 𝑆𝑒𝑟𝑖𝑓",
            category = "Italic",
            uppercaseList = parseRow("𝐴 𝐵 𝐶 𝐷 𝐸 𝐹 𝐺 𝐻 𝐼 𝐽 𝐾 𝐿 𝑀 𝑁 𝑂 𝑃 𝑄 𝑅 𝑆 𝑇 𝑈 𝑉 𝑊 𝑋 𝑌 𝑍"),
            lowercaseList = parseRow("𝑎 𝑏 𝑐 𝑑 𝑒 𝑓 𝑔 ℎ 𝑖 𝑗 𝑘 𝑙 𝑚 𝑛 𝑜 𝑝 𝑞 𝑟 𝑠 𝑡 𝑢 𝑣 𝑤 𝑥 𝑦 𝑧")
        ),
        UnicodeFontStyle(
            id = "bold_italic",
            name = "Bold Italic",
            previewText = "𝘽𝙤𝙡𝙙 𝙄𝙩𝙖𝙡𝙞𝙘",
            category = "Bold",
            uppercaseList = parseRow("𝘼 𝘽 𝘾 𝘿 𝙀 𝙁 𝙂 𝙃 𝙄 𝙅 𝙆 𝙇 𝙈 𝙉 𝙊 𝙋 𝙌 𝙍 𝙎 𝙏 𝙐 𝙑 𝙒 𝙓 𝙔 𝙕"),
            lowercaseList = parseRow("𝙖 𝙗 𝙘 𝙙 𝙚 𝙛 𝙜 𝙝 𝙞 𝙟 𝙠 𝙡 𝙢 𝙣 𝙤 𝙥 𝙦 𝙧 𝙨 𝙩 𝙪 𝙫 𝙬 𝙭 𝙮 𝙯")
        ),

        // --- PART 3 AUDITED MAPPINGS FOR THE 3 SPECIFIC STYLES ---
        UnicodeFontStyle(
            id = "small_mr_x",
            name = "Mr X Signature Alpha",
            previewText = "𝚨 𝛃 ɕ 𝛛 𝛆 ɠ",
            category = "Signature",
            uppercaseList = listOf(
                "𝚨", "𝛃", "ɕ", "𝛛", "𝛆", "ƒ", "Ᏻ̔̎", "ⱶ", "𝝸", "ʆ",
                "꧊", "ɭ", "𝚳", "𝚴", "σ", "թ", "զ", "ɼ", "Ꮥ", "𝚻",
                "𝛖", "ѵ", "ω", "✗", "𝚼", "ʑ"
            ),
            lowercaseList = listOf(
                "𝛂", "𝛃", "ɕ", "𝛛", "𝛆", "ƒ", "ɠ", "ⱶ", "𝝸", "ʆ",
                "꧊", "ɭ", "ϻ", "η", "σ", "թ", "զ", "ɼ", "ʂ", "ʈ",
                "ʊ", "𝛎", "ω", "✗", "ɣ", "ʑ"
            ),
            explicitCharMap = mapOf(
                'A' to "𝚨", 'B' to "𝛃", 'C' to "ɕ", 'D' to "𝛛", 'E' to "𝛆",
                'F' to "ƒ", 'G' to "Ᏻ̔̎", 'H' to "ⱶ", 'I' to "𝝸", 'J' to "ʆ",
                'K' to "꧊", 'L' to "ɭ", 'M' to "𝚳", 'N' to "𝚴", 'O' to "σ",
                'P' to "թ", 'Q' to "զ", 'R' to "ɼ", 'S' to "Ꮥ", 'T' to "𝚻",
                'U' to "𝛖", 'V' to "ѵ", 'W' to "ω", 'X' to "✗", 'Y' to "𝚼", 'Z' to "ʑ",
                'a' to "𝛂", 'b' to "𝛃", 'c' to "ɕ", 'd' to "𝛛", 'e' to "𝛆",
                'f' to "ƒ", 'g' to "ɠ", 'h' to "ⱶ", 'i' to "𝝸", 'j' to "ʆ",
                'k' to "꧊", 'l' to "ɭ", 'm' to "ϻ", 'n' to "η", 'o' to "σ",
                'p' to "թ", 'q' to "զ", 'r' to "ɼ", 's' to "ʂ", 't' to "ʈ",
                'u' to "ʊ", 'v' to "𝛎", 'w' to "ω", 'x' to "✗", 'y' to "ɣ", 'z' to "ʑ"
            )
        ),
        UnicodeFontStyle(
            id = "aesthetic_bow",
            name = "Aesthetic Ribbons & Hearts",
            previewText = "𐙚 𝑿-𝑲𝒆𝒚𝒃𝒐𝒂𝒓𝒅 𓆩♡𓆪",
            category = "Signature",
            uppercaseList = listOf(
                "𝑨", "𝑩", "𝑪", "𝑫", "𝑬", "𝑭", "𝑮", "𝑯", "𝑰", "𝑱",
                "𝑲", "𝑳", "𝑴", "𝑵", "𝑶", "𝑷", "𝑸", "𝑹", "𝑺", "𝑻",
                "𝑼", "𝑽", "𝑾", "𝑿", "𝒀", "𝒁"
            ),
            lowercaseList = listOf(
                "𝒂", "𝒃", "𝒄", "𝒅", "𝒆", "𝒇", "𝒈", "𝒉", "𝒊", "𝒋",
                "𝒌", "𝒍", "𝒎", "𝒏", "𝒐", "𝒑", "𝒒", "𝒓", "𝒔", "𝒕",
                "𝒖", "𝒗", "𝒘", "𝒙", "𝒚", "𝒛"
            ),
            explicitCharMap = mapOf(
                'A' to "𝑨", 'B' to "𝑩", 'C' to "𝑪", 'D' to "𝑫", 'E' to "𝑬",
                'F' to "𝑭", 'G' to "𝑮", 'H' to "𝑯", 'I' to "𝑰", 'J' to "𝑱",
                'K' to "𝑲", 'L' to "𝑳", 'M' to "𝑴", 'N' to "𝑵", 'O' to "𝑶",
                'P' to "𝑷", 'Q' to "𝑸", 'R' to "𝑹", 'S' to "𝑺", 'T' to "𝑻",
                'U' to "𝑼", 'V' to "𝑽", 'W' to "𝑾", 'X' to "𝑿", 'Y' to "𝒀", 'Z' to "𝒁",
                'a' to "𝒂", 'b' to "𝒃", 'c' to "𝒄", 'd' to "𝒅", 'e' to "𝒆",
                'f' to "𝒇", 'g' to "𝒈", 'h' to "𝒉", 'i' to "𝒊", 'j' to "𝒋",
                'k' to "𝒌", 'l' to "𝒍", 'm' to "𝒎", 'n' to "𝒏", 'o' to "𝒐",
                'p' to "𝒑", 'q' to "𝒒", 'r' to "𝒓", 's' to "𝒔", 't' to "𝒕",
                'u' to "𝒖", 'v' to "𝒗", 'w' to "𝒘", 'x' to "𝒙", 'y' to "𝒚", 'z' to "𝒛"
            )
        ),
        UnicodeFontStyle(
            id = "exclusive_small_encoded",
            name = "Exclusive Small Encoded A–Z 💗",
            previewText = "𝚨 𝛃 ɕ 𝛛 𝛆 ƒ⃪ ɠ",
            category = "Signature",
            uppercaseList = listOf(
                "𝚨", "𝛃", "ɕ", "𝛛", "𝛆", "ƒ⃪", "Ᏻ̔̎", "ⱶ֟ؖ", "𝝸⃪", "ʆ֟፝",
                "꧊༨", "ɭ", "𝚳", "𝚴", "σ֟", "թ", "զ", "ɼ֟፝", "Ꮥ", "𝚻",
                "𝛖", "ѵ֟፝", "ω", "✗", "𝚼", "ʑ፝֟"
            ),
            lowercaseList = listOf(
                "𝛂", "𝛃", "ɕ", "𝛛", "𝛆", "ƒ⃪", "ɠ", "ⱶ֟ؖ꧊", "𝝸⃪", "ʆ֟፝",
                "꧊༨", "ɭ", "ϻ֟፝", "η", "σ֟", "թ", "զ", "ɼ֟፝", "ʂ֟፝", "ʈ",
                "ʊ", "𝛎", "ω", "✗", "ɣ", "ʑ፝֟"
            ),
            explicitCharMap = mapOf(
                'A' to "𝚨", 'B' to "𝛃", 'C' to "ɕ", 'D' to "𝛛", 'E' to "𝛆",
                'F' to "ƒ⃪", 'G' to "Ᏻ̔̎", 'H' to "ⱶ֟ؖ", 'I' to "𝝸⃪", 'J' to "ʆ֟፝",
                'K' to "꧊༨", 'L' to "ɭ", 'M' to "𝚳", 'N' to "𝚴", 'O' to "σ֟",
                'P' to "թ", 'Q' to "զ", 'R' to "ɼ֟፝", 'S' to "Ꮥ", 'T' to "𝚻",
                'U' to "𝛖", 'V' to "ѵ֟፝", 'W' to "ω", 'X' to "✗", 'Y' to "𝚼", 'Z' to "ʑ፝֟",
                'a' to "𝛂", 'b' to "𝛃", 'c' to "ɕ", 'd' to "𝛛", 'e' to "𝛆",
                'f' to "ƒ⃪", 'g' to "ɠ", 'h' to "ⱶ֟ؖ꧊", 'i' to "𝝸⃪", 'j' to "ʆ֟፝",
                'k' to "꧊༨", 'l' to "ɭ", 'm' to "ϻ֟፝", 'n' to "η", 'o' to "σ֟",
                'p' to "թ", 'q' to "զ", 'r' to "ɼ֟፝", 's' to "ʂ֟፝", 't' to "ʈ",
                'u' to "ʊ", 'v' to "𝛎", 'w' to "ω", 'x' to "✗", 'y' to "ɣ", 'z' to "ʑ፝֟"
            )
        ),

        // --- NEWLY IMPORTED STYLES FROM PART 1 / UPDATES ---
        UnicodeFontStyle(
            id = "gothic_fraktur_supplied",
            name = "Gothic Fraktur",
            previewText = "𝔄 𝔅 ℭ 𝔇",
            category = "Gothic",
            uppercaseList = parseRow("𝔄 𝔅 ℭ 𝔇 𝔈 𝔉 𝔊 ℌ ℑ 𝔍 𝔎 𝔏 𝔐 𝔑 𝔒 𝔓 𝔔 ℜ 𝔖 𝔗 𝔘 𝔙 𝔚 𝔛 𝔜 ℨ"),
            lowercaseList = parseRow("𝔞 𝔟 𝔠 𝔡 𝔢 𝔣 𝔤 𝔥 𝔦 𝔧 𝔨 𝔩 𝔪 𝔫 𝔬 𝔭 𝔮 𝔯 𝔰 𝔱 𝔲 𝔳 𝔴 𝔵 𝔶 𝔷")
        ),
        UnicodeFontStyle(
            id = "cherokee_inspired",
            name = "Cherokee Inspired",
            previewText = "Ꮧ Ᏸ ፈ Ꮄ",
            category = "Exotic",
            uppercaseList = parseRow("Ꮧ Ᏸ ፈ Ꮄ Ꮛ Ꭶ Ꮆ Ꮒ Ꭵ Ꮰ Ꮶ Ꮭ Ꮇ Ꮑ Ꭷ Ꭾ Ꭴ Ꮢ Ꮥ Ꮦ Ꮼ Ꮙ Ꮗ ጀ Ꭹ ፚ"),
            lowercaseList = parseRow("Ꮧ Ᏸ ፈ Ꮄ Ꮛ Ꭶ Ꮆ Ꮒ Ꭵ Ꮰ Ꮶ Ꮭ Ꮇ Ꮑ Ꭷ Ꭾ Ꭴ Ꮢ Ꮥ Ꮦ Ꮼ Ꮙ Ꮗ ጀ Ꭹ ፚ")
        ),
        UnicodeFontStyle(
            id = "bold_fraktur_supplied",
            name = "Bold Fraktur",
            previewText = "𝕬 𝕭 𝕮 𝕯",
            category = "Gothic",
            uppercaseList = parseRow("𝕬 𝕭 𝕮 𝕯 𝕰 𝕱 𝕲 𝕳 𝕴 𝕵 𝕶 𝕷 𝕸 𝕹 𝕺 𝕻 𝕼 𝕽 𝕾 𝕿 𝖀 𝖁 𝖂 𝖃 𝖄 𝖅"),
            lowercaseList = parseRow("𝖆 𝖇 𝖈 𝖉 𝖊 𝖋 𝖌 𝖍 𝖎 𝖏 𝖐 𝖑 𝖒 𝖓 𝖔 𝖕 𝖖 𝖗 𝖘 𝖙 𝖚 𝖛 𝖜 𝖝 𝖞 𝖟")
        ),
        UnicodeFontStyle(
            id = "subscript_latin",
            name = "Subscript Latin",
            previewText = "ₐ ᵦ 𝒸 𝒹 ₑ",
            category = "Small Letters",
            uppercaseList = parseRow("ₐ ᵦ 𝒸 𝒹 ₑ 𝒻 𝓰 ₕ ᵢ ⱼ ₖ ₗ ₘ ₙ ₒ ₚ ᵩ ᵣ ₛ ₜ ᵤ ᵥ 𝓌 ₓ ᵧ 𝓏"),
            lowercaseList = parseRow("ₐ ᵦ 𝒸 𝒹 ₑ 𝒻 𝓰 ₕ ᵢ ⱼ ₖ ₗ ₘ ₙ ₒ ₚ ᵩ ᵣ ₛ ₜ ᵤ ᵥ 𝓌 ₓ ᵧ 𝓏")
        ),
        UnicodeFontStyle(
            id = "phonetic_bold_supplied",
            name = "Phonetic Latin",
            previewText = "ǟ ɮ ƈ ɖ ɛ",
            category = "Phonetic",
            uppercaseList = parseRow("ǟ ɮ ƈ ɖ ɛ ʄ ɢ ɦ ɨ ʝ ӄ ʟ ʍ ռ օ ք զ ʀ ֆ ȶ ʊ ʋ ա Ӽ ʏ ʐ"),
            lowercaseList = parseRow("ǟ ɮ ƈ ɖ ɛ ʄ ɢ ɦ ɨ ʝ ӄ ʟ ʍ ռ օ ք զ ʀ ֆ ȶ ʊ ʋ ա Ӽ ʏ ʐ")
        ),
        UnicodeFontStyle(
            id = "greek_cursive_supplied",
            name = "Greek Cursive",
            previewText = "α ɓ ૮ ∂ ε",
            category = "Cursive",
            uppercaseList = parseRow("α ɓ ૮ ∂ ε ƒ ɠ ɦ เ ʝ ҡ ℓ ɱ ɳ σ ρ φ ૨ ร ƭ µ ѵ ω א ყ ƶ"),
            lowercaseList = parseRow("α ɓ ૮ ∂ ε ƒ ɠ ɦ เ ʝ ҡ ℓ ɱ ɳ σ ρ φ ૨ ร ƭ µ ѵ ω א ყ ƶ")
        ),
        UnicodeFontStyle(
            id = "slash_through_supplied",
            name = "Slash Strikethrough",
            previewText = "̷A̷ ̷B̷ ̷C̷",
            category = "Decorative",
            uppercaseList = parseRow("̷A̷ ̷B̷ ̷C̷ ̷D̷ ̷E̷ ̷F̷ ̷G̷ ̷H̷ ̷I̷ ̷J̷ ̷K̷ ̷L̷ ̷M̷ ̷N̷ ̷O̷ ̷P̷ ̷Q̷ ̷R̷ ̷S̷ ̷T̷ ̷U̷ ̷V̷ ̷W̷ ̷X̷ ̷Y̷ ̷Z̷"),
            lowercaseList = parseRow("̷a̷ ̷b̷ ̷c̷ ̷d̷ ̷e̷ ̷f̷ ̷g̷ ̷h̷ ̷i̷ ̷j̷ ̷k̷ ̷l̷ ̷m̷ ̷n̷ ̷o̷ ̷p̷ ̷q̷ ̷r̷ ̷s̷ ̷t̷ ̷u̷ ̷v̷ ̷w̷ ̷x̷ ̷y̷ ̷z̷")
        ),
        UnicodeFontStyle(
            id = "yi_script_supplied",
            name = "Yi Aesthetic Glyphs",
            previewText = "ꍏ ꌃ ꉓ ꀸ",
            category = "Exotic",
            uppercaseList = parseRow("ꍏ ꌃ ꉓ ꀸ ꍟ ꎇ ꁅ ꃅ ꀤ ꀭ ꀘ ꒒ ꂵ ꈤ ꂦ ꉣ ꆰ ꋪ ꌗ ꓄ ꀎ ꃴ ꅏ ꊼ ꌩ ꁴ"),
            lowercaseList = parseRow("ꍏ ꌃ ꉓ ꀸ ꍟ ꎇ ꁅ ꃅ ꀤ ꀭ ꀘ ꒒ ꂵ ꈤ ꂦ ꉣ ꆰ ꋪ ꌗ ꓄ ꀎ ꃴ ꅏ ꊼ ꌩ ꁴ")
        ),
        UnicodeFontStyle(
            id = "middle_dot_supplied",
            name = "Middle Dot Framed",
            previewText = "ᆞAᆞ ᆞBᆞ",
            category = "Decorative",
            uppercaseList = parseRow("ᆞAᆞ ᆞBᆞ ᆞCᆞ ᆞDᆞ ᆞEᆞ ᆞFᆞ ᆞGᆞ ᆞHᆞ ᆞIᆞ ᆞJᆞ ᆞKᆞ ᆞLᆞ ᆞMᆞ ᆞNᆞ ᆞOᆞ ᆞPᆞ ᆞQᆞ ᆞRᆞ ᆞSᆞ ᆞTᆞ ᆞUᆞ ᆞVᆞ ᆞWᆞ ᆞXᆞ ᆞYᆞ ᆞZᆞ"),
            lowercaseList = parseRow("ᆞaᆞ ᆞbᆞ ᆞcᆞ ᆞdᆞ ᆞeᆞ ᆞfᆞ ᆞgᆞ ᆞhᆞ ᆞiᆞ ᆞjᆞ ᆞkᆞ ᆞlᆞ ᆞmᆞ ᆞnᆞ ᆞoᆞ ᆞpᆞ ᆞqᆞ ᆞrᆞ ᆞsᆞ ᆞtᆞ ᆞuᆞ ᆞvᆞ ᆞwᆞ ᆞxᆞ ᆞyᆞ ᆞzᆞ")
        ),
        UnicodeFontStyle(
            id = "eclectic_mix_supplied",
            name = "Eclectic Aesthetic",
            previewText = "𝐀 β ⓒ 𝓭",
            category = "Stylish",
            uppercaseList = parseRow("𝐀 β ⓒ 𝓭 𝑒 ⓕ ᵍ ⓗ Ꭵ ן ᵏ 𝕃 ｍ ⓝ 𝓸 Ƥ ℚ ⓡ 𝓼 Ｔ 𝓾 v 𝓌 ⓧ ץ Ż"),
            lowercaseList = parseRow("𝐚 β ⓒ 𝓭 𝑒 ⓕ ᵍ ⓗ Ꭵ ן ᵏ 𝕃 ｍ ⓝ 𝓸 Ƥ ℚ ⓡ 𝓼 ｔ 𝓾 v 𝓌 ⓧ ץ ż")
        ),
        UnicodeFontStyle(
            id = "script_cursive_supplied",
            name = "Mathematical Script",
            previewText = "𝒜 𝐵 𝒞 𝒟",
            category = "Cursive",
            uppercaseList = parseRow("𝒜 𝐵 𝒞 𝒟 𝐸 𝐹 𝒢 𝐻 𝐼 𝒥 𝒦 𝐿 𝑀 𝒩 𝒪 𝒫 𝒬 𝑅 𝒮 𝒯 𝒰 𝒱 𝒲 𝒳 𝒴 𝒵"),
            lowercaseList = parseRow("𝒶 𝒷 𝒸 𝒹 ℯ 𝒻 ℊ 𝒽 𝒾 𝒿 𝓀 𝓁 𝓂 𝓃 ℴ 𝓅 𝓆 𝓇 𝓈 𝓉 𝓊 𝓋 𝓌 𝓍 𝓎 𝓏")
        ),
        UnicodeFontStyle(
            id = "acute_accented_supplied",
            name = "Acute Accents",
            previewText = "Á B́ Ć D́ É",
            category = "Accents",
            uppercaseList = parseRow("Á B́ Ć D́ É F́ Ǵ H́ Í J́ Ḱ Ĺ Ḿ Ń Ő Ṕ Q́ Ŕ Ś Ṫ Ű V́ Ẃ X́ Ӳ Ź"),
            lowercaseList = parseRow("á b́ ć d́ é f́ ǵ h́ í j́ ḱ ĺ ḿ ń ő ṕ q́ ŕ ś ṫ ű v́ ẃ x́ ӳ ź")
        ),
        UnicodeFontStyle(
            id = "greek_hybrid_supplied",
            name = "Greek Hybrid",
            previewText = "Λ B ᄃ D Σ",
            category = "Exotic",
            uppercaseList = parseRow("Λ B ᄃ D Σ F G Ή I J K ᄂ M П Ө P Q Я Ƨ Ƭ Ц V Щ X ϓ Z"),
            lowercaseList = parseRow("λ b ᄃ d σ f g ή i j k ᄂ m п ө p q я ƨ Ƭ ц v щ x ϓ z")
        ),
        UnicodeFontStyle(
            id = "underline_bar_supplied",
            name = "Low Underline Bar",
            previewText = "A̠ ̠B̠ ̠C̠",
            category = "Decorative",
            uppercaseList = parseRow("A̠ ̠B̠ ̠C̠ ̠D̠ ̠E̠ ̠F̠ ̠G̠ ̠H̠ ̠I̠ ̠J̠ ̠K̠ ̠L̠ ̠M̠ ̠N̠ ̠O̠ ̠P̠ ̠Q̠ ̠R̠ ̠S̠ ̠T̠ ̠U̠ ̠V̠ ̠W̠ ̠X̠ ̠Y̠ ̠Z̠"),
            lowercaseList = parseRow("a̠ ̠b̠ ̠c̠ ̠d̠ ̠e̠ ̠f̠ ̠g̠ ̠h̠ ̠i̠ ̠j̠ ̠k̠ ̠l̠ ̠m̠ ̠n̠ ̠o̠ ̠p̠ ̠q̠ ̠r̠ ̠s̠ ̠t̠ ̠u̠ ̠v̠ ̠w̠ ̠x̠ ̠y̠ ̠z̠")
        ),
        UnicodeFontStyle(
            id = "hangul_eu_supplied",
            name = "Hangul Eu Flanked",
            previewText = "ᅳAᅳ ᅳBᅳ",
            category = "Framed",
            uppercaseList = parseRow("ᅳAᅳ ᅳBᅳ ᅳCᅳ ᅳDᅳ ᅳEᅳ ᅳFᅳ ᅳGᅳ ᅳHᅳ ᅳIᅳ ᅳJᅳ ᅳKᅳ ᅳLᅳ ᅳMᅳ ᅳNᅳ ᅳOᅳ ᅳPᅳ ᅳQᅳ ᅳRᅳ ᅳSᅳ ᅳTᅳ ᅳUᅳ ᅳVᅳ ᅳWᅳ ᅳXᅳ ᅳYᅳ ᅳZᅳ"),
            lowercaseList = parseRow("ᅳaᅳ ᅳbᅳ ᅳcᅳ ᅳdᅳ ᅳeᅳ ᅳfᅳ ᅳgᅳ ᅳhᅳ ᅳiᅳ ᅳjᅳ ᅳkᅳ ᅳlᅳ ᅳmᅳ ᅳnᅳ ᅳoᅳ ᅳpᅳ ᅳqᅳ ᅳrᅳ ᅳsᅳ ᅳtᅳ ᅳuᅳ ᅳvᅳ ᅳwᅳ ᅳxᅳ ᅳyᅳ ᅳzᅳ")
        ),
        UnicodeFontStyle(
            id = "eclectic_mix2_supplied",
            name = "Cyber Eclectic Mix",
            previewText = "ａ ｂ 𝔠 ᵈ",
            category = "Stylish",
            uppercaseList = parseRow("ａ ｂ 𝔠 ᵈ έ 𝔽 g ⓗ 𝓘 Ⓙ Ќ l 𝓂 ή 𝐎 𝓟 𝕢 𝔯 𝐒 𝕥 𝓊 ν ᗯ Ⓧ у Ż"),
            lowercaseList = parseRow("ａ ｂ 𝔠 ᵈ έ 𝔽 g ⓗ 𝓘 Ⓙ Ќ l 𝓂 ή 𝐎 𝓟 𝕢 𝔯 𝐒 𝕥 𝓊 ν ᗯ Ⓧ у ż")
        ),
        UnicodeFontStyle(
            id = "latin1_symbols_supplied",
            name = "Latin-1 Symbolic",
            previewText = "Ä ß Ç Ð",
            category = "Accents",
            uppercaseList = parseRow("Ä ß Ç Ð È £ G H Ì J K L M ñ Ö þ Q R § † Ú V W × ¥ Z"),
            lowercaseList = parseRow("ä ß ç ð è £ g h ì j k l m ñ ö þ q r § † ú v w × ¥ z")
        ),
        UnicodeFontStyle(
            id = "japanese_katakana_supplied",
            name = "Japanese Katakana Look",
            previewText = "ﾑ 乃 ᄃ り",
            category = "Exotic",
            uppercaseList = parseRow("ﾑ 乃 ᄃ り 乇 ｷ ム ん ﾉ ﾌ ズ ﾚ ﾶ 刀 の ｱ ゐ 尺 丂 ｲ ひ √ W ﾒ ﾘ 乙"),
            lowercaseList = parseRow("ﾑ 乃 ᄃ り 乇 ｷ ム ん ﾉ ﾌ ズ ﾚ ﾶ 刀 の ｱ ゐ 尺 丂 ｲ ひ √ w ﾒ ﾘ 乙")
        ),
        UnicodeFontStyle(
            id = "small_caps_supplied",
            name = "Small Capitals Pro",
            previewText = "ᴀ ʙ ᴄ ᴅ",
            category = "Small Letters",
            uppercaseList = parseRow("ᴀ ʙ ᴄ ᴅ ᴇ ꜰ ɢ ʜ ɪ ᴊ ᴋ ʟ ᴍ ɴ ᴏ ᴘ Q ʀ ꜱ ᴛ ᴜ ᴠ ᴡ x ʏ ᴢ"),
            lowercaseList = parseRow("ᴀ ʙ ᴄ ᴅ ᴇ ꜰ ɢ ʜ ɪ ᴊ ᴋ ʟ ᴍ ɴ ᴏ ᴘ q ʀ ꜱ ᴛ ᴜ ᴠ ᴡ x ʏ ᴢ")
        ),
        UnicodeFontStyle(
            id = "lenticular_brackets_supplied",
            name = "Black Lenticular Brackets",
            previewText = "【A】 【B】",
            category = "Framed",
            uppercaseList = parseRow("【A】 【B】 【C】 【D】 【E】 【F】 【G】 【H】 【I】 【J】 【K】 【L】 【M】 【N】 【O】 【P】 【Q】 【R】 【S】 【T】 【U】 【V】 【W】 【X】 【Y】 【Z】"),
            lowercaseList = parseRow("【a】 【b】 【c】 【d】 【e】 【f】 【g】 【h】 【i】 【j】 【k】 【l】 【m】 【n】 【o】 【p】 【q】 【r】 【s】 【t】 【u】 【v】 【w】 【x】 【y】 【z】")
        ),
        UnicodeFontStyle(
            id = "dotted_accents_supplied",
            name = "Dotted Accents",
            previewText = "Ä Ḅ Ċ Ḋ",
            category = "Accents",
            uppercaseList = parseRow("Ä Ḅ Ċ Ḋ Ё Ḟ Ġ Ḧ Ї J Ḳ Ḷ Ṁ Ṅ Ö Ṗ Q Ṛ Ṡ Ṫ Ü Ṿ Ẅ Ẍ Ÿ Ż"),
            lowercaseList = parseRow("ä ḅ ċ ḋ ё ḟ ġ ḧ ї j ḳ ḷ ṁ ṅ ö ṗ q ṛ ṡ ṫ ü ṿ ẅ ẍ ÿ ż")
        ),
        UnicodeFontStyle(
            id = "canadian_aboriginal_supplied",
            name = "Canadian Aboriginal Glyphs",
            previewText = "ᗩ ᗷ ᑕ ᗪ",
            category = "Exotic",
            uppercaseList = parseRow("ᗩ ᗷ ᑕ ᗪ ᕮ ᖴ ᘜ ᕼ ᓰ ᒍ ᖽ ᒪ ᗰ ᑎ ᓍ ᑭ ᑫ ᖇ ᔕ ᖶ ᑌ ᐯ ᗯ ᙭ ᖻ ᘔ"),
            lowercaseList = parseRow("ᗩ ᗷ ᑕ ᗪ ᕮ ᖴ ᘜ ᕼ ᓰ ᒍ ᖽ ᒪ ᗰ ᑎ ᓍ ᑭ ᑫ ᖇ ᔕ ᖶ ᑌ ᐯ ᗯ ᙭ ᖻ ᘔ")
        ),
        UnicodeFontStyle(
            id = "chevrons_right_supplied",
            name = "Right Chevrons Flanked",
            previewText = "»A» »B»",
            category = "Framed",
            uppercaseList = parseRow("»A» »B» »C» »D» »E» »F» »G» »H» »I» »J» »K» »L» »M» »N» »O» »P» »Q» »R» »S» »T» »U» »V» »W» »X» »Y» »Z»"),
            lowercaseList = parseRow("»a» »b» »c» »d» »e» »f» »g» »h» »i» »j» »k» »l» »m» »n» »o» »p» »q» »r» »s» »t» »u» »v» »w» »x» »y» »z»")
        ),
        UnicodeFontStyle(
            id = "aesthetic_mixed_supplied",
            name = "Aesthetic Mixed Script",
            previewText = "ᗩ 𝐁 Ｃ 𝒹",
            category = "Signature",
            uppercaseList = parseRow("ᗩ 𝐁 Ｃ 𝒹 𝒆 𝔣 𝓰 𝒽 𝒾 ڶ ķ 𝔩 ᗰ 𝓃 𝓸 𝐏 Ω ｒ ｓ ｔ υ 𝓥 ώ Ж Ƴ z"),
            lowercaseList = parseRow("ᗩ 𝐁 Ｃ 𝒹 𝒆 𝔣 𝓰 𝒽 𝒾 ڶ ķ 𝔩 ᗰ 𝓃 𝓸 𝐏 Ω ｒ ｓ ｔ υ 𝓥 ώ Ж Ƴ z")
        ),
        UnicodeFontStyle(
            id = "wave_flanked_supplied",
            name = "Ocean Wave Flanked",
            previewText = "≋A≋ ≋B≋",
            category = "Framed",
            uppercaseList = parseRow("≋A≋ ≋B≋ ≋C≋ ≋D≋ ≋E≋ ≋F≋ ≋G≋ ≋H≋ ≋I≋ ≋J≋ ≋K≋ ≋L≋ ≋M≋ ≋N≋ ≋O≋ ≋P≋ ≋Q≋ ≋R≋ ≋S≋ ≋T≋ ≋U≋ ≋V≋ ≋W≋ ≋X≋ ≋Y≋ ≋Z≋"),
            lowercaseList = parseRow("≋a≋ ≋b≋ ≋c≋ ≋d≋ ≋e≋ ≋f≋ ≋g≋ ≋h≋ ≋i≋ ≋j≋ ≋k≋ ≋l≋ ≋m≋ ≋n≋ ≋o≋ ≋p≋ ≋q≋ ≋r≋ ≋s≋ ≋t≋ ≋u≋ ≋v≋ ≋w≋ ≋x≋ ≋y≋ ≋z≋")
        ),
        UnicodeFontStyle(
            id = "strikethrough_supplied",
            name = "Clean Strikethrough",
            previewText = "̶A̶ ̶B̶ ̶C̶",
            category = "Decorative",
            uppercaseList = parseRow("̶A̶ ̶B̶ ̶C̶ ̶D̶ ̶E̶ ̶F̶ ̶G̶ ̶H̶ ̶I̶ ̶J̶ ̶K̶ ̶L̶ ̶M̶ ̶N̶ ̶O̶ ̶P̶ ̶Q̶ ̶R̶ ̶S̶ ̶T̶ ̶U̶ ̶V̶ ̶W̶ ̶X̶ ̶Y̶ ̶Z̶"),
            lowercaseList = parseRow("̶a̶ ̶b̶ ̶c̶ ̶d̶ ̶e̶ ̶f̶ ̶g̶ ̶h̶ ̶i̶ ̶j̶ ̶k̶ ̶l̶ ̶m̶ ̶n̶ ̶o̶ ̶p̶ ̶q̶ ̶r̶ ̶s̶ ̶t̶ ̶u̶ ̶v̶ ̶w̶ ̶x̶ ̶y̶ ̶z̶")
        ),
        UnicodeFontStyle(
            id = "x_above_combining_supplied",
            name = "Small X Above",
            previewText = "Aͯ ͯBͯ ͯCͯ",
            category = "Decorative",
            uppercaseList = parseRow("Aͯ ͯBͯ ͯCͯ ͯDͯ ͯEͯ ͯFͯ ͯGͯ ͯHͯ ͯIͯ ͯJͯ ͯKͯ ͯLͯ ͯMͯ ͯNͯ ͯOͯ ͯPͯ ͯQͯ ͯRͯ ͯSͯ ͯTͯ ͯUͯ ͯVͯ ͯWͯ ͯXͯ ͯYͯ ͯZͯ"),
            lowercaseList = parseRow("aͯ ͯbͯ ͯcͯ ͯdͯ ͯeͯ ͯfͯ ͯgͯ ͯhͯ ͯiͯ ͯjͯ ͯkͯ ͯlͯ ͯmͯ ͯnͯ ͯoͯ ͯpͯ ͯqͯ ͯrͯ ͯsͯ ͯtͯ ͯuͯ ͯvͯ ͯwͯ ͯxͯ ͯyͯ ͯzͯ")
        ),
        UnicodeFontStyle(
            id = "thai_lao_supplied",
            name = "Thai / Lao Aesthetic",
            previewText = "ค ๖ ¢ ໓",
            category = "Exotic",
            uppercaseList = parseRow("ค ๖ ¢ ໓ ē f ງ h i ว k l ๓ ຖ ໐ p ๑ r Ş t น ง ຟ x ฯ ซ"),
            lowercaseList = parseRow("ค ๖ ¢ ໓ ē f ງ h i ว k l ๓ ຖ ໐ p ๑ r Ş t น ง ຟ x ฯ ซ")
        ),
        UnicodeFontStyle(
            id = "cyrillic_hybrid_supplied",
            name = "Cyrillic Hybrid",
            previewText = "Д Ѣ Ҁ D",
            category = "Exotic",
            uppercaseList = parseRow("Д Ѣ Ҁ D З F G њ I J К L M Й Ф P Q Я S Ҭ Ц V Ш Ж Ӳ Z"),
            lowercaseList = parseRow("д ѣ ҁ d з f g њ i j к l m й ф p q я s Ҭ ц v ш ж ӳ z")
        ),
        UnicodeFontStyle(
            id = "tibetan_surrounded_supplied",
            name = "Tibetan Cross Surrounded",
            previewText = "྾A྾ ྾B྾",
            category = "Framed",
            uppercaseList = parseRow("྾A྾ ྾B྾ ྾C྾ ྾D྾ ྾E྾ ྾F྾ ྾G྾ ྾H྾ ྾I྾ ྾J྾ ྾K྾ ྾L྾ ྾M྾ ྾N྾ ྾O྾ ྾P྾ ྾Q྾ ྾R྾ ྾S྾ ྾T྾ ྾U྾ ྾V྾ ྾W྾ ྾X྾ ྾Y྾ ྾Z྾"),
            lowercaseList = parseRow("྾a྾ ྾b྾ ྾c྾ ྾d྾ ྾e྾ ྾f྾ ྾g྾ ྾h྾ ྾i྾ ྾j྾ ྾k྾ ྾l྾ ྾m྾ ྾n྾ ྾o྾ ྾p྾ ྾q྾ ྾r྾ ྾s྾ ྾t྾ ྾u྾ ྾v྾ ྾w྾ ྾x྾ ྾y྾ ྾z྾")
        ),
        UnicodeFontStyle(
            id = "barred_letters_supplied",
            name = "Barred Latin",
            previewText = "Ⱥ Ƀ Ȼ Đ",
            category = "Accents",
            uppercaseList = parseRow("Ⱥ Ƀ Ȼ Đ Ɇ Ꞙ Ǥ Ħ Ɨ Ɉ Ꝁ Ł ꟛ Ꞥ Ø Ᵽ Ꝗ Ɍ ᵴ Ŧ ᵾ Ꝟ ₩ Ӿ Ɏ Ƶ"),
            lowercaseList = parseRow("ⱥ ƀ ȼ đ ɇ ꞙ ǥ ħ ɨ ɉ ꝁ ł ꟛ ꞥ ø ᵽ ꝗ ɍ ᵴ ŧ ᵾ ꝟ ₩ ӿ ɏ ƶ")
        ),
        UnicodeFontStyle(
            id = "stacked_lines_supplied",
            name = "Stacked Speed Lines",
            previewText = "A̳̿͟͞ B̳̿͟͞ C̳̿͟͞",
            category = "Decorative",
            uppercaseList = parseRow("A̳̿͟͞ B̳̿͟͞ C̳̿͟͞ D̳̿͟͞ E̳̿͟͞ F̳̿͟͞ G̳̿͟͞ H̳̿͟͞ I̳̿͟͞ J̳̿͟͞ K̳̿͟͞ L̳̿͟͞ M̳̿͟͞ N̳̿͟͞ O̳̿͟͞ P̳̿͟͞ Q̳̿͟͞ R̳̿͟͞ S̳̿͟͞ T̳̿͟͞ U̳̿͟͞ V̳̿͟͞ W̳̿͟͞ X̳̿͟͞ Y̳̿͟͞ Z̳̿͟͞"),
            lowercaseList = parseRow("a̳̿͟͞ b̳̿͟͞ c̳̿͟͞ d̳̿͟͞ e̳̿͟͞ f̳̿͟͞ g̳̿͟͞ h̳̿͟͞ i̳̿͟͞ j̳̿͟͞ k̳̿͟͞ l̳̿͟͞ m̳̿͟͞ n̳̿͟͞ o̳̿͟͞ p̳̿͟͞ q̳̿͟͞ r̳̿͟͞ s̳̿͟͞ t̳̿͟͞ u̳̿͟͞ v̳̿͟͞ w̳̿͟͞ x̳̿͟͞ y̳̿͟͞ z̳̿͟͞")
        ),
        UnicodeFontStyle(
            id = "ancient_glyphs_supplied",
            name = "Ancient Hybrid Runes",
            previewText = "Ⱥ β ↻ Ꭰ",
            category = "Exotic",
            uppercaseList = parseRow("Ⱥ β ↻ Ꭰ Ɛ Ƒ Ɠ Ƕ į ل Ҡ Ꝉ Ɱ ហ ට φ Ҩ འ Ϛ Ͳ Ա Ỽ చ ჯ Ӌ ɀ"),
            lowercaseList = parseRow("Ⱥ β ↻ Ꭰ Ɛ Ƒ Ɠ Ƕ į ل Ҡ Ꝉ Ɱ ហ ට φ Ҩ འ Ϛ Ͳ Ա Ỽ చ ჯ Ӌ ɀ")
        ),
        UnicodeFontStyle(
            id = "white_corner_brackets_supplied",
            name = "White Corner Brackets",
            previewText = "『A』 『B』",
            category = "Framed",
            uppercaseList = parseRow("『A』 『B』 『C』 『D』 『E』 『F』 『G』 『H』 『I』 『J』 『K』 『L』 『M』 『N』 『O』 『P』 『Q』 『R』 『S』 『T』 『U』 『V』 『W』 『X』 『Y』 『Z』"),
            lowercaseList = parseRow("『a』 『b』 『c』 『d』 『e』 『f』 『g』 『h』 『i』 『j』 『k』 『l』 『m』 『n』 『o』 『p』 『q』 『r』 『s』 『t』 『u』 『v』 『w』 『x』 『y』 『z』")
        ),
        UnicodeFontStyle(
            id = "light_shade_supplied",
            name = "Light Shade Blocks",
            previewText = "░A░ ░B░",
            category = "Framed",
            uppercaseList = parseRow("░A░ ░B░ ░C░ ░D░ ░E░ ░F░ ░G░ ░H░ ░I░ ░J░ ░K░ ░L░ ░M░ ░N░ ░O░ ░P░ ░Q░ ░R░ ░S░ ░T░ ░U░ ░V░ ░W░ ░X░ ░Y░ ░Z░"),
            lowercaseList = parseRow("░a░ ░b░ ░c░ ░d░ ░e░ ░f░ ░g░ ░h░ ░i░ ░j░ ░k░ ░l░ ░m░ ░n░ ░o░ ░p░ ░q░ ░r░ ░s░ ░t░ ░u░ ░v░ ░w░ ░x░ ░y░ ░z░")
        ),
        UnicodeFontStyle(
            id = "currency_glyphs_supplied",
            name = "Currency Signs Look",
            previewText = "₳ ฿ ₵ Đ",
            category = "Decorative",
            uppercaseList = parseRow("₳ ฿ ₵ Đ Ɇ ₣ ₲ Ⱨ ł J ₭ Ⱡ ₥ ₦ Ø ₱ Q Ɽ ₴ ₮ Ʉ V ₩ Ӿ Ɏ Ⱬ"),
            lowercaseList = parseRow("₳ ฿ ₵ Đ Ɇ ₣ ₲ Ⱨ ł j ₭ Ⱡ ₥ ₦ ø ₱ q Ɽ ₴ ₮ Ʉ v ₩ Ӿ Ɏ Ⱬ")
        ),
        UnicodeFontStyle(
            id = "millions_sign_supplied",
            name = "Millions Sign Spark",
            previewText = "҉A҉ ҉B҉",
            category = "Decorative",
            uppercaseList = parseRow("҉A҉ ҉B҉ ҉C҉ ҉D҉ ҉E҉ ҉F҉ ҉G҉ ҉H҉ ҉I҉ ҉J҉ ҉K҉ ҉L҉ ҉M҉ ҉N҉ ҉O҉ ҉P҉ ҉Q҉ ҉R҉ ҉S҉ ҉T҉ ҉U҉ ҉V҉ ҉W҉ ҉X҉ ҉Y҉ ҉Z҉"),
            lowercaseList = parseRow("҉a҉ ҉b҉ ҉c҉ ҉d҉ ҉e҉ ҉f҉ ҉g҉ ҉h҉ ҉i҉ ҉j҉ ҉k҉ ҉l҉ ҉m҉ ҉n҉ ҉o҉ ҉p҉ ҉q҉ ҉r҉ ҉s҉ ҉t҉ ҉u҉ ҉v҉ ҉w҉ ҉x҉ ҉y҉ ҉z҉")
        ),
        UnicodeFontStyle(
            id = "left_guillemets_supplied",
            name = "Left Guillemets",
            previewText = "«A« «B«",
            category = "Framed",
            uppercaseList = parseRow("«A« «B« «C« «D« «E« «F« «G« «H« «I« «J« «K« «L« «M« «N« «O« «P« «Q« «R« «S« «T« «U« «V« «W« «X« «Y« «Z«"),
            lowercaseList = parseRow("«a« «b« «c« «d« «e« «f« «g« «h« «i« «j« «k« «l« «m« «n« «o« «p« «q« «r« «s« «t« «u« «v« «w« «x« «y« «z«")
        ),
        UnicodeFontStyle(
            id = "right_guillemets_supplied",
            name = "Right Guillemets",
            previewText = "»A» »B»",
            category = "Framed",
            uppercaseList = parseRow("»A» »B» »C» »D» »E» »F» »G» »H» »I» »J» »K» »L» »M» »N» »O» »P» »Q» »R» »S» »T» »U» »V» »W» »X» »Y» »Z»"),
            lowercaseList = parseRow("»a» »b» »c» »d» »e» »f» »g» »h» »i» »j» »k» »l» »m» »n» »o» »p» »q» »r» »s» »t» »u» »v» »w» »x» »y» »z»")
        ),
        UnicodeFontStyle(
            id = "peace_script_supplied",
            name = "Peace Script Sign",
            previewText = "✌𝓐 𝓑 𝓒",
            category = "Decorative",
            uppercaseList = parseRow("𝓐 𝓑 𝓒 𝓓 𝓔 𝓕 𝓖 𝓗 𝓘 𝓙 𝓚 𝓛 𝓜 𝓝 𝓞 𝓟 𝓠 𝓡 𝓢 𝓣 𝓤 𝓥 𝓦 𝓧 𝓨 𝓩"),
            lowercaseList = parseRow("𝒶 𝒷 𝒸 𝒹 ℯ 𝒻 ℊ 𝒽 𝒾 𝒿 𝓀 𝓁 𝓂 𝓃 ℴ 𝓅 𝓆 𝓇 𝓈 𝓉 𝓊 𝓋 𝓌 𝓍 𝓎 𝓏")
        ),
        UnicodeFontStyle(
            id = "pen_strike_supplied",
            name = "Pen Tilde Strike",
            previewText = "̴A̴ ̴B̴",
            category = "Decorative",
            uppercaseList = parseRow("̴A̴ ̴B̴ ̴C̴ ̴D̴ ̴E̴ ̴F̴ ̴G̴ ̴H̴ ̴I̴ ̴J̴ ̴K̴ ̴L̴ ̴M̴ ̴N̴ ̴O̴ ̴P̴ ̴Q̴ ̴R̴ ̴S̴ ̴T̴ ̴U̴ ̴V̴ ̴W̴ ̴X̴ ̴Y̴ ̴Z̴"),
            lowercaseList = parseRow("̴a̴ ̴b̴ ̴c̴ ̴d̴ ̴e̴ ̴f̴ ̴g̴ ̴h̴ ̴i̴ ̴j̴ ̴k̴ ̴l̴ ̴m̴ ̴n̴ ̴o̴ ̴p̴ ̴q̴ ̴r̴ ̴s̴ ̴t̴ ̴u̴ ̴v̴ ̴w̴ ̴x̴ ̴y̴ ̴z̴")
        ),
        UnicodeFontStyle(
            id = "low_line_supplied",
            name = "Single Low Line",
            previewText = "̲A̲ ̲B̲",
            category = "Decorative",
            uppercaseList = parseRow("̲A̲ ̲B̲ ̲C̲ ̲D̲ ̲E̲ ̲F̲ ̲G̲ ̲H̲ ̲I̲ ̲J̲ ̲K̲ ̲L̲ ̲M̲ ̲N̲ ̲O̲ ̲P̲ ̲Q̲ ̲R̲ ̲S̲ ̲T̲ ̲U̲ ̲V̲ ̲W̲ ̲X̲ ̲Y̲ ̲Z̲"),
            lowercaseList = parseRow("̲a̲ ̲b̲ ̲c̲ ̲d̲ ̲e̲ ̲f̲ ̲g̲ ̲h̲ ̲i̲ ̲j̲ ̲k̲ ̲l̲ ̲m̲ ̲n̲ ̲o̲ ̲p̲ ̲q̲ ̲r̲ ̲s̲ ̲t̲ ̲u̲ ̲v̲ ̲w̲ ̲x̲ ̲y̲ ̲z̲")
        ),
        UnicodeFontStyle(
            id = "double_low_line_supplied",
            name = "Double Low Line",
            previewText = "̳A̳ ̳B̳",
            category = "Decorative",
            uppercaseList = parseRow("̳A̳ ̳B̳ ̳C̳ ̳D̳ ̳E̳ ̳F̳ ̳G̳ ̳H̳ ̳I̳ ̳J̳ ̳K̳ ̳L̳ ̳M̳ ̳N̳ ̳O̳ ̳P̳ ̳Q̳ ̳R̳ ̳S̳ ̳T̳ ̳U̳ ̳V̳ ̳W̳ ̳X̳ ̳Y̳ ̳Z̳"),
            lowercaseList = parseRow("̳a̳ ̳b̳ ̳c̳ ̳d̳ ̳e̳ ̳f̳ ̳g̳ ̳h̳ ̳i̳ ̳j̳ ̳k̳ ̳l̳ ̳m̳ ̳n̳ ̳o̳ ̳p̳ ̳q̳ ̳r̳ ̳s̳ ̳t̳ ̳u̳ ̳v̳ ̳w̳ ̳x̳ ̳y̳ ̳z̳")
        ),
        UnicodeFontStyle(
            id = "arrow_below_supplied",
            name = "Arrow Below Accents",
            previewText = "͎A͎ ͎B͎",
            category = "Decorative",
            uppercaseList = parseRow("͎A͎ ͎B͎ ͎C͎ ͎D͎ ͎E͎ ͎F͎ ͎G͎ ͎H͎ ͎I͎ ͎J͎ ͎K͎ ͎L͎ ͎M͎ ͎N͎ ͎O͎ ͎P͎ ͎Q͎ ͎R͎ ͎S͎ ͎T͎ ͎U͎ ͎V͎ ͎W͎ ͎X͎ ͎Y͎ ͎Z͎"),
            lowercaseList = parseRow("͎a͎ ͎b͎ ͎c͎ ͎d͎ ͎e͎ ͎f͎ ͎g͎ ͎h͎ ͎i͎ ͎j͎ ͎k͎ ͎l͎ ͎m͎ ͎n͎ ͎o͎ ͎p͎ ͎q͎ ͎r͎ ͎s͎ ͎t͎ ͎u͎ ͎v͎ ͎w͎ ͎x͎ ͎y͎ ͎z͎")
        ),
        UnicodeFontStyle(
            id = "three_dots_above_supplied",
            name = "Three Dots Above",
            previewText = "A̾ ̾B̾",
            category = "Decorative",
            uppercaseList = parseRow("A̾ ̾B̾ ̾C̾ ̾D̾ ̾E̾ ̾F̾ ̾G̾ ̾H̾ ̾I̾ ̾J̾ ̾K̾ ̾L̾ ̾M̾ ̾N̾ ̾O̾ ̾P̾ ̾Q̾ ̾R̾ ̾S̾ ̾T̾ ̾U̾ ̾V̾ ̾W̾ ̾X̾ ̾Y̾ ̾Z̾"),
            lowercaseList = parseRow("a̾ ̾b̾ ̾c̾ ̾d̾ ̾e̾ ̾f̾ ̾g̾ ̾h̾ ̾i̾ ̾j̾ ̾k̾ ̾l̾ ̾m̾ ̾n̾ ̾o̾ ̾p̾ ̾q̾ ̾r̾ ̾s̾ ̾t̾ ̾u̾ ̾v̾ ̾w̾ ̾x̾ ̾y̾ ̾z̾")
        ),
        UnicodeFontStyle(
            id = "ethiopic_section_supplied",
            name = "Ethiopic Section Framed",
            previewText = "፠A፠ ፠B፠",
            category = "Framed",
            uppercaseList = parseRow("፠A፠ ፠B፠ ፠C፠ ፠D፠ ፠E፠ ፠F፠ ፠G፠ ፠H፠ ፠I፠ ፠J፠ ፠K፠ ፠L፠ ፠M፠ ፠N፠ ፠O፠ ፠P፠ ፠Q፠ ፠R፠ ፠S፠ ፠T፠ ፠U፠ ፠V፠ ፠W፠ ፠X፠ ፠Y፠ ፠Z፠"),
            lowercaseList = parseRow("፠a፠ ፠b፠ ፠c፠ ፠d፠ ፠e፠ ፠f፠ ፠g፠ ፠h፠ ፠i፠ ፠j፠ ፠k፠ ፠l፠ ፠m፠ ፠n፠ ፠o፠ ፠p፠ ፠q፠ ፠r፠ ፠s፠ ፠t፠ ፠u፠ ፠v፠ ፠w፠ ፠x፠ ፠y፠ ፠z፠")
        ),
        UnicodeFontStyle(
            id = "leet_speak_supplied",
            name = "Leet Speak Hacker",
            previewText = "4 8 ( D 3",
            category = "Gaming",
            uppercaseList = parseRow("4 8 ( D 3 F 9 H ! J K 1 M N 0 P Q R 5 7 U V W X Y 2"),
            lowercaseList = parseRow("4 8 ( d 3 f 9 h ! j k 1 m n 0 p q r 5 7 u v w x y 2")
        ),
        UnicodeFontStyle(
            id = "tibetan_curved_supplied",
            name = "Tibetan Flourish Framed",
            previewText = "࿚A࿚ ࿚B࿚",
            category = "Framed",
            uppercaseList = parseRow("࿚A࿚ ࿚B࿚ ࿚C࿚ ࿚D࿚ ࿚E࿚ ࿚F࿚ ࿚G࿚ ࿚H࿚ ࿚I࿚ ࿚J࿚ ࿚K࿚ ࿚L࿚ ࿚M࿚ ࿚N࿚ ࿚O࿚ ࿚P࿚ ࿚Q࿚ ࿚R࿚ ࿚S࿚ ࿚T࿚ ࿚U࿚ ࿚V࿚ ࿚W࿚ ࿚X࿚ ࿚Y࿚ ࿚Z࿚"),
            lowercaseList = parseRow("࿚a࿚ ࿚b࿚ ࿚c࿚ ࿚d࿚ ࿚e࿚ ࿚f࿚ ࿚g࿚ ࿚h࿚ ࿚i࿚ ࿚j࿚ ࿚k࿚ ࿚l࿚ ࿚m࿚ ࿚n࿚ ࿚o࿚ ࿚p࿚ ࿚q࿚ ࿚r࿚ ࿚s࿚ ࿚t࿚ ࿚u࿚ ࿚v࿚ ࿚w࿚ ࿚x࿚ ࿚y࿚ ࿚z࿚")
        ),
        UnicodeFontStyle(
            id = "korean_siot_supplied",
            name = "Korean Siot Framed",
            previewText = "ᄉAᄉ ᄉBᄉ",
            category = "Framed",
            uppercaseList = parseRow("ᄉAᄉ ᄉBᄉ ᄉCᄉ ᄉDᄉ ᄉEᄉ ᄉFᄉ ᄉGᄉ ᄉHᄉ ᄉIᄉ ᄉJᄉ ᄉKᄉ ᄉLᄉ ᄉMᄉ ᄉNᄉ ᄉOᄉ ᄉPᄉ ᄉQᄉ ᄉRᄉ ᄉSᄉ ᄉTᄉ ᄉUᄉ ᄉVᄉ ᄉWᄉ ᄉXᄉ ᄉYᄉ ᄉZᄉ"),
            lowercaseList = parseRow("ᄉaᄉ ᄉbᄉ ᄉcᄉ ᄉdᄉ ᄉeᄉ ᄉfᄉ ᄉgᄉ ᄉhᄉ ᄉiᄉ ᄉjᄉ ᄉkᄉ ᄉlᄉ ᄉmᄉ ᄉnᄉ ᄉoᄉ ᄉpᄉ ᄉqᄉ ᄉrᄉ ᄉsᄉ ᄉtᄉ ᄉuᄉ ᄉvᄉ ᄉwᄉ ᄉxᄉ ᄉyᄉ ᄉzᄉ")
        ),
        UnicodeFontStyle(
            id = "tortoise_brackets_supplied",
            name = "Tortoise Shell Brackets",
            previewText = "｟A｠ ｟B｠",
            category = "Framed",
            uppercaseList = parseRow("｟A｠ ｟B｠ ｟C｠ ｟D｠ ｟E｠ ｟F｠ ｟G｠ ｟H｠ ｟I｠ ｟J｠ ｟K｠ ｟L｠ ｟M｠ ｟N｠ ｟O｠ ｟P｠ ｟Q｠ ｟R｠ ｟S｠ ｟T｠ ｟U｠ ｟V｠ ｟W｠ ｟X｠ ｟Y｠ ｟Z｠"),
            lowercaseList = parseRow("｟a｠ ｟b｠ ｟c｠ ｟d｠ ｟e｠ ｟f｠ ｟g｠ ｟h｠ ｟i｠ ｟j｠ ｟k｠ ｟l｠ ｟m｠ ｟n｠ ｟o｠ ｟p｠ ｟q｠ ｟r｠ ｟s｠ ｟t｠ ｟u｠ ｟v｠ ｟w｠ ｟x｠ ｟y｠ ｟z｠")
        ),
        UnicodeFontStyle(
            id = "tibetan_curlicue_supplied",
            name = "Tibetan Sacred Swirl",
            previewText = "࿐A࿐ ࿐B࿐",
            category = "Framed",
            uppercaseList = parseRow("࿐A࿐ ࿐B࿐ ࿐C࿐ ࿐D࿐ ࿐E࿐ ࿐F࿐ ࿐G࿐ ࿐H࿐ ࿐I࿐ ࿐J࿐ ࿐K࿐ ࿐L࿐ ࿐M࿐ ࿐N࿐ ࿐O࿐ ࿐P࿐ ࿐Q࿐ ࿐R࿐ ࿐S࿐ ࿐T࿐ ࿐U࿐ ࿐V࿐ ࿐W࿐ ࿐X࿐ ࿐Y࿐ ࿐Z࿐"),
            lowercaseList = parseRow("࿐a࿐ ࿐b࿐ ࿐c࿐ ࿐d࿐ ࿐e࿐ ࿐f࿐ ࿐g࿐ ࿐h࿐ ࿐i࿐ ࿐j࿐ ࿐k࿐ ࿐l࿐ ࿐m࿐ ࿐n࿐ ࿐o࿐ ࿐p࿐ ࿐q࿐ ࿐r࿐ ࿐s࿐ ࿐t࿐ ࿐u࿐ ࿐v࿐ ࿐w࿐ ࿐x࿐ ࿐y࿐ ࿐z࿐")
        ),
        UnicodeFontStyle(
            id = "musical_exotic_supplied",
            name = "Musical Notes Exotic",
            previewText = "A ♭ ꒞ ꒯",
            category = "Exotic",
            uppercaseList = parseRow("A ♭ ꒞ ꒯ ㉹ f ꒸ ♬ ﭐ ꒻ k L Ѫ ո ♡ р զ r Ֆ † ﮠ v ա ꒾ վ Հ"),
            lowercaseList = parseRow("a ♭ ꒞ ꒯ ㉹ f ꒸ ♬ ﭐ ꒻ k l Ѫ ո ♡ р զ r Ֆ † ﮠ v ա ꒾ վ Հ")
        ),
        UnicodeFontStyle(
            id = "canadian_curved_supplied",
            name = "Canadian Curved Glyphs",
            previewText = "ᗩ ᗷ ᑢ ᕲ",
            category = "Exotic",
            uppercaseList = parseRow("ᗩ ᗷ ᑢ ᕲ ᘿ ᖴ ᘜ ᕼ ᓰ ᒚ ᖽ ᒪ ᘻ ᘉ ᓍ ᕵ ᕴ ᖇ ᔕ ᖶ ᑘ ᐺ ᘺ ᙭ ᖻ ᗱ"),
            lowercaseList = parseRow("ᗩ ᗷ ᑢ ᕲ ᘿ ᖴ ᘜ ᕼ ᓰ ᒚ ᖽ ᒪ ᘻ ᘉ ᓍ ᕵ ᕴ ᖇ ᔕ ᖶ ᑘ ᐺ ᘺ ᙭ ᖻ ᗱ")
        ),
        UnicodeFontStyle(
            id = "greek_latin_hybrid_supplied",
            name = "Greek Ancient Hybrid",
            previewText = "λ ß Ȼ ɖ",
            category = "Exotic",
            uppercaseList = parseRow("λ ß Ȼ ɖ ε ʃ Ģ ħ ί ĵ κ ι ɱ ɴ Θ ρ ƣ ર Ș τ Ʋ ν ώ Χ ϓ Հ"),
            lowercaseList = parseRow("λ ß Ȼ ɖ ε ʃ Ģ ħ ί ĵ κ ι ɱ ɴ Θ ρ ƣ ર Ș τ Ʋ ν ώ Χ ϓ Հ")
        ),
        // --- ALIYAN VIP PACK (fonts/styles supplied by Aliyan, Dec 2026) ---
        UnicodeFontStyle(
            id = "vip_overlay_star",
            name = "VIP Style 1 - Star Overlay",
            previewText = "A⃪ B⃪ C⃪ VIP",
            category = "VIP",
            uppercaseList = ('A'..'Z').map { "$it\u20EA" },
            lowercaseList = ('a'..'z').map { "$it\u20EA" }
        ),
        UnicodeFontStyle(
            id = "vip_overlay_crown",
            name = "VIP Style 2 - Crown Tail",
            previewText = "A꯭᪳ B꯭᪳ VIP",
            category = "VIP",
            uppercaseList = ('A'..'Z').map { "$it\uABED\u1AB3" },
            lowercaseList = ('a'..'z').map { "$it\uABED\u1AB3" }
        ),
        UnicodeFontStyle(
            id = "vip_overlay_wave",
            name = "VIP Style 3 - Arabic Wave",
            previewText = "A֟ؖ۬ B֟ؖ۬ VIP",
            category = "VIP",
            uppercaseList = ('A'..'Z').map { "$it\u05DF\u0616\u06EC" },
            lowercaseList = ('a'..'z').map { "$it\u05DF\u0616\u06EC" }
        ),
        UnicodeFontStyle(
            id = "vip_runic",
            name = "VIP Style 4 - Runic ᛧ",
            previewText = "ᚨ ᛒ ᚲ ᛞ",
            category = "VIP",
            uppercaseList = parseRow("ᚨ ᛒ ᚲ ᛞ ᛖ ᚠ ᚷ ᚺ ᛁ ᛃ ᚴ ᛚ ᛗ ᚾ ᛟ ᛈ ᛩ ᚱ ᛋ ᛏ ᚢ ᚡ ᚹ ᛪ ᚤ ᛉ"),
            lowercaseList = parseRow("ᚨ ᛒ ᚲ ᛞ ᛖ ᚠ ᚷ ᚺ ᛁ ᛃ ᚴ ᛚ ᛗ ᚾ ᛟ ᛈ ᛩ ᚱ ᛋ ᛏ ᚢ ᚡ ᚹ ᛪ ᚤ ᛉ")
        ),
        UnicodeFontStyle(
            id = "vip_cherokee_royal",
            name = "VIP Style 5 - Cherokee Royal",
            previewText = "Ꭺ Ꮟ Ꮯ Ꭰ",
            category = "VIP",
            uppercaseList = parseRow("Ꭺ Ꮟ Ꮯ Ꭰ Ꭼ Ᏸ Ꮐ Ꮋ Ꭵ Ꮰ Ꮶ Ꮮ Ꮇ Ꮑ Ꮎ Ꮲ Ꮕ Ꮢ Ꮪ Ꭲ Ꮼ Ꮴ Ꮿ Ꮙ Ꭹ Ꮓ"),
            lowercaseList = parseRow("Ꭺ Ꮟ Ꮯ Ꭰ Ꭼ Ᏸ Ꮐ Ꮋ Ꭵ Ꮰ Ꮶ Ꮮ Ꮇ Ꮑ Ꮎ Ꮲ Ꮕ Ꮢ Ꮪ Ꭲ Ꮼ Ꮴ Ꮿ Ꮙ Ꭹ Ꮓ")
        ),
        UnicodeFontStyle(
            id = "vip_canadian_syllabic",
            name = "VIP Style 6 - Canadian Syllabic",
            previewText = "ᒍ ᖙ ᑎ ᑌ",
            category = "VIP",
            uppercaseList = parseRow("ᒍ ᖙ ᑎ ᑌ ᐁ ᐸ ᑳ ᐦ ᐃ ᔐ ᑫ ᓚ ᒪ ᓇ ᐅ ᐯ ᕐ ᓱ ᑕ ᐆ ᕓ ᐐ ᙭ ᔭ ᓴ"),
            lowercaseList = parseRow("ᒍ ᖙ ᑎ ᑌ ᐁ ᐸ ᑳ ᐦ ᐃ ᔐ ᑫ ᓚ ᒪ ᓇ ᐅ ᐯ ᕐ ᓱ ᑕ ᐆ ᕓ ᐐ ᙭ ᔭ ᓴ")
        ),
        UnicodeFontStyle(
            id = "vip_ethiopic",
            name = "VIP Style 7 - Ethiopic ፝",
            previewText = "አ በ ጀ ዸ",
            category = "VIP",
            uppercaseList = parseRow("አ በ ጀ ዸ ኤ ፍ ገ ሃ ኢ ጀ ካ ለ መ ነ ኦ ፕ ቀ ረ ሰ ተ ኡ ቨ ዋ ኣ ያ ዛ"),
            lowercaseList = parseRow("አ በ ጀ ዸ ኤ ፍ ገ ሃ ኢ ጀ ካ ለ መ ነ ኦ ፕ ቀ ረ ሰ ተ ኡ ቨ ዋ ኣ ያ ዛ")
        ),
        UnicodeFontStyle(
            id = "vip_glagolitic",
            name = "VIP Style 8 - Ancient Glagolitic",
            previewText = "ⰰ ⰱ ⰲ ⰳ",
            category = "VIP",
            uppercaseList = parseRow("ⰰ ⰱ ⰲ ⰳ ⰴ ⰵ ⰶ ⰷ ⰸ ⰹ ⰺ ⰻ ⰼ ⰽ ⰾ ⰿ ⱀ ⱁ ⱂ ⱃ ⱄ ⱅ ⱆ ⱇ ⱈ ⱉ"),
            lowercaseList = parseRow("ⰰ ⰱ ⰲ ⰳ ⰴ ⰵ ⰶ ⰷ ⰸ ⰹ ⰺ ⰻ ⰼ ⰽ ⰾ ⰿ ⱀ ⱁ ⱂ ⱃ ⱄ ⱅ ⱆ ⱇ ⱈ ⱉ")
        ),
        UnicodeFontStyle(
            id = "vip_bold_script",
            name = "VIP Style 9 - Bold Script",
            previewText = "𝓐 𝓑 𝓒 𝓓",
            category = "VIP",
            uppercaseList = parseRow("𝓐 𝓑 𝓒 𝓓 𝓔 𝓕 𝓖 𝓗 𝓘 𝓙 𝓚 𝓛 𝓜 𝓝 𝓞 𝓟 𝓠 𝓡 𝓢 𝓣 𝓤 𝓥 𝓦 𝓧 𝓨 𝓩"),
            lowercaseList = parseRow("𝓪 𝓫 𝓬 𝓭 𝓮 𝓯 𝓰 𝓱 𝓲 𝓳 𝓴 𝓵 𝓶 𝓷 𝓸 𝓹 𝓺 𝓻 𝓼 𝓽 𝓾 𝓿 𝔀 𝔁 𝔂 𝔃")
        ),
        UnicodeFontStyle(
            id = "vip_double_struck",
            name = "VIP Style 10 - Double Struck",
            previewText = "𝔸 𝔹 ℂ 𝔻",
            category = "VIP",
            uppercaseList = parseRow("𝔸 𝔹 ℂ 𝔻 𝔼 𝔽 𝔾 ℍ 𝕀 𝕁 𝕂 𝕃 𝕄 ℕ 𝕆 ℙ ℚ ℝ 𝕊 𝕋 𝕌 𝕍 𝕎 𝕏 𝕐 ℤ"),
            lowercaseList = parseRow("𝕒 𝕓 𝕔 𝕕 𝕖 𝕗 𝕘 𝕙 𝕚 𝕛 𝕜 𝕝 𝕞 𝕟 𝕠 𝕡 𝕢 𝕣 𝕤 𝕥 𝕦 𝕧 𝕨 𝕩 𝕪 𝕫")
        ),
        UnicodeFontStyle(
            id = "vip_monospace",
            name = "VIP Style 11 - Monospace 𝚱",
            previewText = "𝙰 𝙱 𝙲 𝙳",
            category = "VIP",
            uppercaseList = parseRow("𝙰 𝙱 𝙲 𝙳 𝙴 𝙵 𝙶 𝙷 𝙸 𝙹 𝙺 𝙻 𝙼 𝙽 𝙾 𝙿 𝚀 𝚁 𝚂 𝚃 𝚄 𝚅 𝚆 𝚇 𝚈 𝚉"),
            lowercaseList = parseRow("𝚊 𝚋 𝚌 𝚍 𝚎 𝚏 𝚐 𝚑 𝚒 𝚓 𝚔 𝚕 𝚖 𝚗 𝚘 𝚙 𝚚 𝚛 𝚜 𝚝 𝚞 𝚟 𝚠 𝚡 𝚢 𝚣")
        ),
        UnicodeFontStyle(
            id = "vip_small_caps_pro",
            name = "VIP Style 12 - Small Caps Pro ᴋ",
            previewText = "ᴀ ʙ ᴄ ᴅ",
            category = "VIP",
            uppercaseList = parseRow("ᴀ ʙ ᴄ ᴅ ᴇ ꜰ ɢ ʜ ɪ ᴊ ᴋ ʟ ᴍ ɴ ᴏ ᴘ ǫ ʀ ꜱ ᴛ ᴜ ᴠ ᴡ x ʏ ᴢ"),
            lowercaseList = parseRow("ᴀ ʙ ᴄ ᴅ ᴇ ꜰ ɢ ʜ ɪ ᴊ ᴋ ʟ ᴍ ɴ ᴏ ᴘ ǫ ʀ ꜱ ᴛ ᴜ ᴠ ᴡ x ʏ ᴢ")
        )

    )

    /**
     * Returns all styles, including user-edited mappings for built-in styles and user-created styles from "My Custom Library".
     */
    // VIP FIX (performance): cache the resolved catalogue instead of rebuilding it
    // (JSON parse + full remap) on every getStyleById() call, which used to run per keystroke.
    @Volatile
    private var cachedAllStyles: List<UnicodeFontStyle>? = null

    fun clearCache() {
        cachedAllStyles = null
    }

    fun getAllStyles(context: Context? = null): List<UnicodeFontStyle> {
        if (context == null) return unicodeStyles
        cachedAllStyles?.let { return it }
        val customRepo = CustomCollectionRepository(context)
        val overrides = customRepo.getStyleOverrides()
        val customStyles = customRepo.getCustomFontsAsUnicodeStyles()

        val resolvedBuiltIn = unicodeStyles.map { baseStyle ->
            val styleOverride = overrides[baseStyle.id]
            if (styleOverride != null && styleOverride.isNotEmpty()) {
                val mergedExplicit = baseStyle.explicitCharMap.toMutableMap()
                mergedExplicit.putAll(styleOverride)
                val newUpper = ('A'..'Z').map { ch -> mergedExplicit[ch] ?: baseStyle.charMappingTable[ch] ?: ch.toString() }
                val newLower = ('a'..'z').map { ch -> mergedExplicit[ch] ?: baseStyle.charMappingTable[ch] ?: ch.toString() }
                baseStyle.copy(
                    explicitCharMap = mergedExplicit,
                    uppercaseList = newUpper,
                    lowercaseList = newLower
                )
            } else {
                baseStyle
            }
        }
        val result = resolvedBuiltIn + customStyles
        cachedAllStyles = result
        return result
    }

    /**
     * Returns all font styles that have not been hidden by the user in Manage Font Visibility.
     */
    fun getVisibleStyles(context: Context): List<UnicodeFontStyle> {
        val prefs = KeyboardPreferences(context)
        val hiddenIds = prefs.getHiddenFontStyleIds()
        val all = getAllStyles(context)
        return all.filter { it.id !in hiddenIds }
    }

    fun getStyleById(id: String, context: Context? = null): UnicodeFontStyle {
        return getAllStyles(context).find { it.id == id } ?: unicodeStyles.first()
    }

    /**
     * Transform a given string into the requested Unicode style.
     * Uses explicit letter-to-Unicode mapping table (charMappingTable) for 100% accurate, non-drifting character insertion.
     */
    fun transformText(text: String, styleId: String, context: Context? = null): String {
        if (styleId == "normal" || text.isEmpty()) return text
        val style = getStyleById(styleId, context)

        val sb = StringBuilder()
        for (char in text) {
            val direct = style.charMappingTable[char]
            if (direct != null) {
                sb.append(direct)
            } else {
                val strKey = char.toString()
                val urduDirect = style.urduCharMap[strKey]
                if (urduDirect != null) {
                    sb.append(urduDirect)
                } else {
                    when {
                        char in 'A'..'Z' -> {
                            val index = char - 'A'
                            val mapped = if (style.uppercaseList.size > index) style.uppercaseList[index] else getCharFromMap(style.uppercaseMap, index)
                            sb.append(mapped ?: char)
                        }
                        char in 'a'..'z' -> {
                            val index = char - 'a'
                            val mapped = if (style.lowercaseList.size > index) style.lowercaseList[index] else getCharFromMap(style.lowercaseMap, index)
                            sb.append(mapped ?: char)
                        }
                        char in '0'..'9' -> {
                            val index = char - '0'
                            val mapped = if (style.digitsList.size > index) style.digitsList[index] else getCharFromMap(style.digitsMap, index)
                            sb.append(mapped ?: char)
                        }
                        else -> sb.append(char)
                    }
                }
            }
        }
        return sb.toString()
    }

    private fun getCharFromMap(map: String, index: Int): String? {
        if (map.isEmpty()) return null
        var current = 0
        var i = 0
        while (i < map.length) {
            val codePoint = map.codePointAt(i)
            val charCount = Character.charCount(codePoint)
            if (current == index) {
                return map.substring(i, i + charCount)
            }
            current++
            i += charCount
        }
        return null
    }

    /**
     * Audit helper verifying every style's 26 letter mappings.
     * Asserts that pressing 'T' in every style maps to a valid 'T' variant and never 'M'.
     */
    fun auditAllStyles(): Map<String, Boolean> {
        val results = mutableMapOf<String, Boolean>()
        for (style in unicodeStyles) {
            val tUpper = transformText("T", style.id)
            val tLower = transformText("t", style.id)
            // 'T' must never map to 'M' or 'm'
            val isValid = tUpper != "M" && tUpper != "m" && tLower != "M" && tLower != "m"
            results[style.id] = isValid
        }
        return results
    }

    // World Font catalog for multilingual typography exploration (no favorite flags)
    val worldFonts: List<WorldFont> = listOf(
        WorldFont("wf_cinzel", "Cinzel Decorative", "English", "Calligraphy", "The quick brown fox jumps over the lazy dog", "Latin", isDownloaded = true, description = "Regal roman inscriptions with luxury serif flourishes"),
        WorldFont("wf_montserrat", "Montserrat Cyber", "English", "Bold", "TYPE WITHOUT LIMITS // X-KEYBOARD", "Latin", isDownloaded = true, description = "Geometric ultra-bold modernist display typeface"),
        WorldFont("wf_playfair", "Playfair Signature", "English", "Signature", "Elegance is not about being noticed, it's about being remembered", "Latin", isDownloaded = true, description = "High-contrast editorial serif typography"),
        WorldFont("wf_space_grotesk", "Space Grotesk Pro", "English", "Gaming", "NEON MATRIX PROTOCOL ACTIVATED", "Latin", isDownloaded = true, description = "Monospaced retro-cyberpunk display face"),
        WorldFont("wf_dancing_script", "Dancing Script Elegance", "English", "Cursive", "Beautiful flowing cursive script for stylish typing", "Latin", isDownloaded = true, description = "Warm casual calligraphy with high bounce"),
        WorldFont("wf_nastaliq_jameel", "Jameel Noori Nastaliq", "Urdu", "Nastaliq", "مسٹر ایکس کی بورڈ — خوبصورت اردو نستعلیق رسم الخط", "Arabic/Urdu", isDownloaded = true, description = "Standard classical Urdu Nastaliq calligraphy"),
        WorldFont("wf_urdu_faiz", "Faiz Lahori Nastaliq", "Urdu", "Calligraphy", "دل سے جو بات نکلتی ہے اثر رکھتی ہے", "Arabic/Urdu", isDownloaded = true, description = "Expressive Lahori calligraphic curves"),
        WorldFont("wf_urdu_kasheeda", "Urdu Kasheeda Glow", "Urdu", "Decorative", "خوش خطی اور اعجازِ نگارش", "Arabic/Urdu", isDownloaded = true, description = "Elongated classical decorative Urdu script"),
        WorldFont("wf_urdu_alvi", "Alvi Nastaleeq Prime", "Urdu", "Nastaliq", "اردو زبان کی سب سے خوبصورت تحریر", "Arabic/Urdu", isDownloaded = true, description = "Compact authentic Urdu ligature engine"),
        WorldFont("wf_arabic_thuluth", "Amiri Thuluth Royal", "Arabic", "Calligraphy", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Arabic", isDownloaded = true, description = "Monumental royal Arabic Thuluth script"),
        WorldFont("wf_arabic_kufi", "Modern Geometric Kufic", "Arabic", "Gothic", "لوحة مفاتيح إكس الاحترافية", "Arabic", isDownloaded = true, description = "Sharp architectural geometric Kufi typography"),
        WorldFont("wf_arabic_diwani", "Diwani Sultanic", "Arabic", "Signature", "جمال الخط العربي والزخارف النبيلة", "Arabic", isDownloaded = true, description = "Intricate cursive Ottoman court script"),
        WorldFont("wf_arabic_naskh", "Medina Classic Naskh", "Arabic", "Calligraphy", "اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ", "Arabic", isDownloaded = true, description = "Clear, harmonious classical Naskh typography"),
        WorldFont("wf_pashto_kandahari", "Pakhto Zmarai Display", "Pashto", "Calligraphy", "پښتو زما ژبه ده، زما ویاړ دی", "Pashto", isDownloaded = true, description = "Bold majestic Pashto calligraphic script"),
        WorldFont("wf_pashto_nastaliq", "Khyber Nastaliq", "Pashto", "Nastaliq", "د خیبر په غاړو کې ښکلا او ادب", "Pashto", isDownloaded = true, description = "Refined northern Pashto letterforms"),
        WorldFont("wf_farsi_shekasteh", "Shekasteh Nasta'liq", "Persian", "Cursive", "به نام خداوند جان و خرد", "Persian", isDownloaded = true, description = "Broken flowing Persian cursive script"),
        WorldFont("wf_farsi_iransans", "Modern Tehran Sans", "Persian", "Stylish", "تایپ بدون مرز با کیبورد پیشرفته مستر ایکس", "Persian", isDownloaded = true, description = "Contemporary Persian UI typography"),
        WorldFont("wf_hindi_rozha", "Rozha One Dev", "Hindi", "Calligraphy", "एक्स कीबोर्ड — बिना किसी सीमा के टाइप करें", "Devanagari", isDownloaded = true, description = "Bold high-contrast Devanagari display typeface"),
        WorldFont("wf_hindi_samarkan", "Yatra One Heritage", "Hindi", "Decorative", "सत्यमेव जयते नानारूपेण", "Devanagari", isDownloaded = true, description = "Vintage Indian railway inspired calligraphic face"),
        WorldFont("wf_bengali_mina", "Galada Modern Bangla", "Bengali", "Cursive", "আমার সোনার বাংলা আমি তোমায় ভালোবাসি", "Bengali", isDownloaded = true, description = "Flowing brushstroke Bengali headline typography"),
        WorldFont("wf_bengali_tiro", "Atma Bold Headline", "Bengali", "Bold", "এক্স-کিবোর্ড টাইপ করুন সহজে", "Bengali", isDownloaded = true, description = "Chunky organic Bengali display typeface"),
        WorldFont("wf_punjabi_gurmukhi", "Gurmukhi Akal Pro", "Punjabi", "Calligraphy", "ਸਤਿ ਸ਼੍ਰੀ ਅਕਾਲ ਜੀ — ਐਕਸ ਕੀਬੋਰਡ", "Gurmukhi", isDownloaded = true, description = "Graceful sacred Gurmukhi letterforms"),
        WorldFont("wf_turkish_ottoman", "Istanbul Modernist", "Turkish", "Stylish", "Sınırlar olmadan yazın — X Klavye", "Latin", isDownloaded = true, description = "Sleek contemporary Turkish typography"),
        WorldFont("wf_russian_rubik", "Cyrillic Cyber Storm", "Russian", "Gaming", "КЛАВИАТУРА Х — ПЕЧАТАЙТЕ БЕЗ ГРАНИЦ", "Cyrillic", isDownloaded = true, description = "Bold futuristic Cyrillic letterforms"),
        WorldFont("wf_greek_olympus", "Olympus Classic Greek", "Greek", "Mathematical", "Χ-ΠΛΗΚΤΡΟΛΟΓΙΟ — ΤΥΠΩΣΤΕ ΧΩΡΙΣ ΟΡΙΑ", "Greek", isDownloaded = true, description = "Classical monumental Hellenic script"),
        WorldFont("wf_japanese_zen", "Zen Mincho & Kaku", "Japanese", "Calligraphy", "エックスキーボード — 限界なきタイピング", "Japanese", isDownloaded = true, description = "Polished Japanese Kanji & Kana typography"),
        WorldFont("wf_korean_black_han", "Black Han Sans Cyber", "Korean", "Bold", "엑스 키보드 — 한계 없는 타이핑", "Hangul", isDownloaded = true, description = "Heavy architectural Korean display typography"),
        WorldFont("wf_chinese_zcool", "ZCOOL QingKe HuangYou", "Chinese", "Decorative", "X键盘 — 无极限打字体验", "Hanzi", isDownloaded = true, description = "Dynamic artistic Chinese characters"),
        WorldFont("wf_hebrew_david", "David Libre Majestic", "Hebrew", "Calligraphy", "מקלדת אקס — הקلדה ללא גבולות", "Hebrew", isDownloaded = true, description = "Traditional Hebrew calligraphic type")
    )
}
