# Design Pattern Mapping Table

This document maps each of the six integrated GoF design patterns to the domain problem it solves, the standard pattern roles, and the concrete Java classes in `restaurant-system`.

| Pattern | Category | Problem Solved | Role | Concrete Class / Interface |
|---|---|---|---|---|
| **Decorator** | Structural | Avoids class explosion from arbitrary menu add-on combinations while dynamically aggregating price, ETA, description, and allergens | `Component` | `restaurant.menu.MenuItem` |
| **Decorator** | Structural | Base menu items across 4 categories | `ConcreteComponent` | `Burger`, `Pizza`, `CaesarSalad`, `Coffee`, `Lemonade`, `Cheesecake` (via `BaseMenuItem`) |
| **Decorator** | Structural | Wraps a `MenuItem` to augment behavior transparently | `Decorator` | `restaurant.menu.addon.AddOnDecorator` |
| **Decorator** | Structural | Individual add-on toppings/modifiers | `ConcreteDecorator` | `ExtraCheese`, `BbqSauce`, `LargeSize`, `CrispyBacon`, `Jalapeno`, `OatMilk` |
| **Builder** | Creational | Prevents incomplete/invalid orders (missing table or empty items) and avoids telescoping constructors | `Builder` | `restaurant.order.OrderBuilder` |
| **Builder** | Creational | Immutable-core order entity produced after validation | `Product` | `restaurant.order.Order` (with `OrderItem`, `OrderPriority`) |
| **Builder** | Creational | Encapsulates reusable preset combos (`Quick Breakfast`, `Kids Menu`) | `Director` | `restaurant.order.OrderDirector` |
| **Command** | Behavioral | Decouples kitchen actions from CLI, enables queuing, audit logging, and selective undo | `Command` | `restaurant.kitchen.KitchenCommand` |
| **Command** | Behavioral | Encapsulated kitchen lifecycle actions | `ConcreteCommand` | `PrepareOrderCommand`, `MarkReadyCommand`, `DeliverOrderCommand`, `CancelOrderCommand` |
| **Command** | Behavioral | Executes commands, manages undo stack, and records audit log | `Invoker` | `restaurant.kitchen.KitchenQueue` |
| **Command** | Behavioral | Target order mutated via state methods | `Receiver` | `restaurant.order.Order` |
| **Command** | Behavioral | Parses user input and triggers kitchen workflows | `Client` | `restaurant.cli.RestaurantCli` |
| **State** | Behavioral | Enforces lifecycle transition rules (`PLACED -> PREPARING -> READY -> DELIVERED`, cancel only in `PLACED`) without scattered `if/switch` chains | `Context` | `restaurant.order.Order` |
| **State** | Behavioral | Common contract for order lifecycle operations | `State` | `restaurant.order.state.OrderState` |
| **State** | Behavioral | State-specific transition rules and error handling | `ConcreteState` | `PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState`, `CancelledState` (via `AbstractOrderState`) |
| **Strategy** | Behavioral | Allows kitchen queue ordering policy to be swapped at runtime | `Context` | `restaurant.kitchen.KitchenQueue` |
| **Strategy** | Behavioral | Queue sorting contract | `Strategy` | `restaurant.kitchen.strategy.QueueOrderingStrategy` |
| **Strategy** | Behavioral | Pluggable ordering algorithms | `ConcreteStrategy` | `FifoStrategy`, `PriorityStrategy`, `ShortestPrepTimeStrategy` |
| **Observer** | Behavioral | Decouples `Order` state transitions from kitchen display and waiter alerts | `Subject` | `restaurant.order.Order` |
| **Observer** | Behavioral | Notification contract receiving `OrderNotification` events | `Observer` | `restaurant.notification.OrderObserver` |
| **Observer** | Behavioral | Kitchen display (with allergen alerts) and waiter alert channel | `ConcreteObserver` | `KitchenDisplay`, `WaiterNotifier` |
