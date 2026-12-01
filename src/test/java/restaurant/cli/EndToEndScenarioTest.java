package restaurant.cli;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import restaurant.order.OrderBuilder;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndToEndScenarioTest {

    @BeforeEach
    void resetIds() {
        OrderBuilder.resetIdSequence();
    }

    @Test
    void runsFullDemoScenarioFromPlanDocument() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(output, true, StandardCharsets.UTF_8);
        RestaurantCli cli = new RestaurantCli(ps);

        String[] commands = {
                "menu",
                "new-order --table 5",
                "add burger --addon extra-cheese --addon bbq-sauce --qty 2",
                "add lemonade --qty 1",
                "submit",
                "kitchen next",
                "kitchen ready 1",
                "undo",
                "kitchen ready 1",
                "deliver 1",
                "kitchen strategy priority",
                "receipt 1"
        };

        for (String cmd : commands) {
            assertTrue(cli.processLine(cmd));
        }

        String transcript = output.toString(StandardCharsets.UTF_8);
        assertTrue(transcript.contains("RESTAURANT MENU"));
        assertTrue(transcript.contains("ETA 18 min"));
        assertTrue(transcript.contains("allergens: milk"));
        assertTrue(transcript.contains("[KITCHEN DISPLAY] Order #1 (Table 5): PLACED -> PREPARING"));
        assertTrue(transcript.contains("[WAITER NOTIFIER] Table 5 | Order #1 is now READY"));
        assertTrue(transcript.contains("Undid command: MARK_READY for Order #1"));
        assertTrue(transcript.contains("Delivered: Order #1"));
        assertTrue(transcript.contains("Kitchen queue strategy set to: priority"));
        assertEquals("DELIVERED", cli.getKitchenQueue().getOrder(1).getStatusName());
    }
}
