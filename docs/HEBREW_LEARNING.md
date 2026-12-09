# Cicero בעברית

ענף העבודה הוא `hebrew-learning`. נקודת ההתחלה של ההתאמה היא `8c29ed6a8840c74a21123a8b3acb52844a8cbae8` וההסברים שקדמו לסקירה מסתיימים ב־`8a9ca10`. המקור נבדק וסונכרן עד `90b22ea9e8552d3c85c36a3c3fc4bb6af0412a43`. ארבעת ה־commits החדשים שולבו בענף, ובהם תיקון ללוח ההתאמות. לא היו שינויים בתיקיית המקור `content/`, בצינור הנתונים או ב־`content.db` בטווח הזה.

ההשוואה עד `63772f3e3e08f24b9bf2c5aaa85bb8d3ecca1e9e` אישרה שגם העדכונים הבאים לא שינו את חומרי הקורס, המסד או המחולל. העדכונים עוסקים בעיקר באפשרות להשמיע צלילים לאחר תשובה ובסיומי שורות של מעטפת Gradle. התאמת הצלילים לפרופיל בעברית היא שינוי נפרד מהתרגום.

## מעקב

- [x] בדיקת הענף, ההיסטוריה, הרישיונות ורשימת יחידות המקור.
- [x] ניסיון בניית בסיס. Gradle נעצר לפני התחלת הבנייה כי Java אינה זמינה ב־PATH ו־`JAVA_HOME` חסר.
- [x] השוואת המקור העדכני והטמעת שינויים רלוונטיים.
- [x] הוספת הסברים ל־94 כרטיסים ב־14 היחידות החסרות וכיסוי של 276 כרטיסים ב־53 יחידות. כל 182 ההסברים הקודמים הועברו למזהה יחידה וכותרת כרטיס. תוקן בין השאר ההסבר ב־4.02 על `absente`, `praesente` ו־`excepto`.
- [x] אפשרות שפה קבועה בהגדרות, מחרוזות ממשק, שמות ותקצירים לכל היחידות. במצב דו־לשוני הממשק בעברית ושתי השפות מוצגות בחומר שתורגם.
- [x] 100 תרגומים להסברים הדקדוקיים המשמשים במשוב ובאפשרויות התשובה. באריחים ובתרגום חופשי יש תשובות בעברית כשיש תרגום למשפט. בתרגום חופשי תשובות שהקורס אינו מכיר עוברות להשוואה עצמית, כמו בגרסה המקורית.
- [x] תרגום כל 2,042 ערכי המילון, כולל ערכים ייחודיים לקטעי הקריאה. החיפוש משתמש במילה הלטינית ובמשמעויות בשתי שפות הלימוד.
- [x] תרגום כל 3,029 משפטי התרגול בשבעת השלבים, עם חלופות כאשר שינוי גוף, מין או ניסוח אינו משנה את המשמעות. בדיקת הכיסוי דורשת תרגום לכל מזהה משפט במסד.
- [x] הצגת תרגום עברי לכל 1,261 דוגמאות הכרטיסים באמצעות מזהי המשפטים הקיימים. כותרות, תוויות ו־513 פירושי תאים ייחודיים תורגמו ב־199 טבלאות. תוויות לטיניות נשמרו כלשונן.
- [x] תרגום 32 כותרות ומבואות של קטעי הקריאה, 196 מקטעים בלטינית ו־162 שאלות הקריאה, כולל כל אפשרויות התשובה והמשוב.
- [x] תרגום כל 738 הערות המילים הייחודיות בקורא וכל 1,254 ההערות הייחודיות לדוגמאות בכרטיסים בשבעת השלבים. בדיקת הכיסוי דורשת תרגום לכל הערה ייחודית בשני המקורות.
- [ ] ביקורת דקדוקית נוספת ברמת פסקה, דוגמה ותרגום. הורחבו כרטיסים קצרים שנמצאו בבדיקת השוואה לכל 276 הכרטיסים, למשל בכרטיסי הסביל, הדפוננטיים, שלוש צורות המקור ויחסת המקום. נותרה קריאה עצמאית, שיטתית, של כל הניסוחים. בדיקת ההתאמה האוטומטית בודקת מפתחות ותוכן טקסטואלי, לא נכונות לשונית.
- [x] בדיקה מדומה בכרטיס עם עברית, לטינית וטבלה ברוחב 320dp ובהגדלת גופן ל־150%.
- [ ] בדיקת תצוגה והתקנה בפועל על מכשיר Android.

## סנכרון ובדיקת יישור

המקור באנגלית ובלטינית נשאר ב־`content/` וב־`app/src/main/assets/content.db`. קובצי `*-he.tsv` ו־`grammar-he.json` באותה תיקיית נכסים מוסיפים תרגומים. בכרטיסים המפתח הוא מזהה היחידה וכותרת המקור המדויקת, במילון המזהה `lemma`, בתרגילים מזהה המשפט שמוקצה ב־`pipeline/export_app.py`, ובמשוב מפתח הטבלה `explain`. סדר שונה של כרטיסים לא מזיז את התרגומים, ושינוי כותרת מחייב התאמה מפורשת.

בסנכרון הבא השוו מול ה־commit המתועד לעיל לפני שמעדכנים את המספר. לדוגמה, אחרי `git fetch --no-tags https://github.com/shmuelsh23a/Latin_Teacher.git main`:

```bash
git diff --name-status 90b22ea9 FETCH_HEAD
python tools/hebrew_source_changes.py 90b22ea9 FETCH_HEAD
git diff --word-diff=plain 90b22ea9 FETCH_HEAD -- content/ pipeline/export_app.py app/src/main/assets/content.db
python -m unittest pipeline.tests.test_hebrew_content
```

עברו על כל כותרת `## Card:` שמופיעה בשינוי, גם כאשר הכותרת עצמה לא השתנתה. עברו באותו אופן על מזהי יחידות, ערכי מילון ותרגומי משפטים מקבילים. במקרה שמסד הנתונים משתנה, השוו גם את רשומות `card`, `word`, `sentence` ו־`explain` בין העותקים, שכן `git diff` מסמן את הקובץ הבינארי בלבד. בדיקת הכיסוי תזהה יחידה או כרטיס חדשים, כותרת שהשתנתה, מפתחות כפולים או תרגום שאינו משויך לרשומת מקור.

## בנייה והתקנה

עם JDK 17 ומעלה, Android SDK לפלטפורמה 36 ו־Build Tools 35.0.0:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest -PrecordScreens=false
python -m unittest discover -s pipeline/tests
```

הפקודה השנייה משאירה את בדיקות הניווט והנגישות פעילות ומדלגת על יצירת תמונות. לכידת תמונות דרך `PixelCopy` נתקעה בבדיקה מקומית ב־Windows. בלי הפרמטר, Gradle עדיין מפיק את תמונות המסך כרגיל.

ה־APK נמצא ב־`app/build/outputs/apk/debug/app-debug.apk`. אפשר לפתוח אותו במכשיר עם Android 8 ומעלה או להתקין באמצעות `adb install -r app/build/outputs/apk/debug/app-debug.apk`. שם החבילה `org.latinteacher.app.he` מאפשר התקנה לצד Cicero המקורית. כמקובל בשתי אפליקציות נפרדות, לכל התקנה אחסון התקדמות והגדרות משלה. בפעם הראשונה ברירת המחדל היא אנגלית, ואפשר לעבור לעברית בפרופיל תחת הגדרות.

## מקורות לאימות

- [Allen & Greenough, §§ 477–478, עבר מוקדם ועתיד מושלם](https://dcc.dickinson.edu/pl/grammar/latin/pluperfect-and-future-perfect-tenses). בעתיד מושלם גם גוף שלישי רבים שונה מן העתיד של `sum`.
- [Allen & Greenough, דרך התילוי](https://dcc.dickinson.edu/ar/grammar/latin/subjunctive-mood) ו[פסוקיות שם (§§ 561 ואילך)](https://dcc.dickinson.edu/grammar/latin/substantive-clauses). בקלאסית יש הבדל בין `ne` של תכלית שלילית, `ut non` של תוצאה, ו־`ne` בפסוקית החשש.
- [Allen & Greenough, תנאי](https://dcc.dickinson.edu/grammar/latin/conditional-sentences), [גרונד, גרונדיב וסופין](https://dcc.dickinson.edu/grammar/latin/noun-and-adjective-forms-verb) ו[מבע עקיף](https://dcc.dickinson.edu/grammar/latin/declamatory-sentences-indirect-discourse).
- [Allen & Greenough, המהדורה המודפסת, § 616](https://upload.wikimedia.org/wikipedia/commons/d/dd/Allen_and_Greenough%27s_New_Latin_grammar_for_schools_and_colleges%2C_founded_on_comparative_grammar%3B_%28IA_allengreenoughsn00alleiala%29.pdf#page=431). למשקל השורה האלגית נעזרנו בפרק המקורי, כיוון ש[המהדורה של Dickinson משמיטה את סעיפים 607–629](https://dcc.dickinson.edu/grammar/latin/credits-and-reuse).

## מונחים

| מונח | שימוש בעברית |
|---|---|
| case | יחסה |
| declension | קבוצת נטייה של שמות |
| conjugation | קבוצת נטייה של פעלים |
| indicative, subjunctive, imperative | חיווי, סובייקטיב (דרך התילוי), ציווי |
| active, passive | פעיל, סביל |
| participle, infinitive | בינוני, צורת המקור |
| ablative absolute | אבלטיב מוחלט |
| indirect statement | מבע עקיף |
| gerund, gerundive, supine | גרונד, גרונדיב, סופין |
| macron | קו מעל תנועה ארוכה (מקרון) |

Cicero: Learn Latin, conceived and directed by Shmuel Shmuel; the course written by Claude, an AI model made by Anthropic. התאמה זו כוללת תרגומים והסברים ללומדי לטינית דוברי עברית. [המאגר המקורי](https://github.com/shmuelsh23a/Latin_Teacher), [הרישיונות](../LICENSE.md).
