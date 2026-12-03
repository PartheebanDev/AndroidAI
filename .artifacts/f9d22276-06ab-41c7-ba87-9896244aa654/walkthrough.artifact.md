# Walkthrough - Sampling Playground Feature

Implemented an interactive Sampling Playground screen that demonstrates LLM sampling parameters (Temperature, Top-K, Top-P nucleus sampling) for candidate next words without calling any live AI model.

## Changes

### [Sampler Utility]
#### [NEW] [Sampler.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/sampler/Sampler.kt)
- Computes softmax probabilities with temperature scaling, filters words using Top-K and Top-P (nucleus sampling) shortlisting, and performs weighted random sampling (`pick`).

### [ViewModel State Management]
#### [NEW] [SamplingPlaygroundViewModel.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/sampler/SamplingPlaygroundViewModel.kt)
- Manages UI state (`temperature`, `topK`, `topP`, `probabilities`, `shortlistStatus`, and `pickCounts`) using `StateFlow`.

### [Compose UI Screen]
#### [NEW] [SamplingPlaygroundScreen.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/sampler/SamplingPlaygroundScreen.kt)
- Displays the prompt sentence, interactive sliders for sampling parameters with real-time value indicators, live percentage progress bars (greyed out when filtered by Top-K/Top-P), and a "Pick 20 words" button tracking sampling frequency.

### [Unit Tests]
#### [NEW] [SamplerTest.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/test/java/com/parthee/cleanarchitecture/sampler/SamplerTest.kt)
- Validates that probabilities sum to 1.0 and that Top-K = 1 consistently picks `"flexible"`.

## Verification Results

### Automated Tests
- Executed `./gradlew test` (`:app:testDebugUnitTest`) — **3 tests passed successfully**.
