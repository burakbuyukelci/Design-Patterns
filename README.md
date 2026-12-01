# Restaurant Ordering & Kitchen Management System (CSE351)

An in-memory Java 17 command-line application demonstrating **six GoF design patterns** (**Decorator**, **Builder**, **Command**, **State**, **Strategy**, **Observer**) in a realistic restaurant waiter-and-kitchen workflow.

---

## Features & Design Patterns

| Pattern | Package(s) | Purpose in System |
|---|---|---|
| **Decorator** | `restaurant.menu`, `restaurant.menu.addon` | Dynamically wraps base `MenuItem`s (`Burger`, `Pizza`, `CaesarSalad`, `Coffee`, `Lemonade`, `Cheesecake`) with add-ons (`ExtraCheese`, `BbqSauce`, `LargeSize`, `CrispyBacon`, `Jalapeno`, `OatMilk`), aggregating price, prep time, description, and allergens. |
| **Builder** | `restaurant.order` | `OrderBuilder` validates table number and non-empty items before instantiating `Order`; `OrderDirector` provides `Quick Breakfast` and `Kids Menu` presets. |
| **Command** | `restaurant.kitchen` | Encapsulates kitchen operations (`PrepareOrderCommand`, `MarkReadyCommand`, `DeliverOrderCommand`, `CancelOrderCommand`), logs every action, and supports `undo` for reversible steps. |
| **State** | `restaurant.order.state` | Manages strict order lifecycle (`PLACED -> PREPARING -> READY -> DELIVERED`, and `PLACED -> CANCELLED`) via 5 concrete state classes (`PlacedState`, `PreparingState`, `ReadyState`, `DeliveredState`, `CancelledState`). |
| **Strategy** | `restaurant.kitchen.strategy` | Dynamically swaps `KitchenQueue` ordering between `FifoStrategy`, `PriorityStrategy`, and `ShortestPrepTimeStrategy` at runtime. |
| **Observer** | `restaurant.notification` | Decouples `Order` state transitions from `KitchenDisplay` (with `[ALLERGEN ALERT]` warnings) and `WaiterNotifier`. |

---

## Prerequisites

- **Java JDK 17+** (`javac` / `java`)
- **Apache Maven 3.8+** *(optional; required to run JUnit 5 tests via `mvn test`, or you can compile and run the CLI directly with `javac` / `java`)*

---

## Build, Test & Run

### Option A: Using Maven (Recommended when Maven is installed)

```bash
cd restaurant-system
mvn test
mvn compile exec:java
```

### Option B: Direct `javac` / `java` (Without Maven)

Compile main sources (Windows PowerShell):
```powershell
cd restaurant-system
New-Item -ItemType Directory -Force -Path target\classes | Out-Null
$files = Get-ChildItem -Recurse -Filter *.java src\main\java | ForEach-Object { $_.FullName }
javac --release 17 -d target\classes $files
```

Run interactively:
```powershell
java -cp target\classes restaurant.Main
```

Or run the scripted demo session:
```powershell
Get-Content demo-commands.txt | java -cp target\classes restaurant.Main
```

---

## Sample CLI Session

```text
> menu
> new-order --table 5
> add burger --addon extra-cheese --addon bbq-sauce --qty 2
> add lemonade --qty 1
> submit
Submitted: Order #1 (Table 5) | PLACED | $32.00 | ETA 18 min | allergens: milk
[ALLERGEN NOTICE] Order #1 contains: milk
> kitchen next
[KITCHEN DISPLAY] Order #1 (Table 5): PLACED -> PREPARING | ETA: 18 min | ALLERGEN ALERT: milk
[WAITER NOTIFIER] Table 5 | Order #1 is now PREPARING (Kitchen has started preparing this order.)
> kitchen ready 1
> undo
> kitchen ready 1
> deliver 1
> kitchen strategy priority
> receipt 1
> log
```

---

## Project Structure

```text
restaurant-system/
├── README.md
├── pom.xml
├── demo-commands.txt
├── docs/
│   ├── design-document.md
│   ├── pattern-mapping.md
│   ├── ai-usage.md
│   ├── video-script.md
│   └── uml/
│       ├── class-diagram.puml
│       ├── state-diagram.puml
│       ├── seq-decorator.puml
│       ├── seq-builder.puml
│       ├── seq-command.puml
│       ├── seq-state.puml
│       ├── seq-strategy.puml
│       └── seq-observer.puml
├── src/main/java/restaurant/
│   ├── Main.java
│   ├── cli/
│   ├── menu/
│   ├── menu/addon/
│   ├── order/
│   ├── order/state/
│   ├── kitchen/
│   ├── kitchen/strategy/
│   └── notification/
└── src/test/java/restaurant/
    ├── menu/MenuDecoratorTest.java
    ├── order/OrderBuilderTest.java
    ├── order/state/OrderStateTest.java
    ├── kitchen/KitchenCommandTest.java
    ├── kitchen/strategy/QueueStrategyTest.java
    ├── notification/ObserverNotificationTest.java
    └── cli/EndToEndScenarioTest.java
```
