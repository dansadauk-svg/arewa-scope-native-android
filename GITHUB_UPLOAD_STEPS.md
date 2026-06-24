# How to Upload and Generate APK with GitHub Alone

## 1. Create repository

Go to GitHub and create a new repository, for example:

```text
arewa-scope-native-android
```

## 2. Upload project

Upload all the files from this ZIP to the repository root. Make sure these files are visible at the root:

```text
settings.gradle
build.gradle
app/
.github/workflows/android-debug-apk.yml
```

## 3. Run APK build

Open:

```text
Repository → Actions → Build Android Debug APK → Run workflow
```

## 4. Download APK

After the build is successful, scroll to **Artifacts** and download:

```text
arewa-scope-debug-apk
```

Inside the ZIP you download from GitHub, install:

```text
app-debug.apk
```

## 5. Install on phone

Send the APK to your phone and install it. You may need to allow:

```text
Install unknown apps
```
