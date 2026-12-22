# 05: Shop browsing

**What to build:** The **User** opens Shop, browses categories, sees a **Product** list, and opens a **Product** detail screen with its specifications. Data comes from a mock **Product** repository.

**Blocked by:** 03

**Status:** ready-for-agent

- [ ] Screens P1, P2 and P3 match the Figma (built without Figma access, see caveats)
- [x] **Product** entity and repository live in `:domain` with a mock in `:data-mock`
- [x] ViewModel tests cover category browsing, list and detail loading

**Caveats:** The Figma MCP call limit is still reached, so P1-P3 were built from the design system and Home patterns, not read from the frames. Layout, copy and the 11-product catalogue are invented; re-check against Figma in ticket 12. Category and product names are English mock data; labels are translated. "Add to cart" is a no-op until ticket 06. All categories share one Package icon. Back at the Shop root has no action; Android system back is not wired.
