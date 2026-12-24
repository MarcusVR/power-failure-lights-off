# Release and update workflow

1. Make changes on a feature branch; review and test before merging into `main`.
2. Update the version comment and README, and add an entry to CHANGELOG.md.
3. Verify the Groovy source saves in Apps Code and completes the test plan.
4. Commit to GitHub; create a tagged release using semantic versioning.
5. Publish the raw URL from the release branch or `main`; communicate any breaking changes.
6. Users update manually using **Apps Code > Import**, then open the installed app and press **Done**.

## Why no in-app automatic update?
Hubitat's `importUrl` is an editor convenience, not a background auto-updater. The app intentionally does not download, compile or execute remote code. For managed updates, consider publishing a validated Hubitat Package Manager manifest in a later release; do not publish an untested manifest as production-ready.

## Optional definition metadata
Once the GitHub username is known, the developer can add this property to the `definition` arguments:

`importUrl: "https://raw.githubusercontent.com/YOUR_GITHUB_USERNAME/power-failure-lights-off/main/apps/PowerFailureLightsOff.groovy"`

Use the actual owner and repository path. Do not add an unverified placeholder to production code.
