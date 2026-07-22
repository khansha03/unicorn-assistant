package com.example.unicorn_assistant.tool;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeTools {

    private static final Logger LOGGER = LoggerFactory.getLogger(DateTimeTools.class);

    // @Tool annotation describes when the model should use this tool
    @Tool(description = """
        Get the current date and time in a specific time zone. 
        Use for answering questions requiring date time knowledge,
        like today, tomorrow, next week, next month.
        """)
    public String getCurrentDateTime(
            //  @ToolParam describes the expected parameter format with examples
            @ToolParam(description = "Time zone ID, e.g. Europe/Paris, America/New_York, UTC")
            String timeZone) {
        LOGGER.info("getCurrentDateTime called with timezone={}", timeZone);
        return ZonedDateTime.now(ZoneId.of(timeZone))
                .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }
}