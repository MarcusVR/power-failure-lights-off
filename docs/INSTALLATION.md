# Installation and GitHub publication

## Publish on GitHub
1. Sign in to GitHub and choose **New repository**.
2. Name it `power-failure-lights-off`, choose **Public**, and create an empty repository (do not auto-generate a README or license if uploading this complete package).
3. Extract the provided ZIP and upload **the contents of the `power-failure-lights-off` folder**, preserving `apps/` and `docs/` paths. Commit the files to `main`.
4. Check that `apps/PowerFailureLightsOff.groovy` is accessible via **Raw** and that README and LICENSE appear in the repository root.
5. Replace `YOUR_GITHUB_USERNAME` in the docs with your actual GitHub username. Do not assume the author's personal name is the account handle.
6. Create a release tag such as `v1.4.0-beta.1` after review. Do not call this production-ready without live tests.

## Install in Hubitat
1. Enable developer options under **Settings**.
2. Open **Apps Code > Add App**.
3. Use **Import** with the GitHub raw URL, or paste the `.groovy` file directly; **Save**.
4. Go to **Automations > Add User Automation**, select **Power Failure Lights OFF**, and install it.
5. Select only a harmless test light initially. Leave **Dry run** enabled.
6. Choose English or Portuguese in the app UI and configure optional indicators.
7. Check logs after a real event; do not intentionally interrupt hub power merely to test.

## Manual updates
1. Back up the hub and read release notes.
2. Open **Apps Code** and select the installed code.
3. Choose **Import**, use the GitHub Raw URL, and save.
4. Open the installed app and press **Done/Update** to reinitialize subscriptions.
5. Check settings and logs; keep dry run on until validated.

**Note:** The `githubRawUrl` input is a reminder, not an automatic updater. Automatic code replacement from an arbitrary URL is deliberately not implemented.
