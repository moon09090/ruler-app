# Ruler — Parent + Child Safety App

A two-app family safety suite: **Ruler** (parent) and **Ruler Kids** (child device),
synced live over Firebase.

## Design principle (read this first)

This app is built around **visible, consent-based monitoring** of a device a parent/guardian
legitimately supervises. That shapes every feature below:

- Ruler Kids shows a **persistent notification** on the child's phone any time monitoring is
  active. It cannot be hidden, disguised as another app, or run invisibly. This is required by
  Google Play's Families policy for any app with monitoring capability, and it's non-negotiable
  in this codebase.
- There is **no remote/silent camera or microphone capture**. Any photo feature requires the
  child app to show an on-screen prompt before capturing.
- There is **no call/SMS content monitoring** — Android no longer grants that permission to
  non-default phone/SMS apps, and we don't try to route around it.
- Parent and child run **separate apps/accounts** on separate devices. One shared login across
  both ends is not supported by this architecture, because it removes the child-side visibility
  guarantee above.

If you need something outside these constraints, this isn't the codebase for it.

## Features in this scaffold

| Feature | Status |
|---|---|
| Live location tracking | ✅ implemented |
| Location history | ✅ implemented |
| Geofencing (enter/exit alerts) | ✅ implemented |
| App usage reporting | ✅ implemented |
| App blocking / time limits | ✅ implemented |
| Remote lock (visible to child) | ✅ implemented |
| Basic web content filter (DNS-based) | ✅ implemented |
| SOS / panic button (child-initiated) | ✅ implemented |
| Live sync via Firebase Firestore + FCM | ✅ implemented |

## Project layout

```
ruler-app/
├── ruler-parent/        # Parent Android app
├── ruler-kids/           # Child Android app
└── firebase/             # Firestore rules + schema docs
```

## Firebase setup (new project)

1. Go to https://console.firebase.google.com → **Add project** → name it (e.g. "ruler-family").
2. Add two Android apps to the project:
   - Package name `com.ruler.parent` → download `google-services.json` → place in `ruler-parent/app/`
   - Package name `com.ruler.kids` → download `google-services.json` → place in `ruler-kids/app/`
3. Enable **Authentication** → Email/Password (or Google Sign-In).
4. Enable **Firestore Database** → start in production mode → apply rules from `firebase/firestore.rules`.
5. Enable **Cloud Messaging** (for push-based live sync — free on the Spark/Blaze plan either way,
   you don't need Blaze for this scaffold's traffic levels).
6. In each app's `build.gradle`, the Google Services plugin is already wired up — just sync Gradle
   after dropping in your `google-services.json` files.

## Pairing flow

1. Parent signs up in **Ruler**, creates a "family", gets a 6-digit pairing code shown on screen.
2. On the child's phone, install **Ruler Kids**, enter the pairing code.
3. Ruler Kids requests: Location (background), Usage Access, Accessibility Service (for app
   blocking), Notification permission. Each is a standard Android permission dialog the child/
   installer sees and grants — nothing is auto-granted.
4. Once paired, Ruler Kids shows a persistent "Ruler Kids is active" notification and starts
   syncing to Firestore.

## Data model

See `firebase/firestore.rules` and `firebase/schema.md`.

## What's deliberately NOT in this repo

- Remote/silent camera or screen capture
- Call log / SMS content access
- Any single-account mode that runs both roles from one login
- Stealth/hidden app mode

If your use case needs one of these, it's outside what this project is designed to do.
