# 10-Minute English YouTube Presentation Script

**Target Duration:** ~9 minutes 30 seconds (leaves 30s buffer under the 10:00 limit)  
**Format:** Unlisted YouTube video, all 3 team members speaking, live CLI demonstration + UML & mapping table walkthrough.

---

## [0:00 – 1:00] Intro & Problem — Speaker: Member A
*(Screen: Title slide, then `docs/uml/class-diagram.puml` visible for ~10–15 seconds)*

- "Hello everyone! We are presenting our CSE351 term project: the **Restaurant Ordering & Kitchen Management System**."
- "In a busy restaurant, waiters need to build customized orders quickly—adding toppings, portion sizes, notes, and urgency flags—while the kitchen needs an organized queue that tracks order states safely, highlights allergens, and recovers from accidental status clicks."
- "To solve this cleanly, we built a Java 17 CLI application around **six GoF design patterns** centered on our `Order` domain object: **Builder** (creational), **Decorator** (structural), and four behavioral patterns—**Command**, **State**, **Strategy**, and **Observer**."
- "Here is our overall class diagram showing strictly unidirectional dependencies from `cli` down to `kitchen`, `order`, `menu`, and `notification`."

---

## [1:00 – 3:30] Customization & Order Creation (Decorator + Builder) — Speaker: Member A
*(Screen: Decorator & Builder Mapping Table for ~10–15s, then large-font terminal running `menu`, `new-order`, `add`, `submit`, `receipt`)*

- "First, let's look at **Decorator** and **Builder**. Why Decorator? Instead of creating subclasses like `ExtraCheeseBbqBurger` for every topping combination, `AddOnDecorator` wraps any `MenuItem` dynamically."
- "Let's inspect the menu in our live CLI (`menu`). We have four categories: Starter, Main Course, Drink, and Dessert, plus six add-on decorators."
- "Now let's create an order for Table 5 (`new-order --table 5`), add two burgers with extra cheese and BBQ sauce (`add burger --addon extra-cheese --addon bbq-sauce --qty 2`), and add one lemonade (`add lemonade --qty 1`)."
- "Notice how `OrderBuilder` validates the table number and non-empty items when we run `submit`. Immediately, the system outputs `Order #1 PLACED`, calculates the total `$32.00`, sums the ETA to `18 min`, and aggregates the `milk` allergen from `ExtraCheese`."
- "We also have `OrderDirector` for preset combos like `preset breakfast --table 3 --urgent`, which demonstrates Builder's reusable templates."

---

## [3:30 – 6:00] Kitchen Queue, Commands & Strategies (Command + Strategy) — Speaker: Member B
*(Screen: Command & Strategy Mapping Table for ~10–15s, then terminal running `kitchen next`, `kitchen ready 1`, `undo`, `kitchen strategy priority`, `kitchen strategy shortest`, `log`)*

- "Next, I'll cover the kitchen side: **Command** and **Strategy**."
- "Every kitchen action—`PrepareOrderCommand`, `MarkReadyCommand`, `DeliverOrderCommand`, and `CancelOrderCommand`—implements `KitchenCommand`. `KitchenQueue` acts as the Invoker, storing each command in an audit log and keeping an undo stack."
- "Let's run `kitchen next` to start Order #1, then `kitchen ready 1`. Suppose the chef clicked ready too early—running `undo` executes `MarkReadyCommand.undo()`, reverting Order #1 back to `PREPARING`."
- "What about queue prioritization? `KitchenQueue` delegates sorting to `QueueOrderingStrategy`. Right now it uses `FifoStrategy`. If we submit a normal pizza order (`Order #2`) and an urgent preset (`Order #3`), switching at runtime with `kitchen strategy priority` immediately re-sorts the queue so urgent Order #3 jumps to the front."
- "We can also switch to `kitchen strategy shortest` to prioritize the quickest preparation time, and view every executed action and undo in the audit log with `log`."

---

## [6:00 – 8:30] Order Lifecycle & Notifications (State + Observer) — Speaker: Member C
*(Screen: State Diagram + Observer Mapping Table for ~10–15s, then terminal showing invalid transition error, `deliver 1`, `cancel`, and `[KITCHEN DISPLAY]` / `[WAITER NOTIFIER]` output)*

- "Finally, let's look at **State** and **Observer**, which manage the order lifecycle and real-time notifications."
- "`Order` delegates lifecycle operations to `OrderState` across five states: `PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState`, and `CancelledState`. This eliminates scattered `if/else` chains."
- "Watch what happens when we try an invalid transition—like cancelling an order that is already preparing, or delivering Order #1 twice (`deliver 1`). The active state throws `InvalidStateTransitionException` and prints a clear error without crashing the CLI."
- "Also, per FR8, terminal actions like `deliver` and `cancel` cannot be undone; trying `undo` after `deliver 1` is safely rejected."
- "Whenever a valid transition occurs, `Order`—acting as the Subject—notifies `KitchenDisplay` and `WaiterNotifier` through `OrderObserver`. Notice in the terminal that `KitchenDisplay` automatically prints `[ALLERGEN ALERT: milk]` alongside the ETA, while `WaiterNotifier` alerts the table waiter when the order becomes `READY`."

---

## [8:30 – 9:30] Trade-Offs & Wrap-Up — Speakers: A, B, C
- **Member A:** "For Decorator and Builder, the main trade-off is extra small wrapper and builder classes, which we accept in exchange for Open/Closed extensibility and guaranteed valid `Order` invariants."
- **Member B:** "For Command and Strategy, each action and sorting policy is its own class and runtime strategy changes re-sort pending items, which cleanly decouples kitchen history, undo, and prioritization from the CLI."
- **Member C:** "For State and Observer, transition rules are distributed across five state classes and notification flow is indirect, so we documented them clearly with state and sequence diagrams and unit tests. Thank you for watching!"

---

## Ready-to-Run Live Demo Command List
Use `demo-commands.txt` (or paste line-by-line during recording):
```text
menu
new-order --table 5
add burger --addon extra-cheese --addon bbq-sauce --qty 2
add lemonade --qty 1
submit
kitchen next
kitchen ready 1
undo
kitchen ready 1
deliver 1
deliver 1
new-order --table 2 --note "No onions"
add pizza --qty 1
submit
preset breakfast --table 3 --urgent
kitchen strategy priority
kitchen queue
cancel 2
undo
kitchen strategy shortest
kitchen next
receipt 1
log
exit
```
