# StudyFund: project context

Handover notes for groupmates, instructors and future AI sessions. Product vision, users and tone live in
[`PRODUCT.md`](PRODUCT.md); this file covers how the app is built, why, and what to watch out for.
Facts are current as of **Dec 3, 2026**.

## 1. Overview

- **What:** an Android app that helps Filipino undergraduates find scholarships they actually qualify for and
  get each application in before its deadline.
- **Core idea:** matching leads (a match % and an honest verdict per program), tracking supports it (save,
  apply, tick documents, mark submitted).
- **Profile:** a 19-year-old, 3rd-year college student. The course group comes from the course survey
  (Computer Science / IT is the demo's sample); the name comes from the signed-in account; age and student ID
  are sample values.
- **Status:** class project covering Lab 4 (working UI), Lab 5 (Intents + Toast), Lab 6 (API integration) and
  a Firebase requirement. Package `com.example.mobdevdashboard`.

## 2. Build and run

- Open in Android Studio. Command-line builds need the bundled JDK:
  `export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"; ./gradlew.bat assembleDebug testDebugUnitTest`
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.
- **Firebase:** project `studyfund-e53ae`. `app/google-services.json` must exist (download it from the Firebase
  console → Project settings). It is not a secret; the security rules protect the data.
- Firebase console setup: Authentication → Email/Password enabled; Firestore database with these rules:
  ```
  rules_version = '2';
  service cloud.firestore {
    match /databases/{database}/documents {
      match /users/{uid} {
        allow read, write: if request.auth != null && request.auth.uid == uid;
      }
    }
  }
  ```
- There is no built-in login. Create an account on the Sign In screen ("New to StudyFund? Create account").
- Needs internet for Firebase sign-in and the holidays card.

## 3. Stack and versions

| Item | Value |
|---|---|
| Language / UI | Java, XML Views, Material Components 1.13.0 (Material 3 DayNight theme) |
| Build | AGP 9.4.1, Gradle version catalog (`gradle/libs.versions.toml`) |
| SDK | compileSdk / target 37, minSdk 24, portrait only |
| Firebase | BoM **34.19.0** (auth, firestore), google-services plugin 4.6.0 |
| API | Nager.Date public holidays, keyless, `HttpURLConnection` + `org.json` |

**Do not bump the Firebase BoM to 35.x.** Its firebase-auth is compiled with a newer Kotlin than this project
uses, which breaks compiling the template `ExampleUnitTest.kt`. The pin is commented in the version catalog.

## 4. Architecture

```
Activities (16) ──► SampleData (single source of truth) ◄── Programs (catalog, rules, CSV links)
      │                    │  changed() → onChange
      │                    └──► UserStore ──► Firebase Auth + Firestore users/{uid}
      └──► HolidayApi (Nager.Date, background thread → main-thread Handler)
StudyFundApp applies the saved Light/Dark/System choice before any screen opens.
```

- `data/SampleData`: all state (applications, checklist ticks, survey answers, documents, verdicts). Screens
  change it only through its methods, which call `changed()`; screens re-read it in `onResume()`.
  `toMap()` / `fromMap()` convert it to and from the Firestore document.
- `data/Programs`: the 23 programs, eligibility verdicts, stacking (conflict) rules, and the `CSV` table of
  register URL, details URL and estimated application period. `addAll` sorts the list by expected deadline
  using `HolidayApi.deadlineBound`, so source order doesn't matter.
- `data/UserStore`: the only Firebase class (load, create, save, sign out, delete account).
- `data/HolidayApi`: the Lab 6 API; its top comment block is the required written explanation.
- `model/`: `Opportunity`, `ApplicationItem`, `DocumentItem`.
- `adapter/`: RecyclerView adapters for the list, the "Closing soon" carousel and My Applications.
- `util/`: `Ui` (insets, snackbars, navigation, sign-out, names), `BottomNavHelper`, `BadgeStyler`,
  `LogoStyler`, `OptionCards`.

## 5. Where each requirement lives

| Requirement | Where |
|---|---|
| Working widgets (Lab 4) | All 16 activities; no dead controls |
| Explicit Intents (Lab 5) | `Ui.openDetails` (extra `EXTRA_ID`), `BottomNavHelper` (`REORDER_TO_FRONT`), Settings rows |
| Implicit Intents | `OpportunityDetailsActivity.openLink` (Apply, View official website) |
| Toast (Lab 5) | `SignInActivity` on login ("Logged in as …"); `OpportunityDetailsActivity` when holidays fail |
| Manifest | All activities registered; launcher is `SignInActivity`; `INTERNET` permission |
| API (Lab 6) | `data/HolidayApi.java` → "Holidays before the deadline" card on Details |
| Firebase Auth | `SignInActivity`, `ChangePasswordActivity` (reauthenticates), `SettingsActivity` (Log Out, Delete) |
| Firestore | `data/UserStore.java`, `users/{uid}` |
| Dark mode | Settings → Appearance; `StudyFundApp`; `res/values-night/` |

## 6. Decisions and why

- **Honest verdicts:** Eligible / May qualify / Not eligible for a Computer Science student (1 / 8 / 14). The banner
  says "You may qualify for 9", never "eligible for 23".
- **Expected windows:** real deadlines had passed, so cards show the next expected deadline month. About text
  keeps the real last deadline and "Last checked Nov 25, 2026". Details also shows an "Application period"
  line from the CSV.
- **Apply opens the provider's real page and starts tracking.** "Mark as Submitted" (not "Submit") because the
  real submission happens on the provider's site. It requires every checklist document marked Ready.
- **Conflicts warn, don't block:** government programs (CHED, DOST, TES/TDP, OWWA) can't be held together;
  Landbank allows no other aid; Metrobank no other full scholarship. Applying to both is legal, holding both isn't.
- **Background survey:** optional, six groups. Only OFW Family (OWWA) and 4Ps (TES/TDP) change verdicts; the
  other groups' programs are freshmen-only, so they are saved but change nothing.
- **Course survey:** shown after the background survey (and on login until answered); 11 course groups, single
  choice, optional. It decides only GBF (STEM courses), Megaworld (business/architecture) and Inquirer (media).
  Skipped = all three "May qualify" (banner 11); Computer Science = 9; Business = 9 with Megaworld instead of GBF.
  Rules live in `SampleData.applyCourse()`; editable from Settings and Profile → Course.
- **Awarded tab stays empty:** no real decisions exist; faking one breaks the honest-data rule.
- **Firebase safety:** if loading the user's document fails, the user stays signed out, so empty state can
  never overwrite cloud data. Restoring (`fromMap`) never writes back. Delete Account restores the document
  if Firebase refuses to delete the login.
- **Whole-document saves:** the document is a few KB; writing it whole keeps cloud and screen consistent.
  Firestore's offline cache queues writes made without a connection.
- **Snackbars in-app, Toast at login:** a Toast survives `finish()`; a Snackbar would vanish with the screen.
- **Colour tokens only, no hex in layouts.** Text and icon colours (`primary_text`, `accent_text`) are separate
  from fill colours, because no single navy or teal passes contrast both ways in dark mode.
- **No Retrofit:** one GET request; built-in classes are enough.

## 7. Data sources

- Program directory: `philippine-scholarships.md` (checked Nov 25, 2026), the basis of `Programs.java`.
- Links and application periods: `philippine-scholarships.csv`, 19 programs, copied verbatim into `Programs.CSV`
  (period text minus "about N months away").
- Not in the CSV: ISM, Lingap (UP) and DOST-ASTHRDP links were looked up on official sites (ASTHRDP points to
  the DOST-SEI homepage). BDB Law Foundation has no official page, so its link buttons are hidden.
  These 4 have no application period.
- Several CSV links are announcements, not forms (Landbank, Metrobank, Inquirer).

## 8. Testing

JVM unit tests (`app/src/test`), all passing:

| Test | Proves |
|---|---|
| `programsAreCompleteAndUnique` | 23 unique, complete programs; links and periods present; list sorted by deadline; 9 qualify; GBF leads the list, GKS leads "Closing soon" |
| `demoJourneyThenResetReturnsToBlankAccount` | Save → apply → tick → submit → reset |
| `firestoreMapRoundTrips` | Firestore map restores exactly; restoring triggers no writes |
| `conflictsAreDetected` | Government, Landbank and Metrobank rules |
| `backgroundSurveyAdjustsOwwaAndTes` | Survey changes the right verdicts; reset restores them |
| `deadlineBoundHandlesEveryDueDateFormat`, `beforeDeadlineKeepsHolidaysUpToTheBound` | Holiday filtering |
| `ExampleUnitTest` | Template sanity check |

Manual emulator checks done: offline (holidays error + Retry), 360dp width at 1.3× font, dark mode on every
main screen, the full Firebase flow, and Apply / View official website opening Chrome.

Emulator tips: hide the keyboard before tapping the next field; the first link opened in a fresh emulator
shows Chrome's welcome screen, so open Chrome once before a demo.

## 9. Known limitations and next steps

- Deadlines, periods and verdicts are curated by hand and go stale; next step is computing them from dates and
  a fuller profile (income, grades, school).
- Age, student ID and course are sample values.
- Notifications are fixed messages; real alerts would use Firebase Cloud Messaging.
- Document upload saves the status only; Firebase Storage would keep the file.
- Submission is self-reported. Real receipt confirmation needs provider APIs or webhooks, partnerships, and
  data-sharing agreements under the Data Privacy Act (RA 10173).
- Holidays are cached per app session.
- Delete Account detects Firebase's "recent login required" error by message text.
- Splash screen and launcher icon are still the default Android robot.

## 10. Conventions

- Don't commit `.impeccable/config.local.json`.
- The project owner builds and exports APKs; don't rename or move them.
- Escape apostrophes in `strings.xml` as `\'`.
- New program: add it in `Programs.addAll` and a row in `Programs.CSV`; the unit test enforces links and periods.
- Any new state in `SampleData` must call `changed()` and be added to `toMap()` / `fromMap()`, or it won't sync.
- Keep the honest-data rule: no fake listings, awards or endorsements.
