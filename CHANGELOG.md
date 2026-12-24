# Changelog

All notable changes to the Power Failure Lights OFF project
will be documented in this file.

This project follows Semantic Versioning principles.

## [1.4.3-beta] - 2026-12-24

### Added
- Support for Hubitat sunrise and sunset times.
- Support for Hubitat location modes.
- Configurable period selection:
  - Fixed time.
  - Sunrise / Sunset.
  - Hub Mode.
- Configurable sunrise and sunset offsets in minutes.
- Selection of allowed Hubitat modes.
- Dynamic configuration fields based on the selected period type.
- English (EN-US) and Portuguese (PT-BR) labels for the new settings.

### Changed
- Extended the confirmation period configuration.
- Solar times are evaluated dynamically using Hubitat methods.
- Hub mode conditions use the current location mode.
- Preserved the powerRecovery event as the exclusive shutdown trigger.
- Preserved GitHub and HPM integration.

### Notes
- Experimental beta release.
- Solar periods crossing midnight require validation.
- Hub mode selection requires testing on the target firmware.
- Physical shutdown behavior has not been validated.
- Dry Run remains enabled by default.

## [1.4.2-beta] - 2026-12-24

### Changed
- Changed application menu placement from Automations to Apps.
- Updated application navigation for Hubitat Elevation.
- Preserved existing shutdown and confirmation functionality.

### Fixed
- Corrected application placement in the Hubitat user interface.

## [1.4.1-beta] - 2026-12-24

### Added
- GitHub repository integration.
- Application import URL.
- Documentation link.
- Hubitat Package Manager (HPM) support.
- Package manifest for installation and updates.
- Repository manifest for HPM distribution.

### Changed
- Updated developer information.
- Configured the official GitHub repository:
  MarcusVR/power-failure-lights-off.

### Security
- Dry Run enabled by default.
- No automatic execution of remotely downloaded code.

## [1.4.0-beta.1] - 2026-12-24

### Added
- Initial
