# Lingo AI for Android

**Learn without limits · تعلّم بلغتك**

![Android 8+](https://img.shields.io/badge/Android-8%2B-76E5CB) ![Version](https://img.shields.io/badge/version-0.7.0-76E5CB) ![Status](https://img.shields.io/badge/status-experimental-orange)

A text-only AI subtitle companion for YouTube, Coursera and Udemy on Android. Translate available timed captions into your preferred language with a custom translation prompt, bilingual display and adjustable subtitle appearance.

[العربية — دليل الاستخدام والبناء](README-AR.md) · [Build configuration](.github/workflows/android.yml)

## Features

- Three learning platforms in one app, with direct video links.
- Custom target language and translation instructions.
- ChatGPT account authorization for eligible Token Sharing accounts; subject to account limits and service availability.
- Synchronized text subtitles, bilingual display, adjustable font size and vertical position.
- Local translation cache and progress recovery; no audio dubbing.
- Glass-inspired interface, with blur on supported devices.

[Official website](https://natso500.github.io/Lingo-AI-Android/) · [Download APK](https://github.com/natso500/Lingo-AI-Android/releases/latest/download/Lingo-AI.apk)

## App screenshots

| Home | Settings | About |
|---|---|---|
| ![Home screen](docs/screenshots/home.webp) | ![Settings screen](docs/screenshots/settings.webp) | ![About screen](docs/screenshots/about.webp) |

| Translation customization | Watch and translate |
|---|---|
| ![Translation customization](docs/screenshots/translation-customization.webp) | ![Watch YouTube with translation](docs/screenshots/watch-youtube.webp) |

## Installation and build

Download the published experimental APK from the link above. For development builds, open the **Actions** tab, select **Build Android debug APK**, and download the `Lingo-AI-debug` artifact from a successful run. Extract `app-debug.apk` and install it on Android 8 or newer. Debug APKs are for testing; signatures may differ between builds.

For local development use JDK 17, Gradle 8.9 and Android SDK 35:

```sh
gradle :app:assembleDebug
node --test tests/mobile.test.mjs
```

## Usage

Connect an eligible ChatGPT account, choose a platform, open a video with accessible timed captions, and tap Translate. Language and custom instructions are editable in settings. Translation is text-only; no automatic paid API fallback is configured.

## Limitations and privacy

This is an experimental independent project, not an official OpenAI, YouTube, Coursera or Udemy application. Platform playback, caption access and account authorization may change or fail. Video without accessible timed captions is unsupported. Account tokens are stored locally using Android Keystore-backed encryption; caption text is sent to the translation service. Do not publish account credentials or session files. Review third-party terms and permissions before use.

## Developer

**Eng. Sajed Alneirab** · [hotsajed44@gmail.com](mailto:hotsajed44@gmail.com)

## إهداء | In memory of Hussein Abu Younis

**حسين أبو يونس**، الذي فقد حياته بسبب الحرب في مدينة غزة.

أهدي هذا المشروع إلى روح صديقي حسين أبو يونس، رحمه الله، راجيًا أن يجعل الله كل علمٍ يُنتفع به من خلال هذا العمل صدقةً جاريةً في ميزان حسناته.

> بعض الأثر لا ينقطع، ما دام العلم يُنتفع به.

## License notices

Preserved upstream notices: [Coursera](LICENSE-Coursera), [YouTube](LICENSE-YouTube), [Udemy](LICENSE-Udemy). No new project-wide license is declared here.
