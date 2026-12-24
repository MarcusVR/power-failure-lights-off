# Configuration reference

| Setting | Purpose | Default |
|---|---|---|
| Language | English (US) / Portuguese (Brazil) | en-US |
| Target devices | Switch-capable devices to turn OFF | Required |
| Initial delay | Wait after `powerRecovery` | 45 seconds |
| Verification delay/unit | Wait between OFF verification rounds | 30 seconds |
| Maximum retries | Additional OFF rounds for ON/UNKNOWN | 3 |
| Confirmation policy | Disabled, during window, always, or window only | Disabled |
| Indicator devices | Lights used as supporting evidence | None |
| Window start/end | Local hub time; overnight supported | Unset |
| Minimum indicators | Required qualifying ON count | 1 |
| Indicator settle | Wait after supported `refresh()` commands | 5 seconds |
| Evidence rule | Currently ON or OFF-before/new-ON-after | Currently ON |
| Cooldown | Suppress new events after cycle | 300 seconds |
| Dry run | Log OFF attempts without executing | On |
| GitHub raw update URL | Informational field for manual updates | Blank |

**Policies:** `window` requires confirmation inside the window but bypasses it outside. `windowOnly` requires confirmation inside and skips events outside. `always` requires confirmation at any time. `disabled` uses only `powerRecovery`.

**Transition evidence:** A prior OFF snapshot must exist, and the device must report a new ON event after `powerRecovery`. The app snapshots indicators periodically and on switch events. A hub outage can prevent fresh events; this rule may fail closed.

**Verification:** OFF/ON/UNKNOWN reflect reported states, not guaranteed physical outcomes. ON and UNKNOWN are retried, never more than the configured number. In dry-run, unchanged ON states are expected.
