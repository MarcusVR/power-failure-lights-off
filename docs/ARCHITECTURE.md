# Architecture and safety notes

The only shutdown trigger is the Hubitat location event named `powerRecovery`. A previous user-supplied C-8 Pro log showed `systemStart` at 10:28:45.339 and `powerRecovery` at 10:28:45.351 on December 24, 2026, following a reported power outage. Other manual reboot and update records lacked that event. This is evidence, not proof of delivery to custom apps or universal trigger semantics.

The event opens one cycle, stores a pre-event indicator snapshot, and schedules initial processing. Optional confirmation can request `refresh` on supported indicator devices, then evaluates current ON or strict OFF-before/new-ON-after evidence. A passing cycle sends OFF to selected switches, checks reported states, and retries ON/UNKNOWN up to a bounded count. A cooldown suppresses duplicates after completion.

**Design choices:** No `systemStart` fallback (avoids normal reboot triggers); no battery sensor requirement; no automatic remote-code execution; dry run on by default; bounded retries; selected devices only.

**Known limitations:** No direct mains verification; device status may be stale; `powerRecovery` app subscription unverified on beta 2.5.3.158; strict transition may miss genuine outages; scheduler timing may vary during boot; duplicate suppression is best-effort. Treat all results as software observations, not electrical safety certification.
