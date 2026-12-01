# X-Keyboard VIP — Changelog (Version 2.0-VIP, versionCode 2)

Aliyan ke diye hue fonts/glyphs add kiye, saare barre bugs fix kiye, key styles aur
VIP design lagaya. Neeche har tabdeeli plain zuban mein hai.

## 1. Aliyan ke Fonts & Glyphs (FONTS_FROM_ALIYAN.txt)
- Aliyan ka bheja hua pura stylish Unicode paste `FONTS_FROM_ALIYAN.txt` mein save kar diya gaya hai.
- **12 naye VIP font styles** FontRepository mein add hue (total styles: **63 → 75**), category "VIP":
  1. VIP Style 1 – Star Overlay (har harf par ⃪ wala sajawati nishan)
  2. VIP Style 2 – Crown Tail (꯭᪳ overlay)
  3. VIP Style 3 – Arabic Wave (ؖ۬ overlay)
  4. VIP Style 4 – Runic ᛧ
  5. VIP Style 5 – Cherokee Royal
  6. VIP Style 6 – Canadian Syllabic (ᒍ ᖙ wale glyphs)
  7. VIP Style 7 – Ethiopic ፝
  8. VIP Style 8 – Ancient Glagolitic
  9. VIP Style 9 – Bold Script 𝓐
  10. VIP Style 10 – Double Struck 𝔸
  11. VIP Style 11 – Monospace 𝚱
  12. VIP Style 12 – Small Caps Pro ᴋ (ǫ, ʠ wale variants ke saath)
- Jo glyphs pura A–Z set nahi banate thay, wo zaya nahi hue: **"Aliyan VIP Pack"**
  nayi category Unicode collections mein add hai — ExclusiveUnicodeRepository mein
  ~105 glyphs aur CompleteUnicodeRepository mein 38 glyphs, Unicode Explorer se
  ek ek karke insert kiye ja sakte hain.
- Note: kuch glyphs rare/private-use codepoints hain — har phone par render hona
  font support par hai, ye Android ki hadd hai.

## 2. Bug Fixes
1. **Harf gayab wala bug khatam** — tez typing par dohra harf (hello ka dusra "l")
   45ms debounce ki wajah se ur jata tha; wo rok hata di gayi hai.
2. **Suggestion strip ab asal mein nazar aati hai** — pehle currentWord milta tha
   lekin strip banti hi nahi thi. Ab top bar mein 3 suggestions aati hain, tap
   karne par chal raha lafz replace hokar pura lafz + space lag jata hai.
3. **Double awaaz/vibration khatam** — pehle har key par do jagah se sound aur
   vibration chalti thi (do TTS engines). Ab sirf service ek dafa chalati hai.
   (Note: view wali "speak character" awaaz bhi usi ek-owner rule ke tehat band
   kar di gayi hai.)
4. **Auto-Capitalise kaam karta hai** — jumlay ke pehle harf, aur ". " / "! " /
   "? " ke baad pehla harf khud bara ho jata hai (setting on ho to).
5. **Double Space = Full Stop kaam karta hai** — lafz ke baad do dafa space
   dabane par ". " lag jata hai (setting on ho to). Dono settings pehle likhi
   jati theen lekin parhi kabhi nahi jati theen.
6. **Urdu/Arabic subtype switching theek** — Android ke keyboard picker se Urdu
   ya Arabic chunnay par ab layout asal mein badalta hai.
7. **Typing lag kam** — har keystroke par puri fonts list + JSON parse hota tha;
   ab catalogue cache hota hai (custom fonts badlo to cache khud refresh).
   Keystroke ginti bhi ab har dabao par save nahi hoti — session ke akhir mein
   ek dafa save hoti hai.
8. **Video wallpaper theek** — wallpaper badlo to naya video chalta hai (pehle
   purana hi chalta rehta tha), aur keyboard band ہونے par player release ho
   jata hai (memory leak band).
9. **Wallpaper Zoom/Scale slider ab kaam karta hai** — pehle value save hoti thi
   lekin lagti nahi thi; ab photo aur video dono par scale lagta hai.
10. **Backspace ka composing bug** — har delete par finishComposingText() chalta
    tha jo kuch apps mein text kharab karta tha; hata diya gaya.
11. **Activation Wizard ab asal check karta hai** — FINISH tabhi lagega jab
    keyboard pehle ENABLE aur SELECT dono ho; warna screen par wajah aur
    tareeqa likha aayega. Pehle baghair check ke "setup complete" ho jata tha.
12. **Clipboard saaf** — company ke promotional nakli clips (x-keyboard.ai
    wala samet) hata diye; ab history mein sirf aap ke copy kiye hue clips
    honge, aur limit 50 se zyada kabhi nahi hogi.
13. **Urdu shift row theek** — do duplicate harf (ح، ض) hata kar gumshuda
    ۂ aur ۓ laga diye.
14. **Translator ab asal translate karta hai** — upar text likh kar TRANSLATE
    dabao to free MyMemory API se asal tarjuma aata hai, tap karne par insert
    ho jata hai. Internet na ho to "Offline" likha aayega aur purane quick
    phrases fallback ke tor par maujood hain.
15. **Swipe/Glide Typing — imaandari** — is ka decoder keyboard mein hai hi
    nahi tha, lekin switch jhooti "Enabled" dikhata tha. Ab wahan saaf
    "Coming Soon" likha hai aur switch band hai.

## 3. Key Styles
- **4 naye key shapes**: Pill XL, Square Sharp, Neon Outline, Glass Bubble —
  Key Shape Styles screen ke upar "VIP SHAPES" row se choose kiye ja sakte hain.
- **Asal bara fix**: pehle jo bhi key style choose karte thay, wo save hota tha
  lekin keyboard par lagta hi nahi tha. Ab chosen style (preset ya VIP shape)
  asal keys ki shape badalta hai.

## 4. VIP Design
- Nayi default theme **"VIP Gold Glass 👑"** — gehra translucent kala background,
  gold accent/border, halki cyan chamak. Fresh install par yehi theme pehle
  din se lagegi; purane users ki apni chuni hui theme nahi badlegi.

## 5. Live Wallpaper
- Animated (live) wallpapers aur video/photo wallpaper pehle se Themes Gallery
  aur Custom Theme Editor se select hote thay — verify kiya gaya ke ye wiring
  kaam karti hai, aur upar wale fixes (scale, video switch, player release) ke
  baad ye flow ab sahi chalta hai.
- Ek hadd: keyboard chhupane par canvas animation pause karna is version mein
  nahi lagaya gaya (risk zyada tha) — agle update ke liye note hai.

## 6. Build Safai (APK halka)
- Jo libraries code mein kahin istemal hi nahi hoti theen, hata di gayeen:
  Room (+KSP), Retrofit, OkHttp, Moshi, DataStore, Firebase (BOM/AI/App Check),
  google-services aur secrets plugins. Coil (tasveer loading) istemal hoti hai,
  is liye rehne di gayi.
- Version: **versionCode 2, versionName "2.0-VIP"**.

## Note
Ye changelog code-level tabdeeliyon ka hai. APK ki asal build parent process
alag se karega — phone par pehla test (typing, suggestions, Urdu layout,
wallpaper) zaroor karna.
