# 06: Cart, Order and Quote Request

**What to build:** The **User** adds **Products** to the **Cart**, edits quantities or removes items, reviews the order, and either places an **Order** (with a confirmation) or submits a **Quote Request** (with its own confirmation). The **Cart** belongs to the selected **Account**. Both flows are distinct, per the glossary.

**Blocked by:** 05

**Status:** ready-for-agent

- [ ] Screens C1, C2, C3 and C4 match the Figma (built without Figma access, see caveats)
- [x] Add, update quantity and remove work and totals stay correct
- [x] Placing an **Order** and submitting a **Quote Request** are separate use cases with separate confirmations
- [x] Switching **Account** does not leak the other **Account**'s **Cart**
- [x] ViewModel tests cover the cart operations, order and quote request

**Caveats:** Figma frames C1-C4 were not read (call limit); layout and copy are invented, re-check in ticket 12. The Cart opens from a cart button with item badge in the Shop header, as a full-screen overlay. Orders and Quote Requests are placed from the review step (C2), which offers both. Order and quote references are mock numbers. Offline Pending Orders arrive in ticket 11.
