# 11: Offline mode

**What to build:** A fake `ConnectivityMonitor` with a toggle in More simulates going offline. While offline, an offline banner shows, Home, My fleet, **Manuals** and **Machines** still open, and placing an **Order** creates a **Pending Order**. The Pending orders list shows what is unsent. When connectivity returns the **Pending Orders** are sent automatically and a notification says so. Everything is simulated in memory, with no real persistence.

**Blocked by:** 04, 06, 07, 10

**Status:** ready-for-agent

- [ ] Screens O1 to O11 match the Figma
- [ ] Toggling connectivity updates the banner and screen states
- [ ] An **Order** placed offline becomes a **Pending Order** and appears in Pending orders
- [ ] Going back online sends all **Pending Orders** and publishes a notification
- [ ] ViewModel tests cover the offline order, flush on reconnect and the notification
