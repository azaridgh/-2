# Radio IL – פרויקט Android

אפליקציית רדיו בעברית עם:
- שלוש תחנות התחלתיות: רדיוס 100FM, כאן גימל, כאן 88.
- ניגון באמצעות AndroidX Media3.
- ניגון ברקע והתראת מדיה/שליטה ממסך הנעילה דרך MediaSessionService.
- הוספה ועריכה בלחיצה ארוכה, כולל הסרה.
- גרירת ידית ☰ לשינוי סדר התחנות.
- שמירת התחנות והסדר מקומית.

## בניית APK ב-Android Studio
1. פתח Android Studio ובחר **Open**.
2. בחר את התיקייה `RadioIL` שחילצת מה-ZIP.
3. המתן ל-Gradle Sync. נדרש JDK 17 ו-Android SDK 35.
4. בחר **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. קובץ debug APK יופיע בדרך כלל ב:
   `app/build/outputs/apk/debug/app-debug.apk`

## מקורות השידור הראשוניים
- רדיוס 100FM: https://cdn.cybercdn.live/Radios_100FM/Audio/icecast.audio
- כאן גימל: https://27873.live.streamtheworld.com/KAN_GIMMEL.mp3
- כאן 88: https://playerservices.streamtheworld.com/api/livestream-redirect/KAN_88.mp3

כתובות השידור הן כתובות אינטרנט ציבוריות שנאספו ממדריכי רדיו; הן עשויות להשתנות על ידי התחנות. ניתן לערוך כל כתובת מתוך האפליקציה.

## הערות
- זהו פרויקט מקור מלא, לא APK חתום או מקומפל.
- בדיקת ניגון בפועל במכשיר Android עדיין נדרשת.
- לוגו התחנות כרגע מיוצג באייקון צבעוני עם אותיות/מספרים, וניתן לשנותו מתוך עריכת התחנה.
