package com.assignly.analytics;

import java.util.UUID;

public class AnalyticsEvent {
    public enum EventType {
        INSTALL,
        HEARTBEAT
    }

    private String eventId;
    private EventType type;
    private String payload;
    private long timestamp;

    public AnalyticsEvent(EventType type, String payload) {
        this.eventId = UUID.randomUUID().toString();
        this.type = type;
        this.payload = payload;
        this.timestamp = System.currentTimeMillis();
    }

    public String getEventId() {
        return eventId;
    }

    public EventType getType() {
        return type;
    }

    public String getPayload() {
        return payload;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
