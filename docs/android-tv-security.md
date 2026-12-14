# Security

The build accepts HTTPS only and Gradle rejects URLs without a host or containing credentials. The WebView blocks mixed content, file access and non-HTTPS navigation; only the configured HTTPS host remains in-app. TLS errors are cancelled, never bypassed. The app requests INTERNET only. No JavaScript bridge is exposed. The generated debug APK is suitable for sideload testing; re-sign with an owner-controlled stable key before store distribution.
