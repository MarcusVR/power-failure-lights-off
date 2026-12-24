# Configuration (v1.4.4-beta)

## Shutdown devices
Select only safe-to-switch `capability.switch` devices. **Do not select your washing-machine Shelly as a shutdown target.**

## Confirmation
- Disabled: proceed after `powerRecovery` without indicators.
- Require during period: indicators required only inside selected period.
- Always require: indicators required for every cycle.
- Run only during period: skip shutdown outside selected period.

## Periods
Fixed start/end, solar start/end with minute offsets, or selected hub modes. A period is a condition, not a new trigger.

## Read-only power monitoring
1. Enable **Power diagnostics**.
2. Group A name: `Laundry`; select the washing machine Shelly 1PM (if its driver exposes `PowerMeter`).
3. Group B name: `Lighting`; select other metering devices if available.
4. Set reading delay (default 15 seconds) and maximum reading age (default 10 minutes).
5. Enable per-meter logs and keep Dry Run on.

### How readings are interpreted
- `power` is instantaneous W, not accumulated kWh (`energy`).
- A numeric value with a recent `power` event is reported as a fresh observation.
- Missing/negative/non-numeric values or no recent event are `UNKNOWN/STALE`.
- A fresh 0 W reading does not prove an outage.
- Two logical groups are provided; the app does not discover circuit wiring.
- Monitoring does not control selected power meters or affect the OFF decision.

## Language
EN-US is the default; PT-BR is selectable in the first section. Diagnostic log keywords remain stable for troubleshooting.
