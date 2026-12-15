# Notly – Notes & Reminders

A premium, offline-first notes and reminders app for Android, built with **Kotlin** and **Jetpack Compose**.

- **App name:** Notly
- **Subtitle:** Notes & Reminders
- **Developer:** DTechSaurabh
- **Package / Application ID:** `com.dtechsaurabh.notly`

---

## Table of Contents

1. [Features](#1-features)
2. [Tech Stack](#2-tech-stack)
3. [Getting Started](#3-getting-started)
4. [Architecture](#4-architecture)
5. [Data Layer & Persistence](#5-data-layer--persistence)
6. [Screen-by-Screen Guide](#6-screen-by-screen-guide)
   - [Root Shell & Navigation](#61-root-shell--navigation-notlyappkt)
   - [Home](#62-home-homescreenkt)
   - [Notes](#63-notes-notesscreenkt)
   - [Note Editor (Add / Edit)](#64-note-editor-add--edit-noteeditorscreenkt)
   - [Reminders](#65-reminders-remindersscreenkt)
   - [Add Reminder Dialog](#66-add-reminder-dialog-addreminderdialogkt)
   - [Settings](#67-settings-settingsscreenkt)
   - [Date Range Picker Dialog](#68-date-range-picker-dialog-daterangepickerdialogkt)
   - [QR Scanner](#69-qr-scanner-qrscannerscreenkt)
7. [Filtering Logic](#7-filtering-logic)
8. [Design System](#8-design-system)
9. [Reusable Components](#9-reusable-components)
10. [Testing](#10-testing)
11. [Project Structure](#11-project-structure)
12. [Known Limitations](#12-known-limitations)

---

## 1. Features

- **Notes** with title, description, category, favorite and pin flags.
- **Inline checklist blocks** anywhere in a note (between paragraphs): add, edit, check/uncheck, delete items, with live progress (`3 of 5 completed`).
- **Categories:** Personal, Work, Ideas, Tasks, Study, Money.
- **Category filters:** All, Favorites, Pinned, Personal, Work, Ideas, Tasks, Study, Money.
- **Date filters:** All Dates, Today, Yesterday, Last 7 Days, Last 30 Days, This Month, Custom Date range.
- **Date-wise grouping** of the notes list (Today, Yesterday, `13 December 2026`, ...).
- **Search** across note titles, descriptions and checklist text.
- **Reminders** at note level and per checklist item (date + time picker), plus standalone reminders. Linked reminders are created/updated/removed automatically with their note.
- **System reminder notifications** two minutes before and at the due time, with the default sound and **OK / Dismiss** actions.
- **QR Scanner** tab: scans QR codes with the camera (CameraX + ML Kit) and detects websites, plain text, email, phone, SMS, Wi-Fi, vCards and other schemes, with type-aware safe actions (open, search, save as note, set reminder, copy, share) and a persistent scan history.
- **Light / Dark / System theme**, persisted.
- **Reset all data** action (confirmed) that wipes notes, reminders and preferences.
- **Local persistence** – data survives restarts, long periods of inactivity and app updates; it is only removed on uninstall (or clearing app data).

---

## 2. Tech Stack

| Item | Value |
|---|---|
| Language | Kotlin `2.4.20` |
| UI | Jetpack Compose + Material 3 (Compose BOM `2026.02.01`) |
| Architecture | Single-activity Compose app, state hoisting (no ViewModel/navigation library) |
| Persistence | `SharedPreferences` (internal storage) + Compose `rememberSaveable` |
| Min SDK | 24 |
| Target / Compile SDK | 37 |
| Java bytecode | Java 11 |
| Gradle | 9.8.2 (wrapper), AGP `9.6.0-alpha08` |
| Gradle daemon toolchain | Java 25 (`gradle/gradle-daemon-jvm.properties`) |
| Third-party libraries | None beyond AndroidX / Compose / Kotlin |
| Camera & QR | CameraX `1.6.0` (camera), ML Kit barcode scanning `17.3.0` (offline QR decoding) |

---

## 3. Getting Started

### Requirements

- Android Studio (latest) **or** Android SDK 37 + JDK 25.
- The Gradle wrapper downloads Gradle 9.8.2 automatically.

### Build & run

```bash
# Debug APK
./gradlew assembleDebug

# Unit tests
./gradlew testDebugUnitTest

# Lint
./gradlew lintDebug

# Install on a connected device/emulator
./gradlew installDebug
```

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

On Windows use `gradlew.bat` instead of `./gradlew`.

---

## 4. Architecture

```
MainActivity (single activity, edge-to-edge)
└── NotlyApp()                         ← root: theme, navigation, FAB, dialogs
    ├── NotlyTheme(darkTheme)
    ├── rememberNotlyAppState()         ← notes + reminders state (persisted)
    ├── StatusBarAppearance()
    ├── Scaffold
    │   ├── bottomBar   → NotlyBottomBar (Home / Notes / QR / Reminders / Settings)
    │   ├── FAB         → context aware (add note / add reminder)
    │   └── content
    │       ├── HomeScreen | NotesScreen | RemindersScreen | SettingsScreen
    │       └── NoteEditorScreen (overlays a tab when open)
    └── AddReminderDialog (when requested)
```

Principles used:

- **State hoisting:** `NotlyAppState` is created once at the root; screens are stateless where possible and receive data + callbacks.
- **Local UI state** (search text, selected filters, editor draft) uses `rememberSaveable`, keyed by note id in the editor.
- **Reactive updates:** `SnapshotStateList` mutations automatically recompose affected UI.
- **No navigation library:** the current tab + editor route are plain saveable state; `BackHandler` closes the editor.
- **No ViewModel:** the root composable owns the state holder and the activity's saved-state registry handles configuration changes/process death.

---

## 5. Data Layer & Persistence

### 5.1 Models (`data/Models.kt`)

**`NoteCategory`** – `PERSONAL`, `WORK`, `IDEAS`, `TASKS` (each with a display `label`).

**`ChecklistItem`**

| Field | Type | Meaning |
|---|---|---|
| `id` | `String` | Stable item id (UUID) |
| `text` | `String` | Editable item text |
| `isChecked` | `Boolean` | Completed or pending |
| `reminderAt` | `Long?` | Optional reminder for this item only |

**`NoteBlock`** – ordered rich content: `TextBlock(id, text)` or `ChecklistBlock(id, items)`. A note is a list of blocks, so text and checklists can be freely interleaved.

**`Note`**

| Field | Type | Default | Meaning |
|---|---|---|---|
| `id` | `String` | – | UUID |
| `title` | `String` | – | Note title |
| `content` | `String` | – | Plain-text body (joined text blocks) |
| `category` | `NoteCategory` | – | Personal / Work / Ideas / Tasks |
| `isFavorite` | `Boolean` | `false` | Gold star |
| `isPinned` | `Boolean` | `false` | Pinned accent |
| `updatedAt` | `Long` | now | Last edit timestamp |
| `createdAt` | `Long` | `updatedAt` | Creation timestamp – used by date filters/grouping |
| `checklist` | `List<ChecklistItem>` | `emptyList()` | Flattened checklist items (kept in sync with blocks) |
| `blocks` | `List<NoteBlock>` | `emptyList()` | Rich editor content |
| `reminderAt` | `Long?` | `null` | Optional reminder for the whole note |

Derived (not stored): `completedChecklistCount`, `hasChecklist`.

A note can be **text-only**, **checklist-only**, or **both** – checklists are fully optional.

**`Reminder`** – `id`, `title`, `note`, `dueAt`, `isDone`, plus optional `noteId` / `checklistItemId` when the reminder belongs to a note or one of its checklist items. Standalone reminders leave both null.

**`QrHistoryEntry`** – `id`, `content`, `scannedAt`; one recently scanned QR code.

### 5.2 State holder (`data/NotlyAppState.kt`)

`NotlyAppState(notes, reminders)` wraps two `SnapshotStateList`s and exposes:

- Derived: `upcomingReminders` (pending, soonest first), `completedReminders` (done, latest first).
- Notes: `noteById`, `addNote`, `updateNote`, `deleteNote`, `toggleFavorite`, `togglePinned`.
- Reminders: `addReminder` (sorts by due date), `toggleReminderDone`, `deleteReminder`, `clearCompletedReminders`.

`rememberNotlyAppState()`:

1. Loads notes/reminders from `NotlyStorage` (empty on a fresh install – no demo data is seeded).
2. Keeps them in `rememberSaveable` with custom savers (codec-based), so rotation/process death is safe.
3. Persists every change via `LaunchedEffect(notesSnapshot, remindersSnapshot)`.
4. Returns the state holder.

### 5.3 Storage (`data/NotlyStorage.kt`, `data/NotlyCodec.kt`)

`SharedPreferences` file **`notly_store`** in internal storage:

| Key | Content |
|---|---|
| `notes` | Encoded note list |
| `reminders` | Encoded reminder list |
| `theme_mode` | `SYSTEM` / `LIGHT` / `DARK` |
| `qr_history` | Encoded QR scan history |

Encoding is dependency-free and URL-safe:

- Records separated by `\n`, fields by `|`, every field URL-encoded (so newlines, pipes, emoji and non-Latin text are safe).
- **Note record v1 (legacy):** `id | title | content | category | favorite | pinned | updatedAt` – 7 fields.
- **Note record v2:** the same 7 fields **+ `createdAt` + encoded checklist** – 9 fields.
- **Note record v3 (current):** v2 **+ encoded blocks + `reminderAt`** – 11 fields.
- **Checklist field:** items separated by `;`, item fields (`id`, checked, text, reminderAt) separated by `,`, each URL-encoded.
- **Blocks field:** blocks separated by `~`, block fields by `,`; a text block stores its id + text, a checklist block stores its id + a nested encoded checklist.
- **QR history:** records of `id | content | scannedAt`, all URL-encoded.

**Backward compatibility:** decoding tolerates every format.

- A v1 record loads with `createdAt = updatedAt` and an empty checklist.
- A v1/v2 record gets its `blocks` synthesized from `content` + `checklist` on read.
- Checklist items saved before item reminders existed decode with `reminderAt = null`.
- Reminders saved before note links existed decode with `noteId = null` / `checklistItemId = null`.
- Unknown categories fall back to `PERSONAL`.
- Corrupted records are skipped individually – valid records are kept.
- Existing stored notes are loaded as-is and then re-saved in the current format; no content is discarded.

**Lifetime of data**

| Event | Result |
|---|---|
| App restart / long time not opened | Kept |
| App update (same package/signature) | Kept |
| Rotation / process death | Kept |
| Device reboot | Kept |
| Uninstall or "Clear data" | Removed |
| Deleting a note/reminder | Only that item removed |

---

## 6. Screen-by-Screen Guide

### 6.1 Root Shell & Navigation (`NotlyApp.kt`)

**Layout:** `Scaffold` with the content, a contextual FAB and a custom bottom bar. The editor replaces the tab content (bottom bar and FAB hidden).

**Logic**

- Theme mode is loaded from storage (`theme_mode`) and saved on every change; `SYSTEM` follows `isSystemInDarkTheme()`.
- Navigation state (all `rememberSaveable`):
  - `currentTab: NotlyTab` – `HOME`, `NOTES`, `REMINDERS`, `SETTINGS`
  - `editorOpen: Boolean` + `editorNoteId: String?` – `null` id means "new note"
  - `showReminderDialog: Boolean`
- FAB behavior per tab:
  | Tab | FAB action |
  |---|---|
  | Home / Notes | Open a new note editor |
  | Reminders | Open the "New reminder" dialog |
  | Settings | No FAB |
- Back behavior: on a secondary tab → returns Home; on Home → asks "Exit Notly?" before finishing. The editor handles its own back press (see 6.4).
- Status bar icons are always light (every header is blue); navigation-bar icons follow the theme.

### 6.2 Home (`HomeScreen.kt`)

**Layout**

- Blue gradient hero header with the wave artwork: logo mark, `Notly`, subtitle, gradient developer credit, settings shortcut.
- Greeting based on time of day (`Good morning/afternoon/evening/night`) + "Welcome back".
- Two glass quick-access cards: **Notes** (`n saved`) and **Reminders** (`n upcoming`).
- Scrollable body:
  - **Pinned** – horizontal carousel of pinned notes (`See all` → Notes).
  - **Upcoming reminder** – the soonest pending reminder, or a gold-bordered "No reminders yet" card.
  - **Recent notes** – the 3 most recently updated non-pinned notes (`All notes` → Notes).

**Logic**

- `pinned = notes.filter { it.isPinned }`
- `recent = notes.filterNot { it.isPinned }.sortedByDescending { it.updatedAt }.take(3)`
- `nextReminder = upcomingReminders.firstOrNull()` (soonest due first)
- Sections disappear automatically when there is no data; tapping cards opens the editor / reminder dialog.

### 6.3 Notes (`NotesScreen.kt`)

**Layout**

- Blue header: title, total note count, white search pill.
- **Category dropdown**: All, Favorites, Pinned, Personal, Work, Ideas, Tasks, Study, Money.
- **Date dropdown** directly below: All Dates, Today, Yesterday, Last 7 Days, Last 30 Days, This Month, Custom Date (+ a `Clear date filter` entry when one is active).
- A clear-filters button appears beside the dropdowns when any filter is active.
- Custom range summary row (`12 Dec 2026 – 13 Dec 2026` with `Clear`) when a custom range is applied.
- Date-grouped list: `Today · 4`, `Yesterday · 2`, `13 December 2026 · 1`, ... each followed by note cards.
- Empty state with a message that depends on search / filters.

**Logic**

- `query`, `filter: NoteFilter`, `dateFilter: DateFilter`, `customStart/customEnd` (`0L` = unset) and `showCustomPicker` are all `rememberSaveable`.
- Category and date filters are **independent state** – selecting one never resets the other; clearing one keeps the other.
- Tapping **Custom Date** opens the range picker instead of immediately changing the filter; the filter becomes `CUSTOM` only after **Apply**.
- Pipeline: see [Filtering Logic](#7-filtering-logic).
- Grouping: notes are grouped by local start-of-day of `createdAt`, groups sorted newest day first, notes inside a group sorted pinned-first then latest updated.

### 6.4 Note Editor (Add / Edit) (`NoteEditorScreen.kt`)

**Layout**

- Blue gradient top bar: back, `New note` / `Edit note`, gold favorite & pin toggles, and a more-options menu (`Delete note` with confirmation when editing).
- Scrollable writing surface:
  - Large title field (`Give your note a title...`).
  - Ordered content blocks: text paragraphs and checklist blocks (each with progress, item rows and `Add item`).
  - `Add content` menu: **Add text**, **Add checklist**, **Add reminder**.
- Bottom controls (always visible above the keyboard): category dropdown, note reminder control and the `Save note` / `Update note` button.

**Logic**

- Draft state is seeded from the note and saved with `rememberSaveable`, keyed by `existing?.id`: title, category, favorite, pinned, note reminder and the block list (blocks use a `Saver` built on the block codec).
- If a note has no blocks yet (legacy note), its blocks are derived from `content` + `checklist` so nothing is lost.
- **Blocks are the source of truth while editing.** On save the note is rebuilt from them:
  - `content` = text blocks joined with blank lines,
  - `checklist` = all checklist items (empty items are dropped),
  - `blocks` = cleaned block list,
  - `createdAt` = existing creation date, `updatedAt` = now.
- **Text blocks:** auto-growing multiline fields with placeholders; a section can be removed when more than one block exists.
- **Checklist blocks:** add/edit/check/uncheck/delete items, live `n of m completed` progress, and a per-item bell that opens the reminder picker.
- **New rows auto-focus** (`FocusRequester` + `LaunchedEffect`).
- **Reminders:** the note-level control and each item bell open `ReminderPickerDialog` (date via calendar dialog, time via Material time picker, optional Remove). Item reminders are independent of the note reminder and of item completion.
- Saving syncs linked reminders into the Reminders list through deterministic ids (`note-<noteId>`, `item-<itemId>`) – no duplicates.
- `Save` is enabled when the note has a title, text, a checklist item or a reminder.
- **Unsaved changes:** leaving via back (button or system back) with edits shows a `Save changes?` dialog with **Save**, **Discard** and **Cancel**. With no edits the editor simply closes.

### 6.5 Reminders (`RemindersScreen.kt`)

**Layout**

- Blue header with title, `n upcoming · n completed` and a gold bell badge.
- **Upcoming** section, **Completed** section (`Clear all` action), empty states.

**Logic**

- Data comes from `NotlyAppState.upcomingReminders` / `completedReminders`.
- Each card shows title, due date, optional related text, a status badge and actions:
  - **Overdue** (pending, past due) – amber border + badge.
  - **Today / Tomorrow** – gold badge.
  - Toggle circle marks done/pending (gold check when done).
  - Delete is available on completed reminders; completed reminders can be cleared in bulk.
- Reminders linked to a note (note-level or checklist-item) carry the parent note title and a note icon; **tapping one opens the note in the editor**, focusing the related checklist item. Linked reminders are deleted from the note itself, not from this list.
- Every pending reminder is scheduled as two system alarms: **2 minutes before** and **at the due time**. The notifications use the default notification sound, pop up at the top (high importance) and offer **OK** (opens the app) and **Dismiss** (removes the notification). Alarms are rescheduled after a reboot, a time change or any reminder edit.
- A banner on the Reminders screen points out (and links to the fix for) disabled notifications, a muted reminder channel or missing exact-alarm permission.

### 6.6 Add Reminder Dialog (`AddReminderDialog.kt`)

**Layout:** rounded dialog with gold bell, title field, optional note field, quick "When" chips and Cancel / Add reminder buttons.

**Logic**

- `QuickDue` options:

  | Option | Computed time |
  |---|---|
  | In 1 hour | now + 1 hour |
  | This evening | today 18:00 (tomorrow if already past) |
  | Tomorrow 9 AM | tomorrow 09:00 |
  | Next week | +7 days at 09:00 |

- `Add reminder` is disabled until a title is entered. Saving calls `state.addReminder(...)`, which sorts reminders by due date.

### 6.7 Settings (`SettingsScreen.kt`)

**Layout**

- Blue header (`Settings`, `Make Notly yours`).
- **Appearance** card: theme selector (System / Light / Dark).
- **Your data** card: notes count, reminders count, completed reminders with a `Clear` action.
- **Notifications** card: `Test notification` action to verify permission and sound.
- **About Notly** card: brand gradient card with logo, name, subtitle and the sky-blue gradient developer credit; version, developer and "Built with Jetpack Compose" rows.
- Footer with app name and copyright.

**Logic**

- The theme choice is hoisted to `NotlyApp`, applied instantly and persisted.
- `Clear` removes only completed reminders (with the count updating live).
- `Reset` asks for confirmation, then clears every note, checklist, reminder and the theme preference (back to System).

### 6.8 Date Range Picker Dialog (`DateRangePickerDialog.kt`)

**Layout:** Material 3 `DateRangePicker` inside a `DatePickerDialog` with Cancel / Apply.

**Logic**

- Initial selection is converted from local day values to the UTC dates expected by the picker.
- On **Apply**, the selected UTC dates are converted back to local day boundaries:
  - start → 00:00:00.000 of the start day,
  - end → 23:59:59.999 of the end day (or the start day when only one date is chosen).
- **Cancel** leaves the current filter untouched.

### 6.9 QR Scanner (`QrScannerScreen.kt`)

**Layout**

- Blue header (`QR Scanner`, subtitle) with a QR badge.
- Scanner card: live camera preview with corner frame, flashlight toggle and a hint line.
- `Or paste QR content` card for manual entry.
- Result card after reading: detected type, full content preview and type-aware actions.
- `Recent scans` history (type, short preview, timestamp) with per-entry copy/delete and a confirmed `Clear`.

**Logic**

- The camera runs only while the tab is visible and no result is shown: CameraX is bound in a `DisposableEffect`, so leaving the screen unbinds it. ML Kit decodes QR frames; a result is delivered at most once until `Scan another QR code` is tapped.
- Camera permission: requested on entry; friendly explanation when denied; `App settings` shortcut for permanent denial; manual entry and history stay available without the camera.
- `QrContentParser` (pure Kotlin) detects: http(s) URLs, plain text, `mailto:`, `tel:`, `sms:`/`smsto:`, `WIFI:`, vCards and known URI schemes. Anything else stays plain text – never a link.
- Actions are user-triggered only:
  - **Website** → Open website (http/https validated), Save as note, Set reminder, Copy URL, Share.
  - **Plain text** → Save as note, Search on web, Set reminder, Copy, Share.
  - **Email** → Compose email, Save as note, Copy, Share.
  - **Phone** → Dial number (`ACTION_DIAL`, never calls), Copy number, Save as note, Share.
  - **SMS** → Send SMS (opens the messaging app), Copy, Save as note, Share.
  - **Contact** → Add contact (contacts insert intent), Save as note, Copy details, Share.
  - **Wi-Fi** → Save as note, Copy details, Share, Open Wi-Fi settings (the app never joins a network by itself).
  - **Other** → Copy, Share, Save as note.
- `Save as note` opens the existing editor prefilled with a suggested title and the scanned content; `Set reminder` opens the existing reminder dialog prefilled.
- History is stored locally (`qr_history`, max 30 entries, duplicate content replaces the older entry) and survives restarts. Previews never show secrets such as Wi-Fi passwords.

---

## 7. Filtering Logic

The Notes screen combines every filter in one pipeline (no filter resets another):

```
notes
  .filter { categoryFilter.matches(it) }                       // NoteFilter
  .filter { DateRanges.contains(it.createdAt, dateRange) }     // DateFilter
  .filter { query.isBlank() ||                                 // Search
            title.contains(query, true) ||
            content.contains(query, true) ||
            checklist.any { it.text.contains(query, true) } }
  └─ groupNotesByCreatedDate(...)                              // Date-wise listing
        .groupBy  { startOfDay(createdAt) }
        .sort     { day descending }
        .map      { day -> group.sortedWith(pinned first, then updatedAt descending) }
```

**Date ranges** (`DateRanges.rangeFor`):

| Filter | Inclusive range |
|---|---|
| All Dates | none – every note |
| Today | today 00:00:00.000 – 23:59:59.999 |
| Yesterday | yesterday 00:00:00.000 – 23:59:59.999 |
| Last 7 Days | 6 days ago 00:00 – end of today |
| Last 30 Days | 29 days ago 00:00 – end of today |
| This Month | 1st of the month 00:00 – end of today |
| Custom Date | selected start day 00:00 – selected end day 23:59:59.999 |

Example combinations:

- `Favorites + Today` → favorite notes created today.
- `Pinned + This Month` → pinned notes created this month.
- `Personal + Last 7 Days` → personal notes from the last seven days.
- `Work + Custom Date` → work notes inside the selected range.

Date-group headers use `Today`, `Yesterday`, otherwise `d MMMM yyyy` (e.g., `13 December 2026`).

---

## 8. Design System

### Palette (`ui/theme/Color.kt`)

| Group | Tokens |
|---|---|
| Blue / waves | `cyanHighlight #00B8FF`, `royalBlue #0066FF`, `deepNavy #061F6E`, `lightWave #38BDF8`, `secondaryWave #0284C7`, `deepWave #04195C`, `deepWaveMid #0A369D`, `deepWaveBright #1D4ED8`, `deepWaveBase #041857`, `glassBorder #7DD3FC` |
| Gold / amber | `paleGold #FEF08A`, `lightGold #FDE047`, `accentGold #FACC15`, `accentAmber #F59E0B`, `warmAmber #F97316`, `burntOrange #EA580C`, `bellShadow #9A3412` |
| Surfaces | `surfaceWhite #FFFFFF`, `surfaceOffWhite #F8FAFC`, `surfaceIceBlue #F1F6FC`, `softBlue #DCE7F5`, `shadedWhite #C8DAF0`, `borderColor #CBD8EA` |
| Metallic | `metalLight #CBD8EA`, `metalMedium #7B93B4`, `metalDark #536B8E`, `deepShadow #091E42` |
| Developer credit | `devCreditStart #7DD3FC`, `devCreditMiddle #E0F2FE`, `devCreditEnd #38BDF8` |

**Gradients** (`NotlyGradients`): `hero` (cyan → royal → navy), `actionBlue`, `gold`, `goldSoft`, `developerCredit`, `deepWaves`, `lightWaves`.

### Theme (`ui/theme/Theme.kt`)

- Material 3 light and dark color schemes built from the brand palette.
- Dynamic color is **disabled** so branding is identical on every device.
- `ThemeMode` enum: `SYSTEM`, `LIGHT`, `DARK`.

### Typography (`Type.kt`), Shapes (`Shape.kt`), Spacing (`Dimens.kt`)

- Full type scale from `displayLarge` to `labelSmall` (sans-serif, tight headline tracking).
- Rounded shapes: 8 / 12 / 16 / 20 / 28 dp.
- Spacing tokens: screen padding 20 dp, card radius 20 dp, item spacing 12 dp, FAB 60 dp, button height 52 dp.

### Icons

`ui/components/NotlyIcons.kt` contains a hand-built 24 dp vector icon set (home, note, bell, settings, add, search, star, check, calendar, clock, pin, delete, edit, person, ...) so no icon dependency is required.

---

## 9. Reusable Components

| File | Components |
|---|---|
| `ui/components/WaveHeader.kt` | `NotlyWaveHeader` (gradient + canvas waves + glass crest), `AppLogoMark`, `DeveloperCredit` (gradient text), `HeaderIconButton` |
| `ui/components/Common.kt` | `SectionHeader`, `NotlyChip`, `NotlyControlChip`, `NotlySearchBar`, `EmptyState`, `GradientButton`, `NotlyFab` (gold), `SmallIconButton`, `NotlyTextField` |
| `ui/components/NoteCard.kt` | `NoteCard` (category bar, gold star/pin, checklist progress) + `NoteCategory.indicatorColor()` |
| `ui/components/ReminderCard.kt` | `ReminderCard` (gold bell, badges, completion toggle) |
| `ui/components/NotlyBottomBar.kt` | Bottom navigation with active pill + gold dot |
| `ui/components/DateFilters.kt` | `DateFilter`, `DateRanges`, `groupNotesByCreatedDate` |
| `ui/components/NotlyDateFormat.kt` | Note/reminder timestamps, reminder badges, compact date-time, time-based greeting |
| `ui/components/NotlyIcons.kt` | Vector icons |
| `ui/screens/NoteBlockEditors.kt` | `TextBlockEditor`, `ChecklistBlockEditor` (item rows, progress, per-item reminders) |
| `ui/screens/ReminderPickerDialog.kt` | Date + time picker for note and checklist-item reminders |

---

## 10. Testing

### Unit tests (JVM)

`app/src/test/java/com/dtechsaurabh/notly/NotlyLogicTest.kt` – 32 tests, plus `QrContentParserTest.kt` (10 tests) and the template smoke test (43 total):

- Category filters (favorites, pinned, categories, all).
- Quick-due options always in the future.
- Note and reminder state actions (add, update, toggle, delete, clear, reset).
- Note/reminder codec round-trips (including separators, newlines, emoji, Devanagari).
- Date filters: today, yesterday, rolling 7/30 days, this month, custom range, All Dates.
- UTC date-picker values ↔ local day conversion.
- Date-wise grouping order (newest day first, pinned first inside a day).
- Date labels (`Today`, `Yesterday`, full date).
- Legacy (7-field) note records still decode with `createdAt = updatedAt` and no checklist.
- Checklist codec round-trip and note-with-checklist round-trip.
- Rich block codec round-trip (text + checklist + item reminders).
- Legacy checklist items decode without a reminder.
- Legacy notes get blocks synthesized from their content.
- Legacy reminder records decode without note links.
- Linked reminders are created, updated and removed without duplicates.
- Deleting a note removes its linked reminders but keeps standalone ones.
- QR history codec round-trip.
- QR content detection (URL, www, text/Unicode, email, phone, SMS, Wi-Fi, vCard, other schemes, malformed input) never treats dangerous schemes as web links.

Run with:

```bash
./gradlew testDebugUnitTest
```

### Manual QA checklist

- [x] Existing notes load after an app update.
- [x] Favorites / pinned / category filters still work.
- [x] Date filters work, alone and combined with category filters.
- [x] Resetting one filter keeps the other.
- [x] Date-wise group headers and counts display correctly.
- [x] Custom date range applies and can be cleared.
- [x] Checklist items can be added, edited, checked/unchecked and deleted.
- [x] Checklist text + checked state persist after app restart.
- [x] Plain text notes remain unaffected.
- [x] First run is empty (no demo data seeded).
- [x] Notes survive cold restart.
- [x] Reset all data clears notes, reminders and the theme after confirmation.

---

## 11. Project Structure

```
Notly/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/dtechsaurabh/notly/
│       │   │   ├── MainActivity.kt          # single activity, edge-to-edge
│       │   │   ├── NotlyApp.kt              # root shell: theme, navigation, FAB, dialogs
│       │   │   ├── notifications/           # alarm scheduler, receivers, notification builder
│       │   │   ├── data/
│       │   │   │   ├── Models.kt            # Note, ChecklistItem, Reminder, NoteCategory
│       │   │   │   ├── NotlyAppState.kt     # state holder, actions, savers, remember helper
│       │   │   │   ├── NotlyCodec.kt        # URL-safe encode/decode (backward compatible)
│       │   │   │   └── NotlyStorage.kt      # SharedPreferences persistence
│       │   │   └── ui/
│       │   │       ├── components/          # brand + reusable UI building blocks
│       │   │       ├── navigation/NotlyTab.kt
│       │   │       ├── screens/             # Home, Notes, Editor, Reminders, Settings, dialogs
│       │   │       └── theme/               # Color, Theme, Type, Shape, Dimens
│       │   └── res/
│       │       ├── drawable/                # launcher icon, window background
│       │       ├── values/                  # colors, strings, themes
│       │       └── xml/                     # backup rules
│       └── test/java/com/dtechsaurabh/notly/
│           ├── ExampleUnitTest.kt
│           └── NotlyLogicTest.kt
├── gradle/
│   ├── libs.versions.toml                   # version catalog
│   └── wrapper/                            # Gradle wrapper 9.8.2
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

### Compose previews

Every screen and reusable component has an `@Preview` in the **debug source set**, so
they are available in Android Studio but never shipped in release builds:

```
app/src/debug/java/com/dtechsaurabh/notly/ui/preview/
├── PreviewData.kt        # sample notes/reminders + light surface wrapper
├── ScreenPreviews.kt     # Home, Notes, Reminders, Settings, Editor, dialogs (light + dark)
└── ComponentPreviews.kt  # cards, header, bottom bar, chips, buttons, fields, brand
```

Open any file and use the split **Design / Preview** pane in Android Studio.

---

## 12. Known Limitations

- Data is stored locally only – no cloud sync, sharing or export.
- QR scanning needs a camera (manual entry also works); Wi-Fi QR codes can only open the system Wi-Fi settings, the app never joins a network itself.
- Notifications need `POST_NOTIFICATIONS` (requested on first launch on Android 13+).
- Exact timing depends on the system granting `SCHEDULE_EXACT_ALARM`; otherwise alarms are inexact and may be delayed.
- A reminder whose time is already in the past cannot fire – the reminder picker warns and disables saving for such a time.
- Notification actions: **OK** opens the app, **Dismiss** removes the notification. There is no snooze action.
- Uninstalling the app (or clearing app data) deletes all notes and reminders.
- No biometric lock or per-note encryption beyond the OS's app sandbox.

---

<p align="center"><b>Notly</b> · Notes &amp; Reminders · Designed &amp; developed by <b>DTechSaurabh</b></p>
