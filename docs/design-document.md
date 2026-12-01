# CSE351 Term Project — Design Document
## Restaurant Ordering & Kitchen Management System

**Team Members:** Member A (Menu & Order), Member B (Kitchen & Queue), Member C (Lifecycle, Notifications & CLI)  
**Target Platform:** Java 17, Maven, JUnit 5 (In-Memory CLI Application)

---

## 1. Project Summary

### 1.1 Problem & Purpose
In busy restaurants, waiters must rapidly compose customized customer orders (with add-ons, quantities, special notes, and urgency flags), while kitchen staff need an organized queue that can adapt to changing service conditions (FIFO, urgent priority, or shortest preparation time), surface allergen warnings, track strict order lifecycles, and recover from accidental status updates.

This project implements an in-memory **Restaurant Ordering & Kitchen Management System** via a clean Command Line Interface (CLI) designed around **six Gang of Four (GoF) design patterns** across all three categories:
- **Creational:** Builder (`OrderBuilder`, `OrderDirector`, `Order`)
- **Structural:** Decorator (`MenuItem`, `AddOnDecorator`, concrete items & add-ons)
- **Behavioral:** Command (`KitchenCommand`, `KitchenQueue`), State (`OrderState`, 5 concrete states), Strategy (`QueueOrderingStrategy`, 3 strategies), Observer (`OrderObserver`, `KitchenDisplay`, `WaiterNotifier`)

### 1.2 Actors
1. **Waiter**: Views the categorized menu (`menu`), builds customized or preset orders (`new-order`, `add`, `preset`), submits them (`submit`), cancels unstarted orders (`cancel`), views receipts (`receipt`), and delivers ready orders (`deliver`).
2. **Kitchen Staff**: Inspects the pending queue (`kitchen queue`), switches ordering policies at runtime (`kitchen strategy`), pulls the next order (`kitchen next`), marks orders ready (`kitchen ready`), and undoes mistaken preparation/ready transitions (`undo`).

### 1.3 Functional Requirements (FR1–FR9)
| ID | Requirement | Primary Pattern(s) |
|---|---|---|
| **FR1** | Categorized menu (`STARTER`, `MAIN`, `DRINK`, `DESSERT`) with unit price and base prep time | — (`MenuCatalog`) |
| **FR2** | Unlimited add-on customization (`extra-cheese`, `bbq-sauce`, `large-size`, `bacon`, `jalapeno`, `oat-milk`) dynamically summing price, description, ETA, and allergens | **Decorator** |
| **FR3** | Step-by-step order construction with table number, items + quantities, notes, priority (`NORMAL`/`URGENT`); rejects empty or tableless orders | **Builder** |
| **FR4** | Kitchen queue accepting submitted orders encapsulated as commands | **Command** |
| **FR5** | Order lifecycle (`PLACED`, `PREPARING`, `READY`, `DELIVERED`, `CANCELLED`); cancellation permitted only in `PLACED`; invalid transitions throw errors | **State** |
| **FR6** | Runtime-switchable queue ordering (`fifo`, `priority`, `shortest`) | **Strategy** |
| **FR7** | Automatic notifications to kitchen display and waiter on status changes | **Observer** |
| **FR8** | Timestamped command audit log and selective `undo` (reverts `PREPARE` and `MARK_READY`; rejects `DELIVER` and `CANCEL`) | **Command**, **State** |
| **FR9** | Itemized receipt showing line items, add-ons, quantities, total price, ETA, and allergens | **Decorator**, **Builder** |

### 1.4 Differentiating Features
1. **Allergen Alerts**: Add-ons and base items carry allergen tags (`milk`, `oats`, `gluten`, `eggs`). `KitchenDisplay` prominently emits `[ALLERGEN ALERT: ...]` whenever an observed order contains allergens.
2. **Dynamic ETA Calculation**: Add-ons contribute preparation minutes alongside base item times; total ETA is automatically aggregated per order and printed on receipts and kitchen alerts.
3. **Urgent Order Handling**: Orders support an `--urgent` flag (`OrderPriority.URGENT`), allowing `PriorityStrategy` to jump them ahead of normal orders at runtime.
4. **Safe Kitchen Undo**: `PrepareOrderCommand.undo()` both reverts `PREPARING -> PLACED` and re-inserts the order into `KitchenQueue`, while `MarkReadyCommand.undo()` reverts `READY -> PREPARING`.

---

## 2. Architecture & Package Dependencies

Dependencies are strictly unidirectional (acyclic):

```
restaurant.Main
  └── restaurant.cli (RestaurantCli, CommandParser)
        ├── restaurant.menu & restaurant.menu.addon
        ├── restaurant.kitchen & restaurant.kitchen.strategy
        │     └── restaurant.order
        │           ├── restaurant.order.state
        │           └── restaurant.notification
        └── restaurant.notification
```

- `menu` and `menu.addon` have zero dependencies on `order`, `kitchen`, or `cli`.
- `notification` defines `OrderObserver` and `OrderNotification` independently so `Order` notifies observers without creating a cyclic dependency between `order` and `notification`.
- `kitchen` depends on `order` (acting as Invoker on `Order` receivers) and never calls back into `cli`.

---

## 3. Design Pattern Descriptions & Trade-Off Analysis

### 3.1 Decorator (Structural) — Menu Items & Add-Ons
- **Problem:** Customers can combine any base item with any sequence or repetition of add-ons (e.g., double cheese, BBQ sauce, large size). Subclassing every combination (`ExtraCheeseBbqBurger`) causes combinatorial class explosion.
- **Roles:**
  - `Component`: `MenuItem`
  - `ConcreteComponent`: `Burger`, `Pizza`, `CaesarSalad`, `Coffee`, `Lemonade`, `Cheesecake` (extending `BaseMenuItem`)
  - `Decorator`: `AddOnDecorator`
  - `ConcreteDecorator`: `ExtraCheese`, `BbqSauce`, `LargeSize`, `CrispyBacon`, `Jalapeno`, `OatMilk`
- **Alternatives Considered:**
  1. Static inheritance subclasses per combination (unmaintainable).
  2. Storing a `List<AddOn>` inside `MenuItem` with `if/else` or `switch` blocks for price, prep time, and allergens, which violates the Open/Closed Principle whenever a new add-on is introduced.
- **Trade-Offs / Costs:** Introduces many small classes (`AddOnDecorator` + 6 concrete decorators), deeper object wrapping chains during debugging, and makes `instanceof` checks against concrete base classes unreliable (solved by relying purely on `MenuItem` polymorphism).

### 3.2 Builder (Creational) — Order Construction & Presets
- **Problem:** An `Order` comprises table number, multiple line items with quantities, optional notes, priority, and observers. It must never exist in a partially constructed or invalid state (e.g., missing table or zero items).
- **Roles:**
  - `Builder`: `OrderBuilder` (`forTable()`, `addItem()`, `note()`, `priority()`, `urgent()`, `addObserver()`, `build()`)
  - `Product`: `Order`
  - `Director`: `OrderDirector` (`constructQuickBreakfast()`, `constructKidsMenu()`)
- **Alternatives Considered:**
  1. Telescoping constructors (hard to read and error-prone with optional notes/priority).
  2. Mutable `Order` with public setters (allows invalid intermediate states before items or table number are assigned).
- **Trade-Offs / Costs:** Adds `OrderBuilder` and `OrderDirector` classes plus validation boilerplate inside `build()`, which adds modest ceremony for simple orders in exchange for guaranteed domain invariants.

### 3.3 Command (Behavioral) — Kitchen Queue, Audit Log & Undo
- **Problem:** Kitchen actions (start preparing, mark ready, deliver, cancel) must be decoupled from CLI parsing so they can be queued, logged for auditing, and selectively undone.
- **Roles:**
  - `Command`: `KitchenCommand` (`execute()`, `undo()`, `isUndoable()`)
  - `ConcreteCommand`: `PrepareOrderCommand`, `MarkReadyCommand`, `DeliverOrderCommand`, `CancelOrderCommand`
  - `Invoker`: `KitchenQueue`
  - `Receiver`: `Order`
  - `Client`: `RestaurantCli`
- **Alternatives Considered:** Direct method calls from `RestaurantCli` to `order.start()` or `order.markReady()`. That approach would scatter logging and undo-rollback logic across CLI handlers.
- **Trade-Offs / Costs:** Requires a dedicated class per operation and careful state-restoration logic in `undo()` (for instance, `PrepareOrderCommand.undo()` must both revert the state and re-insert the order into `KitchenQueue`).

### 3.4 State (Behavioral) — Order Lifecycle Management
- **Problem:** Allowed operations depend strictly on the order's current lifecycle phase (e.g., cancellation is legal only while `PLACED`; delivery requires `READY`). Scattered `if (status == ...)` checks across `Order` become brittle as states grow.
- **Roles:**
  - `Context`: `Order`
  - `State`: `OrderState` (`start()`, `markReady()`, `deliver()`, `cancel()`, `revert()`)
  - `ConcreteState`: `PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState`, `CancelledState` (via `AbstractOrderState`)
- **Alternatives Considered:** An `enum` with `switch` statements or a transition lookup table. While shorter for 5 states, a single `Order` class ends up owning all transition rules.
- **Trade-Offs / Costs:** Spreads transition logic across 5 state classes, making global overview harder without a state diagram (`docs/uml/state-diagram.puml`). `AbstractOrderState` mitigates code duplication by centralizing invalid-transition errors.

### 3.5 Strategy (Behavioral) — Queue Ordering Policies
- **Problem:** Kitchen prioritization needs vary during service: standard FIFO, prioritizing urgent tables, or clearing quick items first via shortest preparation time.
- **Roles:**
  - `Context`: `KitchenQueue`
  - `Strategy`: `QueueOrderingStrategy`
  - `ConcreteStrategy`: `FifoStrategy`, `PriorityStrategy`, `ShortestPrepTimeStrategy`
- **Alternatives Considered:** Hardcoded `if/else` sorting inside `KitchenQueue` or inline `Comparator` lambdas. Named strategy classes make each policy explicit, testable, and extensible without touching `KitchenQueue`.
- **Trade-Offs / Costs:** Adds three small strategy classes and requires re-sorting pending orders whenever `setStrategy()` is invoked at runtime.

### 3.6 Observer (Behavioral) — Real-Time Status & Allergen Notifications
- **Problem:** When an order changes state, both the kitchen display and the waiter must be alerted without tightly coupling `Order` to output UI components.
- **Roles:**
  - `Subject`: `Order`
  - `Observer`: `OrderObserver`
  - `ConcreteObserver`: `KitchenDisplay`, `WaiterNotifier`
- **Alternatives Considered:** Direct calls from `Order` to display classes (tight coupling) or polling loops checking order statuses repeatedly (wasteful and unsuitable for a synchronous CLI).
- **Trade-Offs / Costs:** Notification order follows registration order, observers that are never detached stay referenced by long-lived orders, and control flow becomes slightly more indirect during debugging.

---

## 4. Pattern Mapping & Diagrams

- **Full Pattern Mapping Table:** [pattern-mapping.md](pattern-mapping.md)
- **AI Tool Usage Disclosure:** [ai-usage.md](ai-usage.md)
- **UML Diagrams (`docs/uml/`):**
  - System Class Diagram: [class-diagram.puml](uml/class-diagram.puml)
  - Order Lifecycle State Diagram: [state-diagram.puml](uml/state-diagram.puml)
  - Decorator Sequence Diagram: [seq-decorator.puml](uml/seq-decorator.puml)
  - Builder Sequence Diagram: [seq-builder.puml](uml/seq-builder.puml)
  - Command Sequence Diagram: [seq-command.puml](uml/seq-command.puml)
  - State Sequence Diagram: [seq-state.puml](uml/seq-state.puml)
  - Strategy Sequence Diagram: [seq-strategy.puml](uml/seq-strategy.puml)
  - Observer Sequence Diagram: [seq-observer.puml](uml/seq-observer.puml)

### 4.1 Embedded Architecture Overview (Mermaid)

```mermaid
flowchart LR
  CLI["RestaurantCli (Client)"] --> Builder["OrderBuilder + OrderDirector (Builder)"]
  CLI --> Cmd["KitchenCommand x4 (Command)"]
  Builder --> Order["Order (Context + Subject + Product)"]
  Order --> Menu["MenuItem + AddOnDecorator (Decorator)"]
  Cmd --> Queue["KitchenQueue (Invoker + Strategy Context)"]
  Queue --> Strategy["QueueOrderingStrategy x3 (Strategy)"]
  Queue --> Order
  Order --> State["OrderState x5 (State)"]
  Order --> Observer["KitchenDisplay & WaiterNotifier (Observer)"]
```

### 4.2 Embedded Order Lifecycle (Mermaid)

```mermaid
stateDiagram-v2
  [*] --> PLACED
  PLACED --> PREPARING : start()
  PLACED --> CANCELLED : cancel()
  PREPARING --> READY : markReady()
  PREPARING --> PLACED : revert() [undo]
  READY --> DELIVERED : deliver()
  READY --> PREPARING : revert() [undo]
  DELIVERED --> [*]
  CANCELLED --> [*]
```
