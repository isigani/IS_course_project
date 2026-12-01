package ru.itmo.sharely.common.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import org.slf4j.event.KeyValuePair;
import org.springframework.boot.json.JsonWriter;
import org.springframework.boot.logging.structured.StructuredLogFormatter;
import org.springframework.core.env.Environment;

import java.util.LinkedHashMap;
import java.util.Map;

public class JsonLogFormatter implements StructuredLogFormatter<ILoggingEvent> {

    private final JsonWriter<ILoggingEvent> writer;

    public JsonLogFormatter(Environment environment) {
        String service = environment.getProperty("spring.application.name", "sharely");
        this.writer = JsonWriter.<ILoggingEvent>of(members -> {
            members.add("logAt", event -> event.getInstant().toString());
            members.add("level", event -> event.getLevel().toString());
            members.add("service", service);
            members.add("logger", ILoggingEvent::getLoggerName);
            members.add("thread", ILoggingEvent::getThreadName);
            members.add("message", ILoggingEvent::getFormattedMessage);
            members.addMapEntries(ILoggingEvent::getMDCPropertyMap);
            members.addMapEntries(JsonLogFormatter::keyValues);
            members.add("exception", ILoggingEvent::getThrowableProxy).whenNotNull().as(ThrowableProxyUtil::asString);
        }).withNewLineAtEnd();
    }

    @Override
    public String format(ILoggingEvent event) {
        return writer.writeToString(event);
    }

    private static Map<String, Object> keyValues(ILoggingEvent event) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (event.getKeyValuePairs() == null) {
            return result;
        }
        for (KeyValuePair pair : event.getKeyValuePairs()) {
            Object value = pair.value;
            if (value instanceof Number || value instanceof Boolean || value == null) {
                result.put(pair.key, value);
            } else {
                result.put(pair.key, String.valueOf(value));
            }
        }
        return result;
    }
}
