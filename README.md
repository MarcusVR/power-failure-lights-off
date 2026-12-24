# Power Failure Lights OFF

**Version:** 1.4.4-beta (experimental)  
**Developer:** Marcus Vinícius Rocha da Silva  
**License:** MIT  
**Hubitat:** C-8 Pro; target firmware 2.5.3.158 beta (not validated on hardware)

## Overview
A custom Hubitat app that listens for the location event `powerRecovery` and optionally sends `OFF` to selected `capability.switch` devices. Optional indicator confirmation, retries, fixed/solar/mode periods, and read-only energy diagnostics are provided.

## New in 1.4.4-beta
- Select multiple power-monitoring devices by Hubitat `capability.powerMeter`, independent of manufacturer.
- Assign devices to two **logical** groups (e.g., Laundry and Lighting). These labels do not establish actual circuit topology.
- Log watts and mark absent, invalid, or old measurements as `UNKNOWN/STALE`.
- Optional delay before a diagnostic sample, maximum reading age, and detailed per-device logs.
- Monitoring is **read-only**: no ON/OFF/refresh commands to monitored meters, no change to shutdown authorization.

## Requirements
The selected device's Hubitat driver must implement `PowerMeter` and publish a numeric `power` attribute in watts. Shelly and Tuya devices are eligible only when their installed drivers meet this requirement. Not all models/drivers do.

## Install / Update
1. Upload `apps/PowerFailureLightsOff.groovy` and the JSON manifests to the repository at their existing paths.
2. Commit the update to `main`.
3. In Hubitat Package Manager, choose **Update** for the existing package. If unavailable, check the manifest version and raw file URL.
4. Open the existing app instance in **Apps** and save preferences. Avoid creating a duplicate instance.
5. Leave **Dry Run** enabled until verified.

**HPM package URL:** `https://raw.githubusercontent.com/MarcusVR/power-failure-lights-off/main/packageManifest.json`

## Important limitations
- `powerRecovery` delivery to custom apps must be verified on the target firmware.
- A meter's 0 W value does not prove an outage or restoration.
- A recent `power` event indicates only that the driver reported recently; it is not an independent proof of mains power.
- Group sums cover selected loads, not necessarily a complete electrical circuit. A meter selected twice is only counted once.
- No remote device code is downloaded or executed by the app.
- Solar and mode period logic remains experimental and must be tested.

See [Configuration](docs/CONFIGURATION.md), [Testing](docs/TESTING.md), and [HPM](docs/HPM.md).
