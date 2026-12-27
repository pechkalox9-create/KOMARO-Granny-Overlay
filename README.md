# KOMARO Granny Overlay

Android-first project for a floating companion panel for Granny Legacy.

## Project goals

- Build and package directly from a cloud development environment (no desktop PC required).
- Provide a movable floating panel with a clean mobile UI.
- Keep Android permissions minimal and explain each permission.
- Start with a functional overlay shell and clearly labelled demo controls.

## Current status

Repository initialized. The Android application source and build workflow have not been added yet.

## Scope and limitations

The initial version is an overlay/UI prototype. It does not inject code into Granny Legacy, read or write another app's process memory, bypass protections, or claim that demo toggles provide in-game ESP. Any future game integration must be based on a documented, permitted interface.

## Build

Build instructions will be added after the Android project scaffold and CI workflow are committed.


## Build

A GitHub Actions workflow builds the debug APK on pushes to `main`. Open the repository's Actions tab and download the `KOMARO-Granny-Overlay-debug` artifact from a successful run.
