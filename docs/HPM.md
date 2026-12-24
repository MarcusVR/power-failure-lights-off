# HPM installation and publishing

This is a **beta manifest template**. Replace `YOUR_GITHUB_USERNAME` in `packageManifest.json` and `repository.json` after publishing your repository. Validate both JSON files and ensure all Raw URLs return the expected content. Keep the UUIDs stable across future releases.

## Install from URL
1. Install the Hubitat Package Manager if not already installed.
2. Open HPM, choose **Install > From a URL**.
3. Paste the **raw URL to `packageManifest.json`**, not the `.groovy` source or the repository page.
4. Follow the HPM prompts and configure the app in Hubitat. Keep Dry Run on initially.

## Publish to the HPM catalog
1. Publish `repository.json` (intermediate manifest) and `packageManifest.json` (package manifest) on GitHub.
2. Test **From a URL** first.
3. Follow HPM's developer onboarding/master manifest registration process; submit your developer entry referencing the Raw URL of `repository.json` to the HPM master manifest project.
4. Once accepted and indexed, users can find the package via HPM search/browse.

## Updates
- Update the `.groovy` file and increase `version` in `packageManifest.json` according to SemVer.
- Update release notes and changelog. Commit and publish the new files.
- Users open HPM and choose **Update** for the managed package.
- HPM manages the code; the app's `githubRawUrl` field is informational only.

## Important
- This package has not been compiled or exercised on the user's hub. Do not promote it as stable before live tests.
- The initial GitHub username is unknown, so the template URLs intentionally contain placeholders.
- HPM documentation: https://hubitatpackagemanager.hubitatcommunity.com/devs1.html
