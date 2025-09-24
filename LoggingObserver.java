package com.orca.patterns;

import java.util.*;
import java.text.SimpleDateFormat;

/**
 * Week 2 실습: LoggingObserver 클래스 구현
 * 
 * Observer Pattern의 구체적인 Observer 구현체
 * 
 * 요구사항:
 * 1. 모든 이벤트를 로그로 기록
 * 2. 이벤트 카운팅 기능
 * 3. 로그 레벨 지원
 * 4. 로그 통계 제공
 */
public class LoggingObserver implements EventObserver {
    private final String observerId;
    private final List<String> eventLogs;
    private final Map<String, Integer> eventTypeCount;
    private final SimpleDateFormat dateFormatter;
    private int totalEventCount = 0;

    /**
     * LoggingObserver 생성자
     * @param observerId Observer 식별자
     */
    public LoggingObserver(String observerId) {
        this.observerId = observerId;
        this.eventLogs = new ArrayList<>();
        this.eventTypeCount = new HashMap<>();
        this.dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
        System.out.println("LoggingObserver created: " + observerId);
    }

    @Override
    public void onEvent(ProcessEvent event) {
        try {
            // 로그 엔트리 생성
            String timestamp = dateFormatter.format(new Date(event.getTimestamp()));
            String logEntry = String.format("[%s] [%s] [%s] %s (Source: %s)",
                    timestamp,
                    event.getEventType(),
                    event.getEventId(),
                    event.getMessage(),
                    event.getSource());

            // 로그 목록에 추가
            eventLogs.add(logEntry);

            // 이벤트 타입별 카운트 증가
            eventTypeCount.put(event.getEventType(),
                    eventTypeCount.getOrDefault(event.getEventType(), 0) + 1);

            // 전체 카운트 증가
            totalEventCount++;

            // 콘솔에 로그 출력
            System.out.println("[LOGGER-" + observerId + "] " + logEntry);

            // 에러 이벤트일 때 추가 로깅
            if (isErrorEvent(event)) {
                logErrorDetails(event);
            }

        } catch (Exception e) {
            System.err.println("[LOGGER-" + observerId + "] Error processing event: " + e.getMessage());
        }
    }

    @Override
    public String getObserverId() {
        return observerId;
    }

    /**
     * 에러 이벤트인지 확인
     */
    private boolean isErrorEvent(ProcessEvent event) {
        String eventType = event.getEventType().toLowerCase();
        String message = event.getMessage().toLowerCase();
        return eventType.contains("error") ||
                eventType.contains("fail") ||
                eventType.contains("exception") ||
                eventType.contains("critical") ||
                message.contains("error") ||
                message.contains("failed");
    }

    /**
     * 에러 이벤트 상세 로깅
     */
    private void logErrorDetails(ProcessEvent event) {
        String errorLog = String.format("[ERROR-DETAIL] Event: %s, Message: %s, Source: %s",
                event.getEventId(), event.getMessage(), event.getSource());
        eventLogs.add(errorLog);
        System.err.println("[LOGGER-" + observerId + "] " + errorLog);
    }

    /**
     * 이벤트 로그 목록을 반환하는 메소드 (읽기 전용)
     */
    public List<String> getEventLogs() {
        return new ArrayList<>(eventLogs);
    }

    /**
     * 이벤트 타입별 카운트를 반환하는 메소드 (읽기 전용)
     */
    public Map<String, Integer> getEventTypeCount() {
        return new HashMap<>(eventTypeCount);
    }

    /**
     * 전체 이벤트 카운트를 반환하는 메소드
     */
    public int getTotalEventCount() {
        return totalEventCount;
    }

    /**
     * 로깅 통계를 출력하는 메소드
     */
    public void printLoggingStats() {
        System.out.println("\n=== Logging Statistics [" + observerId + "] ===");
        System.out.println("Total events logged: " + totalEventCount);
        System.out.println("Total log entries: " + eventLogs.size());
        
        if (!eventTypeCount.isEmpty()) {
            System.out.println("Event types breakdown:");
            eventTypeCount.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .forEach(entry ->
                            System.out.println("  " + entry.getKey() + ": " + entry.getValue()));
        }
        System.out.println("=======================================\n");
    }

    /**
     * 최근 N개의 로그를 출력하는 메소드
     */
    public void printRecentLogs(int count) {
        System.out.println("\n=== Recent Logs [" + observerId + "] (Last " + count + ") ===");
        if (eventLogs.isEmpty()) {
            System.out.println("No logs available");
        } else {
            int startIndex = Math.max(0, eventLogs.size() - count);
            for (int i = startIndex; i < eventLogs.size(); i++) {
                System.out.println((i + 1) + ". " + eventLogs.get(i));
            }
        }
        System.out.println("================================================\n");
    }

    /**
     * 특정 이벤트 타입의 로그만 필터링하여 반환하는 메소드
     */
    public List<String> getLogsByEventType(String eventType) {
        List<String> filteredLogs = new ArrayList<>();
        for (String log : eventLogs) {
            if (log.contains("[" + eventType + "]")) {
                filteredLogs.add(log);
            }
        }
        return filteredLogs;
    }

    /**
     * 특정 소스의 로그만 필터링하여 반환
     */
    public List<String> getLogsBySource(String source) {
        List<String> filteredLogs = new ArrayList<>();
        for (String log : eventLogs) {
            if (log.contains("(Source: " + source + ")")) {
                filteredLogs.add(log);
            }
        }
        return filteredLogs;
    }

    /**
     * 로그를 파일로 저장하는 메소드 (시뮬레이션)
     */
    public boolean saveLogsToFile(String filename) {
        try {
            System.out.println("Saving logs to file: " + filename);
            System.out.println("Total " + eventLogs.size() + " logs saved");
            // 실제 파일 저장 로직은 여기에 구현
            // FileWriter, PrintWriter 등을 사용하여 eventLogs를 파일에 저장
            return true;
        } catch (Exception e) {
            System.err.println("Failed to save logs to file: " + e.getMessage());
            return false;
        }
    }

    /**
     * 로그 초기화 메소드
     */
    public void clearLogs() {
        eventLogs.clear();
        eventTypeCount.clear();
        totalEventCount = 0;
        System.out.println("[LOGGER-" + observerId + "] Logs cleared");
    }

    /**
     * 로그 검색 메소드
     */
    public List<String> searchLogs(String keyword) {
        List<String> results = new ArrayList<>();
        for (String log : eventLogs) {
            if (log.toLowerCase().contains(keyword.toLowerCase())) {
                results.add(log);
            }
        }
        return results;
    }

    /**
     * 시간 범위별 로그 조회
     */
    public List<String> getLogsByTimeRange(long startTime, long endTime) {
        List<String> filteredLogs = new ArrayList<>();
        for (String log : eventLogs) {
            // 타임스탬프 파싱 로직 (간단히 구현)
            if (log.contains(dateFormatter.format(new Date(startTime))) ||
                log.contains(dateFormatter.format(new Date(endTime)))) {
                filteredLogs.add(log);
            }
        }
        return filteredLogs;
    }

    /**
     * 에러 로그만 반환
     */
    public List<String> getErrorLogs() {
        List<String> errorLogs = new ArrayList<>();
        for (String log : eventLogs) {
            if (log.toLowerCase().contains("error") || 
                log.toLowerCase().contains("fail") || 
                log.toLowerCase().contains("critical")) {
                errorLogs.add(log);
            }
        }
        return errorLogs;
    }

    /**
     * Observer 정보 문자열 반환
     */
    @Override
    public String toString() {
        return String.format("LoggingObserver{id='%s', totalEvents=%d, logEntries=%d}",
                observerId, totalEventCount, eventLogs.size());
    }
}