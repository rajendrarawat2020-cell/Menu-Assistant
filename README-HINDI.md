# Hotel Aries Menu Assistant — Android Source ZIP

यह Android Studio/Gradle source project है, APK नहीं। इसे GitHub पर डालकर Actions से debug APK build किया जा सकता है।

## इस संस्करण में
- Admin screen सीधे खुलती है; PIN नहीं है।
- Menu item जोड़ना, edit करना और delete करना।
- Room database में local menu storage।
- Text search और Android speech recognition से voice input।
- चुने हुए corrected rates seed किए गए हैं।

## अभी शामिल नहीं / पूर्णता की गारंटी नहीं
यह शुरुआती functional build है, पूरा final production app नहीं। PDF import/OCR, PDF export/share, photo management, rate history, restore/backup, advanced Hindi/Hinglish voice matching, TTS voice reply, delete confirmation/restore, full 17-category/151-item menu import और device testing अभी लागू/verified नहीं हैं। SeedData में सिर्फ उपलब्ध corrected/known items रखे गए हैं। इस्तेमाल से पहले सभी rates verify करें।

## Mobile से APK build
1. ZIP को GitHub repository में upload करें (Extract करके files upload करें)।
2. Repository → Actions → `Build Android APK` → Run workflow।
3. सफल build के बाद Artifacts में APK ZIP मिलेगा; उसे download करके extract करें और APK install करें।
4. Android में unknown app install permission की जरूरत पड़ सकती है।

Build result successful होने और फोन पर test होने से पहले इसे production-ready न मानें।
