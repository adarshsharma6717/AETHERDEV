# 06: Cart, Order and Quote Request

**What to build:** The **User** adds **Products** to the **Cart**, edits quantities or removes items, reviews the order, and either places an **Order** (with a confirmation) or submits a **Quote Request** (with its own confirmation). The **Cart** belongs to the selected **Account**. Both flows are distinct, per the glossary.

**Blocked by:** 05

**Status:** ready-for-agent

- [ ] Screens C1, C2, C3 and C4 match the Figma
- [ ] Add, update quantity and remove work and totals stay correct
- [ ] Placing an **Order** and submitting a **Quote Request** are separate use cases with separate confirmations
- [ ] Switching **Account** does not leak the other **Account**'s **Cart**
- [ ] ViewModel tests cover the cart operations, order and quote request
