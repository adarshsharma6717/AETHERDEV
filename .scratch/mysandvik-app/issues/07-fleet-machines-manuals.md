# 07: My fleet, Machines and Manuals

**What to build:** The **User** opens the My fleet hub, sees the **Machines** of the current **Account** with status pills, opens a **Machine** detail screen, lists its electronic **Manuals** and reads one in a viewer. Data comes from mock **Machine** and **Manual** repositories.

**Blocked by:** 03

**Status:** ready-for-agent

- [ ] Screens F1, F1a, F2, F3, F4 and F5 match the Figma (built without Figma access, see caveats)
- [x] Machines shown depend on the selected **Account**
- [x] **Machine** status is shown with the status pill component
- [x] ViewModel tests cover machine list, detail and manual loading

**Caveats:** Figma frames F1-F5 were not read, so layout, copy and the 5 Machines / 7 Manuals of mock data are invented; F1a was not identified and is not built separately (the empty state is shown inside the lists). Re-check in ticket 12. Flow: hub (status counts) -> machine list -> detail -> manuals -> viewer. The viewer renders placeholder text pages, not PDFs. Switching Account returns the fleet to the hub. A `ServiceDue` pill was added to the design system. Android system back is not wired.
