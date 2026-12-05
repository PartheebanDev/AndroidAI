# Implementation Plan - Roast My Code Feature

Build an interactive "Roast My Code" screen in Jetpack Compose using Firebase AI Logic, allowing users to roast Kotlin code snippets with different styles (Plain, Persona, Persona + Examples), view structured cards with animated color-coded scores, and share card screenshots via `FileProvider`.

## User Review Required

> [!IMPORTANT]
> This plan includes setting up a `FileProvider` in `AndroidManifest.xml` and `res/xml/file_paths.xml` to securely share rendered card images via the Android share sheet.

## Proposed Changes

### [New Component: Roast My Code]

#### [NEW] [Prompts.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/Prompts.kt)
- Defines custom `persona` and `examples` strings instructing the model to output strictly in the format:
  ```text
  Roast: [savage feedback]
  Fix: [corrected code]
  Score: [0-10]
  ```

#### [NEW] [RoastModel.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/RoastModel.kt)
- Defines `enum class Style { PLAIN, PERSONA, EXAMPLES }` and `modelFor(style: Style): GenerativeModel` configuring system instructions based on style.

#### [NEW] [RoastViewModel.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/RoastViewModel.kt)
- Manages state using `StateFlow`: code input, selected style, streaming status, raw reply, parsed fields (Roast, Fix, Score), animated score counter, and errors.
- Caches generative models and handles streaming execution via `generateContentStream()`.

#### [NEW] [RoastScreen.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/RoastScreen.kt)
- UI with monospace input, "Roast me" button, FilterChips (`Plain`, `Persona`, `Persona + examples`), shareable dark Roast Card (6-line code limit, bold roast, fix block, animated color-coded score, footer), and Share button using `rememberGraphicsLayer()` and `FileProvider`.

#### [NEW] [file_paths.xml](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/res/xml/file_paths.xml)
- Defines cache path for image sharing.

#### [MODIFY] [AndroidManifest.xml](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/AndroidManifest.xml)
- Registers `FileProvider`.

#### [MODIFY] [MainActivity.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/MainActivity.kt)
- Sets content to `RoastScreen()`.

## Verification Plan

### Automated Tests
- Build verification via Gradle (`app:assembleDebug`).

### Manual Verification
- Paste Kotlin code snippets in the UI, test all 3 FilterChip styles, observe streaming output & animated score, test the Share button image generation and share sheet.
