package com.orca.patterns;

import java.util.UUID;

/**
 * Week 2 실습: ProcessEvent 클래스 구현
 * 
 * 프로세스 이벤트 정보를 담는 데이터 클래스
 */
public class ProcessEvent {
    private final String eventId;
    private final String eventType;
    private final String message;
    private final long timestamp;
    private final String source;

    /**
     * ProcessEvent 생성자
     * @param eventType 이벤트 타입
     * @param message 이벤트 메시지
     * @param source 이벤트 소스
     */
    public ProcessEvent(String eventType, String message, String source) {
        this.eventId = UUID.randomUUID().toString();
        this.eventType = eventType;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
        this.source = source;
    }

    /**
     * 모든 필드를 포함하는 생성자 (timestamp 직접 지정)
     */
    public ProcessEvent(String eventId, String eventType, String message, long timestamp, String source) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.message = message;
        this.timestamp = timestamp;
        this.source = source;
    }

    // Getter 메소드들
    public String getEventId() {
        return eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getSource() {
        return source;
    }

    @Override
    public String toString() {
        return String.format("ProcessEvent{id='%s', type='%s', message='%s', timestamp=%d, source='%s'}",
                eventId, eventType, message, timestamp, source);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ProcessEvent event = (ProcessEvent) obj;
        return eventId.equals(event.eventId);
    }

    @Override
    public int hashCode() {
        return eventId.hashCode();
    }
}