# Changelog

All notable changes to this project are documented here. Beta versions have not been validated on target hardware.

## [1.4.4-beta] - 2026-12-24
### Added
- Optional read-only `PowerMeter` diagnostics for multiple Shelly, Tuya, or other compatible devices.
- Two configurable logical monitoring groups with labels.
- Monitoring delay, maximum measurement age, and detailed logs.
- UNKNOWN/STALE handling for absent, invalid, or old power reports.
### Safety
- Metering never sends ON/OFF or refresh commands to monitoring devices.
- Metering does not block, authorize, or trigger light shutdown.
- `powerRecovery` remains the exclusive shutdown trigger.
### Limitations
- Driver compatibility and event freshness depend on individual integrations.
- No hardware or firmware validation has been completed.

## [1.4.3-beta] - 2026-12-24
- Added fixed, sunrise/sunset, and hub mode period choices and solar offsets (experimental).

## [1.4.2-beta] - 2026-12-24
- Changed app menu placement from Automations to Apps.

## [1.4.1-beta] - 2026-12-24
- Added repository URLs and HPM packaging.

## [1.4.0-beta.1] - 2026-12-24
- Initial public beta packaging and MIT license.

## [1.3.0] - 2026-12-24
- Added EN-US / PT-BR interface selection.

## [1.2.0] - 2026-12-24
- Added optional indicator confirmation and retries.

## [1.1.0] - 2026-12-24
- Added configurable delays and verification.

## [1.0.0] - 2026-12-24
- Initial experimental implementation.
