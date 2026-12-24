# Power Failure Lights OFF

**Version:** 1.4.0-beta.1 (experimental)  
**Developer:** Marcus Vinícius Rocha da Silva  
**License:** MIT  
**Target tested by user log only:** Hubitat C-8 Pro, platform beta 2.5.3.158. **The app itself has not been tested on the hub.**

A Hubitat custom Groovy automation that listens exclusively for the hub `powerRecovery` location event, optionally corroborates the outage using selected indicator lights, and sends OFF commands to user-selected devices exposing `capability.switch`.

## Features
- UI languages: English (US, default) and Portuguese (Brazil).
- Configurable initial delay, verification interval (seconds/minutes), retry count and cooldown.
- Optional indicator confirmation in a user-defined time window (including overnight windows).
- Evidence modes: currently ON, or previously OFF followed by a newly reported ON event.
- Logs ON/OFF/UNKNOWN; retries ON and UNKNOWN up to the configured limit.
- Dry-run mode enabled by default.
- Manual updates through Hubitat **Apps Code > Import**, using a GitHub raw source URL. No automatic remote code execution.

## Critical limitations
- The hub log showed `powerRecovery` 12 ms after `systemStart` on December 24, 2026; this does **not** prove that custom app subscriptions receive that event. Validate on your platform before production.
- `powerRecovery` alone does not prove a whole-house power outage. An indicator ON state is only supporting evidence.
- Cached `switch` states can be stale; a reported OFF is not physical proof.
- Transition mode may miss a real outage when the device never sends a fresh ON event.
- Dry-run verifies control flow, not physical device responses.
- The app does not verify mains voltage or independently detect grid restoration.
- Do not select critical outlets (refrigerators, network equipment, medical devices, etc.).

## Documentation
- [Installation and GitHub publication](docs/INSTALLATION.md)
- [Configuration and behavior](docs/CONFIGURATION.md)
- [Testing and troubleshooting](docs/TESTING.md)
- [Releasing and updating](docs/RELEASING.md)
- [Architecture and known limitations](docs/ARCHITECTURE.md)
- [Contributing](CONTRIBUTING.md)
- [Security](SECURITY.md)
- [Changelog](CHANGELOG.md)

## Update URL
After you create your GitHub repository, replace `YOUR_GITHUB_USERNAME` in the documentation and paste this **raw source URL** into Hubitat Apps Code > Import:

`https://raw.githubusercontent.com/YOUR_GITHUB_USERNAME/power-failure-lights-off/main/apps/PowerFailureLightsOff.groovy`

The app's optional **GitHub raw update URL** field is informational only; it does not perform an update. The Hubitat `definition(importUrl: ...)` property can also prefill the Import dialog once you know your actual repository URL.

## License
MIT © 2026 Marcus Vinícius Rocha da Silva. See [LICENSE](LICENSE).

- [HPM installation and publishing](docs/HPM.md)
