# Release Process

1. Edit the Groovy app and update its version label.
2. Increment `version` in `packageManifest.json` (currently `1.4.4-beta`).
3. Update `releaseNotes`, README, and CHANGELOG.
4. Preserve the app UUID and namespace.
5. Publish to `main` and verify raw links.
6. Test HPM update and application behavior on target firmware before advertising as stable.
