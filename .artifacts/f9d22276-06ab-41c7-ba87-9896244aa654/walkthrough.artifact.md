# Walkthrough - Roast My Code Feature

Implemented an interactive "Roast My Code" screen allowing developers to roast Kotlin code snippets using Firebase AI Logic, styled with customizable personas, animated color-coded scores, and one-tap image sharing.

## Changes

### [Prompts & Models]
#### [NEW] [Prompts.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/Prompts.kt)
- Defines a savage, witty Principal Android Architect persona and two few-shot examples enforcing strict `Roast:`, `Fix:`, and `Score:` output formatting.

#### [NEW] [RoastModel.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/RoastModel.kt)
- Defines `Style` enum (`PLAIN`, `PERSONA`, `EXAMPLES`) and a model factory function configuring system instructions per style.

### [ViewModel & Parsing]
#### [NEW] [RoastViewModel.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/RoastViewModel.kt)
- Manages state via `StateFlow`, caches generative models, streams responses with `generateContentStream()`, parses labeled sections robustly, and animates score counters.

### [Compose UI & Image Sharing]
#### [NEW] [RoastScreen.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/roast/RoastScreen.kt)
- Features a monospace code editor, `FilterChip` style selectors, a dark shareable Roast Card (6-line code limit, bold roast, fix block, animated color-coded score), and a Share button capturing images with `rememberGraphicsLayer()` and sharing via `FileProvider`.

### [Configuration]
#### [NEW] [file_paths.xml](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/res/xml/file_paths.xml) & [MODIFY] [AndroidManifest.xml](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/AndroidManifest.xml)
- Configures `FileProvider` for secure image sharing.

#### [MODIFY] [MainActivity.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/MainActivity.kt)
- Loads `RoastScreen()`.

## Verification Results

### Build Verification
- Project built successfully (`app:assembleDebug` passed with 0 errors).
