# Coder Bhaiya — Android and iPhone source projects

These are separate, bridge-free native WebView shells for the existing hosted website:
**https://coderbhaiya.lovable.app**. No web framework, publishing setting, URL,
character, lesson, or Cloud service was replaced. These projects need internet.
They are **source projects, not compiled APK/AAB/IPA files**. There is no offline
cache, payment activation, camera permission, or native JavaScript bridge.

## Android

Open `native/android` in current Android Studio. Install Android SDK 35 and
use JDK 17. This project uses Android Gradle Plugin 8.9.2 / Gradle 8.11.1.
If Studio requests a wrapper, install Gradle 8.11.1 and run
`gradle wrapper --gradle-version 8.11.1` inside `native/android`, then sync.
Run on an emulator/phone. The launch screen loads the published site; publish
website updates through the existing workflow before expecting them in the app.

Use Build → Generate Signed App Bundle / APK for a release. Choose a permanent
unique application ID before distribution (the initial ID is
`app.coderbhaiya.mobile`). Keep your private signing keystore/passwords outside
this repository. Google Play usually requires AAB and a developer account.
The supplied launcher PNG is based on the existing web icon; create adaptive
foreground/background icons with Studio's Image Asset tool before store release.

## iPhone / iPad

On a Mac with Xcode 16 or newer, open
`native/ios/CoderBhaiya.xcodeproj`. Select your signing team and a permanent
unique bundle ID, then run on an iOS 16+ simulator or device. App Store delivery
requires Apple Developer membership, signing, and Product → Archive → Distribute
App. This environment has neither macOS/Xcode nor Apple signing credentials;
the project has not been compiled or installed here.

## Security and account limitations

Both shells load only the existing HTTPS host internally. External user-tapped
HTTPS, mail and telephone links open in the system handler. Unexpected schemes
and automatic external top-level redirects are rejected. TLS verification is
not bypassed; Android mixed content and file access are disabled, iOS retains
App Transport Security. No broad device permissions or native bridge are added.

Email/password login can use the existing website flow but requires on-device
verification. **Google and Lovable OAuth are not native-integrated here.**
Google does not support embedded WebView authorization. Do not relax the host
allowlist to make OAuth redirects work. Before offering mobile social sign-in,
implement system-browser/native authorization, verified app redirects and secure
session handoff. Email confirmation and reset links currently open the website
in the browser, not an app deep link. No authentication settings were changed.

## Required device acceptance checks

- Cold start, slow network, top-level connection failure and Retry; failed images
  must not replace the whole learning page.
- All original images, languages, curriculum/topic/quiz/lab interactions and
  authenticated saved progress/mentor streaming.
- Android Back closes dismissible web dialogs, then history, then exits; iPhone
  edge-swipe history. Check menus, cancelled navigation and external links.
- Keyboard in code editor/chat, large accessibility text, cutouts, gesture bars,
  portrait/landscape and tablet. Verify no double safe-area padding.
- Email sign-in, sign-out, confirmation/reset in browser; separately implement and
  verify OAuth session return before claiming social sign-in works in the app.
- TLS failure rejection, release WebView debugging off and no sensitive backups.

Android SDK/JDK and macOS/Xcode are absent here, so native compilation, keyboard,
insets, Back/swipe, signing, installation, and account flows remain unverified.
Store acceptance is not guaranteed: Apple and Google may reject thin website
wrappers; review current minimum-functionality and payment rules before release.
No native subscriptions or in-app purchase functionality is included.
