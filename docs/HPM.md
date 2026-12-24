# Hubitat Package Manager

## Package manifest
`packageManifest.json` version `1.4.4-beta` points to `apps/PowerFailureLightsOff.groovy` on the `main` branch.

## Update sequence
1. Replace `apps/PowerFailureLightsOff.groovy` in GitHub (do not upload it under a versioned filename).
2. Replace `packageManifest.json` and commit.
3. Replace `repository.json` if repository metadata has changed.
4. Update README and CHANGELOG and commit.
5. Verify raw GitHub URLs return the new content.
6. In HPM select Update; if no update is detected, inspect installed version and manifest contents.

Do not change the existing app UUID or namespace. Do not create duplicate app instances.

The app's `importUrl` supports manual import from GitHub; HPM uses the package manifest for updates.
