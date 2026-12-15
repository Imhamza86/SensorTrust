# Privacy

The current prototype uses generated demo values and does not request runtime permissions or transmit sensor data. No analytics, accounts, cloud sync or remote inference are implemented.

When hardware acquisition is added, collection should be explicit, foreground-scoped by default, visibly indicated, and stopped when the user ends the session or the app leaves the supported lifecycle state. Raw sensor traces should remain on-device unless a future export action is explicitly initiated by the user. Any export must explain its contents and destination.
