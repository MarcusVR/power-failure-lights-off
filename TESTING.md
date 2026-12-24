# Testing and Safety Checklist

**This beta is not validated on a real C-8 Pro.** Do not rely on it as a protective electrical safety system.

1. Confirm the app code saves in **Apps Code** without a compilation error.
2. Keep **Dry Run ON**, select one safe test light, and enable logs.
3. Verify the app instance is in **Apps**, not duplicated.
4. Verify `powerRecovery` delivery on your target firmware using hub logs and app logs; do not assume it is delivered.
5. Verify fixed, solar (including overnight), and mode period behavior.
6. Verify indicator confirmation and no OFF when confirmation fails.
7. Select a known `PowerMeter` (e.g., washing machine Shelly) and check `Current States > power` and event history.
8. Confirm the meter is never sent an ON/OFF/refresh command by this app.
9. Check fresh readings, stale readings, missing values, duplicate selections, and empty groups.
10. Confirm power diagnostics never trigger or block the shutdown path.
11. Only after validation, consider turning Dry Run off for safe target devices.

Power reports may be stale even when a device appears reachable. A recent driver event is not proof of supply restoration.
