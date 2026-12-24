# Test plan and troubleshooting

## Preflight
- Back up the hub; confirm hub time zone and clock.
- Select one noncritical test light; enable dry run.
- Install the app, press Done, and verify its initialization log.
- Inspect App Status for the `powerRecovery` subscription and scheduled indicator snapshot.

## Test cases
1. **Manual reboot:** should not initiate an OFF cycle unless a `powerRecovery` event is actually emitted.
2. **Platform update reboot:** same expectation; inspect Hub Events.
3. **Real power recovery:** confirm whether the custom app handler receives `powerRecovery`; the Hub Events log alone is not enough.
4. **Disabled confirmation:** verify the initial delay and dry-run OFF log.
5. **Window confirmation:** test inside and outside the configured hours, including an overnight interval.
6. **Minimum count:** with fewer qualifying indicators, no OFF should be sent.
7. **Transition mode:** require a prior OFF snapshot and a new post-event ON event. Missing events should fail closed.
8. **Retries:** use a noncritical device that stays ON in test; verify initial attempt plus configured retries.
9. **Unknown state:** confirm warning and bounded retries.
10. **Duplicates:** verify active-cycle suppression and cooldown.
11. **Localization:** change en-US to pt-BR and back; ensure settings persist.
12. **Manual update:** import a newer raw file and reopen the installed app to reinitialize subscriptions.

## Troubleshooting
- No handler log: inspect App Status subscriptions and Hub Events; the firmware may not expose `powerRecovery` to custom apps.
- Indicator not qualifying: check current switch state, driver refresh support, time window, and event history.
- OFF command logged but light remains on: check the device's event/command history, network and driver behavior.
- No update: verify raw URL returns Groovy text, not a GitHub HTML page.

**No physical or firmware-specific test has been performed as part of this package.**
