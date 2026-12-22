# My Sandvik Mobile

A mobile and desktop app that extends the My Sandvik web portal to customers in the field, covering ordering, fleet and manuals, with offline use.

## Language

**User**:
The person who signs in to the app.
_Avoid_: Customer, profile

**Account**:
A customer company or site on whose behalf a **User** orders and views a fleet. A **User** can switch between **Accounts**.
_Avoid_: User, profile, tenant

**Machine**:
A unit in an **Account**'s fleet.
_Avoid_: Equipment, asset

**Manual**:
An electronic document describing a **Machine**.
_Avoid_: Document, guide

**IPC**:
The illustrated parts catalogue of a **Machine**, where each **Part** is a hotspot on an illustration.
_Avoid_: Parts diagram

**Part**:
A component shown in an **IPC** that can be added to the **Cart**.
_Avoid_: Spare, component

**Product**:
An item orderable in the Shop.
_Avoid_: Item, SKU

**Cart**:
The set of **Products** and **Parts** a **User** intends to buy or get a quote for.
_Avoid_: Basket

**Order**:
A purchase of the contents of a **Cart**.
_Avoid_: Purchase, transaction

**Quote Request**:
A request for a price quote on the contents of a **Cart**, distinct from an **Order**.
_Avoid_: Quotation, discount request

**Pending Order**:
An **Order** placed while offline that is saved and not yet sent.
_Avoid_: Draft, queued order
