# 09: Search

**What to build:** The **User** searches across **Products**, **Parts**, **Machines** and **Manuals**, sees results grouped by type (or an empty state), and opens a result directly.

**Blocked by:** 05, 07

**Status:** ready-for-agent

- [ ] Screens S1 and S2 match the Figma
- [x] Results are grouped by type and an empty-results state is shown when nothing matches
- [x] Opening a result navigates to the matching detail screen
- [x] ViewModel tests cover grouping and the empty state

**Caveats:** Figma was not readable, so S1 and S2 are built from design-system patterns; the Figma match is left unchecked for ticket 12. Search matches names, part numbers, serial numbers and manual titles, case-insensitively, within the selected Account's fleet. Opening a Part shows it selected in its Machine's IPC.
