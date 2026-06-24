# Arewa Scope Native Android App

This is the first GitHub-ready native Android project for **Arewa Scope — Voice of the North**.

It is not a WebView/Web2APK wrapper. It connects to the WordPress custom plugin REST API:

```text
https://arewascope.com.ng/wp-json/arewa-scope/v1/
```

## Current Version 1 Features

- Native splash screen with Arewa Scope white icon on orange background
- Arewa Scope logo and brand colors
- Home news feed from `/home`
- Non-empty categories from `/home`
- Category news pages using `/posts?category=`
- Search using `/search`
- Article details using `/post/{id}`
- Share article button
- AdMob banner support using IDs from `/settings`
- Firebase Messaging service prepared for push notifications
- GitHub Actions workflow to build a debug APK online

## Build APK with GitHub Actions

1. Create a new GitHub repository.
2. Upload all files in this project.
3. Open the repository on GitHub.
4. Go to **Actions**.
5. Run **Build Android Debug APK**.
6. Download the APK from **Artifacts**.

The APK path inside the build is:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Important AdMob Note

The project currently uses Google’s test AdMob App ID in:

```text
app/src/main/res/values/strings.xml
```

Replace it before public release. Banner Ad Unit IDs can be read from your WordPress plugin `/settings` API.

## Important Firebase Note

The Firebase Messaging service is already included, but real notifications require your Firebase `google-services.json` and final Gradle setup. Build this starter version first, then add Firebase configuration after the first APK is working.

## Change API Domain

To change the website/API domain, edit:

```text
app/src/main/java/com/arewascope/news/ApiClient.java
```
