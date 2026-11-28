# ALL AI PHOTO – UNLIMITED STUDIO

Android application written in Kotlin + Jetpack Compose. Polish UI. The project is being developed from scratch.

## Implemented in this development build
- Select an image from Android's photo picker.
- Send an image-edit request to an OpenAI Images API-compatible endpoint (`POST /images/edits`).
- Generate an image from a text prompt (`POST /images/generations`).
- Display the returned image and save it to `Pictures/ALL AI PHOTO` in the Android gallery.
- Configure API base URL and model name in the app.
- Configure a remote provider or a model server reachable over the local network.
- API key is held in memory for the current app session and is not written to preferences.

## Configure a model provider
1. Open Settings in the app.
2. Enter the provider base URL, normally ending in `/v1`.
3. Enter an image model supported by that provider (the initial default is `gpt-image-1`).
4. Paste the provider API key if required.
5. Save settings, return to the editor, choose Edit or Create from scratch, enter a prompt and run.

The provider must implement the OpenAI-compatible Images API endpoints and response format. Provider-specific model names, image sizes, account access and charges vary. This client does not include a paid API key.

## Local and offline operation
"Local server / LAN" means an OpenAI-compatible model server running on a computer or device reachable on the same network. It is not an embedded, fully offline image model running on the Android phone. On-device inference requires a separately packaged compatible model/runtime and depends heavily on device memory, storage, thermal limits and model licensing. Do not enter a secret API key when using an unencrypted HTTP LAN connection.

## Build APK
Every push to `main` triggers GitHub Actions. The workflow builds a debug APK and uploads it as the `ALL-AI-PHOTO-debug` artifact for 14 days. Debug APK is suitable for testing and sideload installation; a persistent release-signing keystore and signed release workflow have not yet been configured.

## Current limitations
This is an initial functional AI client, not feature parity with a full desktop image studio. It currently supports providers implementing the Images API edit/generation endpoints. It does not yet include a bundled offline model, model downloads/management, masks/inpainting controls, multi-image workflows, history, batch editing, advanced export controls or automatic model installation. Content safety and provider policies remain applicable.
