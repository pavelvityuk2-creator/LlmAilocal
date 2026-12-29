# PocketLLM X

An early Android app for running GGUF language models locally through the official llama.cpp Android JNI binding. The first target is ARM64 Android phones, including the POCO X7 Pro (MediaTek Dimensity 8400).

## Included in this initial source

- Select and import a local `.gguf` file through Android's Storage Access Framework.
- Check the GGUF file signature and copy it into app-private storage.
- Load the model with llama.cpp and stream generated text into a basic chat UI.
- ARM64-only native build profile, using the KleidiAI and OpenMP options enabled by the pinned upstream Android binding.

MNN is not included. Vulkan/GPU offload is not enabled. There is not yet a native benchmark screen, model manager, conversation history, or thermal throttling logic.

## Build status

GitHub Actions is configured to fetch a pinned llama.cpp revision and build an ARM64 debug APK. **The APK is not validated until the Actions run succeeds.** Check the Actions tab for the current build result and download the APK artifact from a successful run.

The app has not yet been tested on the POCO X7 Pro. Real tokens/second must be measured on the handset; no fixed speed is promised.

## Build requirements

JDK 17, Android SDK Platform 36, NDK 29.0.13113456, CMake 3.31.6 and Gradle 8.14.3.

## License

App source: MIT. Native inference: upstream llama.cpp (MIT). Model weights retain their publishers' licenses.
