# Android TV app

The APK is a Kotlin Android application with an Android Leanback launcher entry point and a WebView configured at build time. Supply the website URL through the manual GitHub Actions workflow; the repository does not include a default website. The app enables JavaScript and DOM storage, supports D-pad/back navigation and provides a retry panel.

WebView playback depends on the device's Android System WebView, codecs, site authentication and embedding policy. Widevine/DRM-protected content may require a native player and licensed DRM integration; this wrapper does not transcode streams or promise universal playback.
