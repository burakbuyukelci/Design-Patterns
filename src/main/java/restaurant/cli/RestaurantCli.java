package restaurant.cli;

import restaurant.kitchen.CommandLogEntry;
import restaurant.kitchen.KitchenCommand;
import restaurant.kitchen.KitchenQueue;
import restaurant.kitchen.strategy.FifoStrategy;
import restaurant.kitchen.strategy.PriorityStrategy;
import restaurant.kitchen.strategy.QueueOrderingStrategy;
import restaurant.kitchen.strategy.ShortestPrepTimeStrategy;
import restaurant.menu.MenuCatalog;
import restaurant.menu.MenuItem;
import restaurant.notification.KitchenDisplay;
import restaurant.notification.OrderObserver;
import restaurant.notification.WaiterNotifier;
import restaurant.order.Order;
import restaurant.order.OrderBuilder;
import restaurant.order.OrderDirector;
import restaurant.order.OrderPriority;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interactive Command Line Interface acting as the Client in the Command pattern
 * and coordinating waiter and kitchen workflows.
 */
public class RestaurantCli {

    private final MenuCatalog catalog;
    private final KitchenQueue kitchenQueue;
    private final OrderDirector orderDirector;
    private final List<OrderObserver> defaultObservers;
    private final PrintStream out;
    private OrderBuilder currentDraft;

    public RestaurantCli() {
        this(System.out);
    }

    public RestaurantCli(PrintStream out) {
        this(
                new MenuCatalog(),
                new KitchenQueue(),
                new OrderDirector(),
                List.of(new KitchenDisplay(out), new WaiterNotifier(out)),
                out);
    }

    public RestaurantCli(
            MenuCatalog catalog,
            KitchenQueue kitchenQueue,
            OrderDirector orderDirector,
            List<OrderObserver> defaultObservers,
            PrintStream out) {
        this.catalog = catalog;
        this.kitchenQueue = kitchenQueue;
        this.orderDirector = orderDirector;
        this.defaultObservers = List.copyOf(defaultObservers);
        this.out = out;
    }

    public void run(InputStream inputStream) throws IOException {
        printBanner();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while (true) {
                out.print("> ");
                out.flush();
                line = reader.readLine();
                if (line == null) {
                    break;
                }
                if (!processLine(line)) {
                    break;
                }
            }
        }
    }

    /**
     * Executes a single CLI command line.
     *
     * @return {@code false} if the user requested to exit, {@code true} otherwise.
     */
    public boolean processLine(String rawLine) {
        List<String> tokens;
        try {
            tokens = CommandParser.tokenize(rawLine);
        } catch (IllegalArgumentException ex) {
            out.println("[ERROR] " + ex.getMessage());
            return true;
        }

        if (tokens.isEmpty()) {
            return true;
        }

        String command = tokens.get(0).toLowerCase(Locale.ROOT);
        try {
            switch (command) {
                case "help" -> printHelp();
                case "menu" -> out.print(catalog.formatMenu());
                case "new-order" -> handleNewOrder(tokens);
                case "add" -> handleAddItem(tokens);
                case "submit" -> handleSubmit();
                case "preset" -> handlePreset(tokens);
                case "kitchen" -> handleKitchen(tokens);
                case "queue" -> printQueue();
                case "undo" -> handleUndo();
                case "deliver" -> handleDeliver(tokens);
                case "cancel" -> handleCancel(tokens);
                case "receipt" -> handleReceipt(tokens);
                case "orders" -> printAllOrders();
                case "log" -> printCommandLog();
                case "exit", "quit" -> {
                    out.println("Goodbye!");
                    return false;
                }
                default -> out.println("[ERROR] Unknown command '" + command + "'. Type 'help' for usage.");
            }
        } catch (RuntimeException ex) {
            out.println("[ERROR] " + ex.getMessage());
        }
        return true;
    }

    private void handleNewOrder(List<String> tokens) {
        if (currentDraft != null) {
            out.println("[INFO] Discarding previous unsubmitted draft order.");
        }

        OrderBuilder builder = new OrderBuilder().addObservers(defaultObservers);
        Integer tableNumber = null;

        for (int i = 1; i < tokens.size(); i++) {
            String arg = tokens.get(i);
            switch (arg) {
                case "--table" -> {
                    tableNumber = parseIntArg(tokens, ++i, "--table");
                    builder.forTable(tableNumber);
                }
                case "--urgent" -> builder.urgent();
                case "--priority" -> {
                    String value = requireArgValue(tokens, ++i, "--priority").toUpperCase(Locale.ROOT);
                    builder.priority(OrderPriority.valueOf(value));
                }
                case "--note" -> builder.note(requireArgValue(tokens, ++i, "--note"));
                default -> throw new IllegalArgumentException("Unknown option for new-order: " + arg);
            }
        }

        if (tableNumber == null) {
            throw new IllegalArgumentException("Missing required option '--table <number>'.");
        }

        currentDraft = builder;
        out.println("Started draft order for Table " + tableNumber + ". Use 'add <item>' then 'submit'.");
    }

    private void handleAddItem(List<String> tokens) {
        if (currentDraft == null) {
            throw new IllegalStateException("No active draft order. Run 'new-order --table <number>' first.");
        }
        if (tokens.size() < 2) {
            throw new IllegalArgumentException("Usage: add <item> [--addon <name> ...] [--qty <count>]");
        }

        String itemKey = tokens.get(1);
        List<String> addOns = new ArrayList<>();
        int qty = 1;

        for (int i = 2; i < tokens.size(); i++) {
            String arg = tokens.get(i);
            switch (arg) {
                case "--addon" -> addOns.add(requireArgValue(tokens, ++i, "--addon"));
                case "--qty" -> qty = parseIntArg(tokens, ++i, "--qty");
                default -> throw new IllegalArgumentException("Unknown option for add: " + arg);
            }
        }

        MenuItem customized = catalog.createCustomizedItem(itemKey, addOns);
        currentDraft.addItem(customized, qty);
        out.printf(
                Locale.US,
                "Added %dx %s ($%.2f each, %d min)%n",
                qty,
                customized.getDescription(),
                customized.getPrice(),
                customized.getPrepTimeMinutes());
    }

    private void handleSubmit() {
        if (currentDraft == null) {
            throw new IllegalStateException("No active draft order to submit.");
        }
        Order order = currentDraft.build();
        currentDraft = null;
        kitchenQueue.submitOrder(order);
        out.println("Submitted: " + order.formatSummary());
        if (!order.getAllergens().isEmpty()) {
            out.println("[ALLERGEN NOTICE] Order #" + order.getId()
                    + " contains: " + String.join(", ", order.getAllergens()));
        }
    }

    private void handlePreset(List<String> tokens) {
        if (tokens.size() < 2) {
            throw new IllegalArgumentException("Usage: preset <breakfast|kids> --table <number> [--urgent]");
        }
        String presetName = tokens.get(1).toLowerCase(Locale.ROOT);
        Integer tableNumber = null;
        boolean urgent = false;

        for (int i = 2; i < tokens.size(); i++) {
            String arg = tokens.get(i);
            switch (arg) {
                case "--table" -> tableNumber = parseIntArg(tokens, ++i, "--table");
                case "--urgent" -> urgent = true;
                default -> throw new IllegalArgumentException("Unknown option for preset: " + arg);
            }
        }
        if (tableNumber == null) {
            throw new IllegalArgumentException("Missing required option '--table <number>'.");
        }

        OrderBuilder builder = new OrderBuilder().addObservers(defaultObservers);
        if (urgent) {
            builder.urgent();
        }

        Order order = switch (presetName) {
            case "breakfast" -> orderDirector.constructQuickBreakfast(builder, tableNumber);
            case "kids" -> orderDirector.constructKidsMenu(builder, tableNumber);
            default -> throw new IllegalArgumentException("Unknown preset '" + presetName + "'. Available: breakfast, kids.");
        };

        kitchenQueue.submitOrder(order);
        out.println("Submitted preset '" + presetName + "': " + order.formatSummary());
    }

    private void handleKitchen(List<String> tokens) {
        if (tokens.size() < 2) {
            throw new IllegalArgumentException("Usage: kitchen <next | ready <id> | queue | strategy <fifo|priority|shortest>>");
        }
        String sub = tokens.get(1).toLowerCase(Locale.ROOT);
        switch (sub) {
            case "next" -> {
                Order started = kitchenQueue.processNext();
                out.println("Kitchen started: " + started.formatSummary());
            }
            case "ready" -> {
                int id = parseSingleId(tokens, 2, "kitchen ready <orderId>");
                Order ready = kitchenQueue.markReady(id);
                out.println("Kitchen marked ready: " + ready.formatSummary());
            }
            case "queue" -> printQueue();
            case "strategy" -> {
                if (tokens.size() < 3) {
                    throw new IllegalArgumentException("Usage: kitchen strategy <fifo|priority|shortest>");
                }
                QueueOrderingStrategy strategy = resolveStrategy(tokens.get(2));
                kitchenQueue.setStrategy(strategy);
                out.println("Kitchen queue strategy set to: " + strategy.getName());
                printQueue();
            }
            default -> throw new IllegalArgumentException("Unknown kitchen subcommand: " + sub);
        }
    }

    private void handleUndo() {
        KitchenCommand undone = kitchenQueue.undoLast();
        out.println("Undid command: " + undone.getActionName() + " for Order #" + undone.getOrderId());
    }

    private void handleDeliver(List<String> tokens) {
        int id = parseSingleId(tokens, 1, "deliver <orderId>");
        Order delivered = kitchenQueue.deliverOrder(id);
        out.println("Delivered: " + delivered.formatSummary());
    }

    private void handleCancel(List<String> tokens) {
        int id = parseSingleId(tokens, 1, "cancel <orderId>");
        Order cancelled = kitchenQueue.cancelOrder(id);
        out.println("Cancelled: " + cancelled.formatSummary());
    }

    private void handleReceipt(List<String> tokens) {
        int id = parseSingleId(tokens, 1, "receipt <orderId>");
        Order order = kitchenQueue.getOrder(id);
        out.println(order.formatReceipt());
    }

    private void printQueue() {
        List<Order> pending = kitchenQueue.getPendingOrders();
        out.println("=== KITCHEN QUEUE (strategy: " + kitchenQueue.getStrategy().getName() + ") ===");
        if (pending.isEmpty()) {
            out.println("  (empty)");
            return;
        }
        int position = 1;
        for (Order order : pending) {
            out.println("  " + (position++) + ". " + order.formatSummary());
        }
    }

    private void printAllOrders() {
        List<Order> all = kitchenQueue.getAllOrders();
        out.println("=== ALL ORDERS ===");
        if (all.isEmpty()) {
            out.println("  (no orders yet)");
            return;
        }
        for (Order order : all) {
            out.println("  " + order.formatSummary());
        }
    }

    private void printCommandLog() {
        List<CommandLogEntry> log = kitchenQueue.getCommandLog();
        out.println("=== COMMAND AUDIT LOG ===");
        if (log.isEmpty()) {
            out.println("  (no commands recorded)");
            return;
        }
        for (CommandLogEntry entry : log) {
            out.println("  " + entry);
        }
    }

    private QueueOrderingStrategy resolveStrategy(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "fifo" -> new FifoStrategy();
            case "priority" -> new PriorityStrategy();
            case "shortest", "shortest-prep" -> new ShortestPrepTimeStrategy();
            default -> throw new IllegalArgumentException(
                    "Unknown strategy '" + name + "'. Available: fifo, priority, shortest");
        };
    }

    private int parseSingleId(List<String> tokens, int index, String usage) {
        if (tokens.size() <= index) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
        try {
            return Integer.parseInt(tokens.get(index));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid order ID '" + tokens.get(index) + "'. Expected an integer.");
        }
    }

    private int parseIntArg(List<String> tokens, int index, String flag) {
        String raw = requireArgValue(tokens, index, flag);
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid integer for " + flag + ": '" + raw + "'");
        }
    }

    private String requireArgValue(List<String> tokens, int index, String flag) {
        if (index >= tokens.size()) {
            throw new IllegalArgumentException("Missing value after " + flag);
        }
        return tokens.get(index);
    }

    private void printBanner() {
        out.println("=========================================================");
        out.println(" Restaurant Ordering & Kitchen Management System (CSE351)");
        out.println(" Type 'help' to see available commands, or 'exit' to quit.");
        out.println("=========================================================");
    }

    private void printHelp() {
        out.println("""
                Available commands:
                  menu
                  new-order --table <n> [--urgent | --priority <normal|urgent>] [--note "<text>"]
                  add <item> [--addon <addon> ...] [--qty <n>]
                  submit
                  preset <breakfast|kids> --table <n> [--urgent]
                  kitchen next
                  kitchen ready <orderId>
                  kitchen queue | queue
                  kitchen strategy <fifo|priority|shortest>
                  undo
                  deliver <orderId>
                  cancel <orderId>
                  receipt <orderId>
                  orders
                  log
                  help
                  exit | quit""");
    }

    public KitchenQueue getKitchenQueue() {
        return kitchenQueue;
    }
}
