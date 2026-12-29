# PocketLLM X

Android app for running GGUF language models locally with the official llama.cpp Android JNI binding. The initial target is ARM64 Android phones such as the POCO X7 Pro (MediaTek Dimensity 8400).

## Current scope

- Local GGUF import using Android's Storage Access Framework.
- GGUF magic validation, app-private model storage and SHA-256 calculation.
- Streaming local chat through llama.cpp.
- Native prompt-processing / token-generation benchmark.
- Android thermal-status monitoring.
- ARM64 build profile using the upstream Android binding's KleidiAI and OpenMP support.
- No network permission in the app; model downloads open in the external browser.

MNN is not included in this initial version. Vulkan offload is intentionally not enabled by default; Mali driver performance and stability need device-specific testing.

## Build

The GitHub Actions workflow installs Android SDK Platform 36, NDK 29.0.13113456 and CMake 3.31.6, fetches the pinned llama.cpp Android sample, applies the mobile profile, and builds an ARM64 debug APK.

The APK is published as a workflow artifact. Push a tag beginning with `v` to attach the APK to a GitHub Release.

## Important

A successful CI run is required before treating an APK as validated. Actual tokens/second must be measured on the target phone; no fixed speed is promised.

## License

App source: MIT. Native inference: upstream llama.cpp (MIT). Model weights retain their publishers' licenses.