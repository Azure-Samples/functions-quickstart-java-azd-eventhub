package com.function;

import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.logging.Logger;

/**
 * Azure Function with a Timer trigger that generates test messages
 * and sends them to the input Event Hub.
 */
public class TimerTriggerFunction {

    @FunctionName("TimerTrigger")
    public void run(
            @TimerTrigger(
                name = "timerInfo",
                schedule = "0 */1 * * * *")
            String timerInfo,
            @EventHubOutput(
                name = "output",
                eventHubName = "%INPUT_EVENTHUB_NAME%",
                connection = "EventHubConnection")
            OutputBinding<List<String>> output,
            final ExecutionContext context) {

        Logger logger = context.getLogger();
        logger.info("\u23F0 Timer trigger function started");

        // Generate 3-5 test messages
        Random random = new Random();
        int messageCount = random.nextInt(3) + 3;
        List<String> messages = new ArrayList<>();

        for (int i = 0; i < messageCount; i++) {
            String id = String.format("msg-%d-%d", System.currentTimeMillis(), i);
            String message = String.format(
                "{\"id\":\"%s\",\"message\":\"Auto-generated test message %d at %s\",\"timestamp\":\"%s\"}",
                id,
                i + 1,
                Instant.now().toString(),
                Instant.now().toString());

            messages.add(message);
            logger.info("📝 Generated message: " + id);
        }

        // Send messages to input Event Hub
        output.setValue(messages);
        logger.info(String.format("\u2705 Sent %d message(s) to input Event Hub", messages.size()));
    }
}
