# 08: IPC and Parts

**What to build:** From a **Machine**, the **User** opens its **IPC**, taps hotspots to select a **Part** (for example Part 10 or Part 13), sees its details, and adds it to the **Cart**.

**Blocked by:** 06, 07

**Status:** ready-for-agent

- [ ] Screens F6, F6 Part 10 selected and F6 Part 13 selected match the Figma, using the IPC hotspot and add-to-cart components
- [x] Selecting a hotspot shows the **Part** details
- [x] Adding a **Part** puts it in the **Cart** for the current **Account**
- [x] ViewModel tests cover part selection and add to cart

**Caveats:** Figma was not readable, so F6 and its selected variants are built from design-system patterns (a placeholder illustration with positioned hotspots; selection state stands in for the "Part 10/13 selected" frames). Parts are added to the Cart as Products with id `part:<partNumber>`. Figma match is left unchecked for ticket 12.
