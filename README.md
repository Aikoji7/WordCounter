# Word Counter (`LAB2A_AI`)

**Word Counter** is an Android application that analyzes input text and reports four metrics—**Sentences**, **Words**, **Punctuation**, and **Numbers**—along with an interactive session history.

---

## Features

- **Four-Metric Text Analysis**: Counts sentences, words, punctuation marks, and standalone numbers in one tap.
- **Test Sentence Generator**: Inserts a random built-in sample sentence (avoiding immediate repeats) so you can try out the counter right away.
- **Empty-Input Validation**: Displays an inline field error and toast message if you tap **Count** with empty or whitespace-only text.
- **Session Calculation History**: Keeps up to 50 recent calculations in the current session (newest first, skipping consecutive identical inputs) and lets you tap any past entry to reload its full text into the editor.
- **Adaptive Portrait & Landscape Layouts**: Uses a scrollable single-column layout in portrait and a split two-column layout in landscape, with Material 3 styling, light/dark (`DayNight`) theme support, and edge-to-edge window/keyboard inset handling.

---

## How to Run

### Prerequisites

- **Android Studio** (with Android SDK platform **37** installed)
- **Android device or emulator** running **Android 7.0 (API 24)** or higher (`minSdk = 24`, `targetSdk = 37`)
- **JDK** compatible with the project's Gradle setup (Java 11 source/target compatibility; Gradle Wrapper `9.6.0` configured with JVM toolchain `25`)

### Run from Android Studio

1. Open the `LAB2_AI` project folder in Android Studio.
2. Wait for Gradle sync to complete.
3. Select an Android device or emulator (API 24+).
4. Choose the `app` configuration and click **Run**.

### Build & Test from the Command Line

Using the included Gradle Wrapper from the project root:

- **Windows (PowerShell / Command Prompt):**
  ```powershell
  .\gradlew.bat assembleDebug
  .\gradlew.bat installDebug
  .\gradlew.bat test
  ```
- **macOS / Linux:**
  ```bash
  ./gradlew assembleDebug
  ./gradlew installDebug
  ./gradlew test
  ```

---

## How to Use

1. **Enter text**: Type or paste text into the **"Enter or generate text to analyze"** field, or tap **Test Sentence** to fill the box with a sample sentence.
2. **Analyze**: Tap **Count**.
   - The four metric cards (**Sentences**, **Words**, **Punctuation**, **Numbers**) update with the results.
   - The entry is added to the top of **Calculation History** in the format:
     `"text" => sentences, words, punctuation, numbers`
   - Long entries are collapsed to a single-line preview (up to 160 characters) in the history list while keeping the full text available.
3. **Reuse a past entry**: Tap any card in **Calculation History** to load its full original text back into the input box for editing or re-counting.

> **Note:** Calculation history is stored for the active session (and preserved across screen rotations within safe state-size limits) rather than saved permanently to disk.

---

## How Each Metric Is Counted

Text analysis is performed by `TextCounter`. If the input is `null`, empty, or contains only whitespace, all four counts return `0`.

### 1. Sentences
- Sentence endings are detected at `.`, `!`, and `?`.
- **Consecutive terminators** (such as `...` or `?!`) count as **one** sentence ending.
- **Decimal points** inside numbers (a `.` with digits immediately before and after it, such as `3.14`) do **not** end a sentence.
- **Unterminated text**: If non-blank text has no terminators (e.g., `"Good morning"`), or has trailing letters or digits after the last terminator (e.g., `"First sentence. Second without period"`), that trailing segment counts as an additional sentence.

### 2. Words
- Matches sequences of Unicode letters and digits (`[\p{L}\p{N}]+`) separated by whitespace or punctuation.
- **Internal connectors kept as one word**:
  - Apostrophes (`'` and `’`), e.g., `"Don't"` → `1` word
  - Hyphens (`-`), e.g., `"well-known"` → `1` word
  - Decimal digit groups (`.\d+`), e.g., `"3.14"` → `1` word
- **Numbers also count as words** (e.g., `"2026"` counts as `1` word and `1` number).

### 3. Punctuation
- Counts every Unicode code point classified in a Unicode punctuation category (connector, dash, start/end brackets, initial/final quotes, and other punctuation such as `,`, `.`, `!`, `?`, `:`, `'`, and `-`).
- **Decimal dots** with a digit immediately before and after (e.g., the `.` in `"3.14"`) are **excluded** from the punctuation count.

### 4. Numbers
- Matches standalone integer or decimal digit sequences (`\d+(?:\.\d+)?`) that are **not** immediately attached to a letter or another alphanumeric character.
- Examples:
  - `"42"` → `1` number
  - `"3.14"` → `1` number
  - `"2nd"` or `"item2"` → `0` numbers (attached to letters, so counted only as words)

### Examples

| Input Text | Sentences | Words | Punctuation | Numbers |
| --- | :---: | :---: | :---: | :---: |
| `Good morning` | 1 | 2 | 0 | 0 |
| `Hello, world! How are you? Great...` | 3 | 6 | 6 | 0 |
| `Pi is 3.14 and year is 2026.` | 1 | 7 | 1 | 2 |
| `First sentence. Second without period` | 2 | 5 | 1 | 0 |
| `Don't skip the 2nd well-known item2.` | 1 | 6 | 3 | 0 |
