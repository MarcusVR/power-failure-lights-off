# Architecture

`powerRecovery` (location event) is the only shutdown trigger. The app schedules confirmation and OFF verification. Indicator events maintain a baseline but never trigger shutdown.

Power monitoring runs independently as a scheduled, read-only diagnostic after `powerRecovery`. It selects devices by `capability.powerMeter`, reads `power`, and examines recent `power` events. It does not send commands to meters and does not affect OFF decisions.

Group A and Group B are labels, not electrical topology. Group totals sum only distinct, fresh selected meter readings. The `UNKNOWN/STALE` classification is diagnostic only.

Safety defaults: Dry Run on; power diagnostics off; no dependency on battery/power-source devices.
