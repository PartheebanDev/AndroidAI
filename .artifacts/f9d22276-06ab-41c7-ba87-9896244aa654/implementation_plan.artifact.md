# Add Sampling Playground Feature

Implement an interactive "Sampling playground" screen in Jetpack Compose, backed by a deterministic `Sampler` utility and a ViewModel, accompanied by unit tests.

## User Review Required

> [!IMPORTANT]
> This feature runs entirely offline locally without making any AI model calls. It demonstrates LLM sampling parameters (Temperature, Top-K, and Top-P nucleus sampling) using candidate next words for the sentence: *"The best thing about Android is that it's \_\_\_"*.

## Proposed Changes

### [New Component: Sampling Playground]

#### [NEW] [Sampler.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/sampler/Sampler.kt)
- Implements scoring (`Map<String, Double>`), temperature scaling (`probabilities`), shortlist filtering (`shortlist` with Top-K and Top-P), and weighted sampling (`pick`).

#### [NEW] [SamplingPlaygroundViewModel.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/sampler/SamplingPlaygroundViewModel.kt)
- Manages state for Temperature, Top-K, Top-P, and pick statistics using `StateFlow`.

#### [NEW] [SamplingPlaygroundScreen.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/src/main/java/com/parthee/cleanarchitecture/sampler/SamplingPlaygroundScreen.kt)
- Jetpack Compose UI displaying the sentence, interactive sliders with value labels, live percentage horizontal bars (greyed out for filtered words), and the "Pick 20 words" button with occurrence counts.

#### [NEW] [SamplerTest.kt](file:///Users/partheebandevaraj/AndroidStudioProjects/AndroidAI/app/test/java/com/parthee/cleanarchitecture/sampler/SamplerTest.kt)
- Unit tests verifying:
  1. Probabilities add up to 1.0.
  2. Top-K = 1 always picks the highest scoring word ("flexible").

## Verification Plan

### Automated Tests
- Run unit test `SamplerTest` via Gradle.

### Manual Verification
- Review UI layout and interact with sliders and the "Pick 20 words" button.
