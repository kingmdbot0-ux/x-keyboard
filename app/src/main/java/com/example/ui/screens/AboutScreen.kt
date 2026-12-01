package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.XLogoImage
import com.example.ui.theme.*

data class AboutTranslation(
    val title: String,
    val subtitle: String,
    val developerTag: String,
    val storyHeadline: String,
    val storyBody: String,
    val missionTitle: String,
    val missionBody: String,
    val pillar1Title: String,
    val pillar1Desc: String,
    val pillar2Title: String,
    val pillar2Desc: String,
    val pillar3Title: String,
    val pillar3Desc: String,
    val pillar4Title: String,
    val pillar4Desc: String,
    val footerQuote: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf("English") }

    val translations = mapOf(
        "English" to AboutTranslation(
            title = "MR X — DEVELOPER & CREATOR",
            subtitle = "X-KEYBOARD — TYPE WITHOUT LIMITS",
            developerTag = "Crafted with passion by MR X ❤️",
            storyHeadline = "The Genesis of X-KEYBOARD",
            storyBody = "X-KEYBOARD was forged from a desire to break the boundaries of conventional mobile typing. Born from late-night coding sessions and an obsession with futuristic cyber aesthetics, MR X set out to build an input system where typing is not just utility, but an art form of personal expression.",
            missionTitle = "The MR X Philosophy",
            missionBody = "Every key pressed should feel tactile, responsive, and visually mesmerizing. Mobile keyboards should empower creators, writers, poets, and gamers to express their identity through dynamic typography, translucent glass, and unbreakable privacy.",
            pillar1Title = "Cyber Aesthetic Architecture",
            pillar1Desc = "Pioneering translucent cyber glass, 3D bubble depth, and reactive neon lighting inside an ultra-responsive native Android IME.",
            pillar2Title = "Zero-Surveillance Privacy",
            pillar2Desc = "Your thoughts belong to you. X-KEYBOARD operates offline with real-time Privacy Shield that suspends logging on sensitive fields.",
            pillar3Title = "Infinite Typography",
            pillar3Desc = "63+ Unicode fonts, complete character mapping, Urdu Nastaliq styling, and global script versatility at your fingertips.",
            pillar4Title = "Limitless Customization",
            pillar4Desc = "Over 1,000 key shapes, animated shaders, personal custom key editor, and sound effects tuned for satisfying tactile feedback.",
            footerQuote = "\"Technology without passion is just silicon. We build for those who dare to stand out.\"\n— MR X"
        ),
        "Urdu (اردو)" to AboutTranslation(
            title = "مسٹر ایکس — ڈیولپر اور خالق",
            subtitle = "ایکس کی بورڈ — بے حد ٹائپنگ کا سفر",
            developerTag = "مسٹر ایکس کی محبت اور لگن سے تیار کردہ ❤️",
            storyHeadline = "ایکس کی بورڈ کا آغاز",
            storyBody = "ایکس کی بورڈ روایتی موبائل ٹائپنگ کی حدود توڑنے کے وژن کے تحت تخلیق کیا گیا۔ مسٹر ایکس نے سائبر جمالیات اور اردو و عالمی فونٹس کے سنگم سے ایسا جدید کی بورڈ بنایا جو خوبصورتی اور تیز ترین رفتار کا بے مثال شاہکار ہے۔",
            missionTitle = "مسٹر ایکس کا فلسفہ",
            missionBody = "ہر کلک پر خوبصورت ردعمل، شیشے جیسا جدید ڈیزائن اور مکمل رازداری۔ ہم موبائل ٹائپنگ کو صرف ایک ضرورت نہیں بلکہ خود اظہار کا فن بناتے ہیں۔",
            pillar1Title = "سائبر گلاس ٹیکنالوجی",
            pillar1Desc = "جدید شفاف گلاس، تھری ڈی ببل اثرات اور نیون لائٹس کا شاندار امتزاج۔",
            pillar2Title = "مکمل رازداری کا تحفظ",
            pillar2Desc = "آپ کے الفاظ صرف آپ کے ہیں۔ پاس ورڈ اور حساس فیلڈز پر مکمل خودکار پرائیویسی شیلڈ۔",
            pillar3Title = "بے شمار فونٹس اور کیریکٹرز",
            pillar3Desc = "63 سے زائد خوبصورت فونٹس، مکمل اردو و نستعلیق سپورٹ اور یونیکوڈ کریکٹرز۔",
            pillar4Title = "لامحدود تبدیلیاں",
            pillar4Desc = "1,000 سے زائد کیز ڈیزائنز، اینیمیٹڈ وال پیپرز اور ذاتی کیز بنانے کی سہولت۔",
            footerQuote = "\"جنون کے بغیر ٹیکنالوجی بے روح ہے۔ ہم ان کے لیے بناتے ہیں جو منفرد نظر آنا چاہتے ہیں۔\"\n— مسٹر ایکس"
        ),
        "Hindi (हिंदी)" to AboutTranslation(
            title = "मिस्टर एक्स — डेवलपर और निर्माता",
            subtitle = "एक्स-कीबोर्ड — सीमाहीन टाइपिंग",
            developerTag = "मिस्टर एक्स द्वारा प्यार और जुनून से निर्मित ❤️",
            storyHeadline = "एक्स-कीबोर्ड की शुरुआत",
            storyBody = "एक्स-कीबोर्ड पारंपरिक मोबाइल टाइपिंग की सीमाओं को पार करने के लिए बनाया गया है। मिस्टर एक्स का लक्ष्य एक ऐसा कीबोर्ड बनाना था जो कला, गति और साइबर डिज़ाइन का अद्भुत मेल हो।",
            missionTitle = "मिस्टर एक्स का विज़न",
            missionBody = "हर एक की-प्रेस एक आनंददायक अनुभव होना चाहिए। पारदर्शी ग्लास, आकर्षक टाइपोग्राफी और मजबूत प्राइवेसी के साथ आपकी डिजिटल अभिव्यक्ति।",
            pillar1Title = "साइबर ग्लास डिज़ाइन",
            pillar1Desc = "अल्ट्रा-फास्ट नेटिव इंजन में पारदर्शी ग्लास, 3D बबल और नियॉन इफेक्ट्स।",
            pillar2Title = "100% व्यक्तिगत प्राइवेसी",
            pillar2Desc = "ज़ीरो सर्विलांस और प्राइवेसी शील्ड जो पासवर्ड को पूरी तरह सुरक्षित रखती है।",
            pillar3Title = "असीमित स्टाइलिश फोंट्स",
            pillar3Desc = "63+ स्टाइलिश फोंट्स और एक्सक्लूसिव यूनिकोड सिंबल्स का अनूठा संग्रह।",
            pillar4Title = "कस्टमाइज़ेशन की आज़ादी",
            pillar4Desc = "1,000+ की शेप्स, लाइव एनिमेटेड वॉलपेपर्स और व्यक्तिगत की एडिटर।",
            footerQuote = "\"जुनून के बिना तकनीक अधूरी है। हम उनके लिए बनाते हैं जो सबसे अलग पहचान बनाना चाहते हैं।\"\n— मिस्टर एक्स"
        ),
        "Arabic (العربية)" to AboutTranslation(
            title = "مستر إكس — المطور والمبتكر",
            subtitle = "إكس كيبورد — اكتب بلا حدود",
            developerTag = "صُنع بشغف وإتقان بواسطة مستر إكس ❤️",
            storyHeadline = "بداية إكس كيبورد",
            storyBody = "تم ابتكار إكس كيبورد لكسر قيود الكتابة التقليدية على الهواتف. رؤية مستر إكس جمعت بين جماليات السايبر المستقبلية، الخطوط المتطورة، والسرعة الفائقة.",
            missionTitle = "فلسفة مستر إكس",
            missionBody = "كل ضغطة مفتاح تمثل تجربة تفاعلية فريدة بتأثيرات الزجاج الشفاف وحماية الخصوصية المطلقة.",
            pillar1Title = "تصميم سايبر زجاجي",
            pillar1Desc = "تأثيرات زجاجية ثلاثية الأبعاد ونيون متفاعل مع سرعة استجابة مذهلة.",
            pillar2Title = "خصوصية تامة 100%",
            pillar2Desc = "درع الخصوصية الذكي يعطل أي تسجيل للبيانات في حقول كلمات المرور.",
            pillar3Title = "خطوط ورموز غير محدودة",
            pillar3Desc = "أكثر من 63 نمط خط مميز، دعم كامل للحروف والرموز النادرة.",
            pillar4Title = "تخصيص بلا حدود",
            pillar4Desc = "أكثر من 1,000 شكل للأزرار وخلفيات متحركة تفاعلية.",
            footerQuote = "\"التكنولوجيا بلا شغف مجرد أداة. نحن نبني لمن يجرؤ على التميز.\"\n— مستر إكس"
        )
    )

    val currentContent = translations[selectedLanguage] ?: translations["English"]!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "ABOUT MR X",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlackDeep)
            )
        },
        containerColor = BlackDeep
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp)
        ) {
            // Language Selector Bar
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("English", "Urdu (اردو)", "Hindi (हिंदी)", "Arabic (العربية)").forEach { lang ->
                            val isSelected = selectedLanguage == lang
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) ElectricPurple else Color.Transparent)
                                    .clickable { selectedLanguage = lang }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = lang.split(" ")[0],
                                    color = if (isSelected) Color.White else TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Developer Avatar & Badge
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .border(
                                2.dp,
                                Brush.linearGradient(listOf(ElectricPurple, NeonCyan)),
                                RoundedCornerShape(28.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        XLogoImage(
                            modifier = Modifier.fillMaxSize(),
                            contentDescription = "MR X Logo",
                            shape = RoundedCornerShape(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "MR X",
                        color = TextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = currentContent.developerTag,
                        color = ElectricPurpleLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NeonCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "TYPE WITHOUT LIMITS",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Story Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BlackCard,
                    border = BorderStroke(1.dp, BlackBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                currentContent.storyHeadline,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = currentContent.storyBody,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = BlackBorder, thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                currentContent.missionTitle,
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = currentContent.missionBody,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            // The Four Pillars
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "THE CORE ARCHITECTURE",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    PillarCard(Icons.Default.ColorLens, currentContent.pillar1Title, currentContent.pillar1Desc, ElectricPurple)
                    PillarCard(Icons.Default.Security, currentContent.pillar2Title, currentContent.pillar2Desc, Color(0xFF22C55E))
                    PillarCard(Icons.Default.TextFields, currentContent.pillar3Title, currentContent.pillar3Desc, NeonPink)
                    PillarCard(Icons.Default.Tune, currentContent.pillar4Title, currentContent.pillar4Desc, NeonCyan)
                }
            }

            // Creator Quote Box
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF141422),
                    border = BorderStroke(1.dp, Brush.horizontalGradient(listOf(ElectricPurple.copy(alpha = 0.6f), NeonCyan.copy(alpha = 0.6f)))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentContent.footerQuote,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String, accentColor: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = BlackCard,
        border = BorderStroke(1.dp, BlackBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, color = TextSecondary, fontSize = 12.sp, lineHeight = 18.sp)
            }
        }
    }
}
