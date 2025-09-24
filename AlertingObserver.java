package com.orca.patterns;

import java.util.*;
import java.text.SimpleDateFormat;

/**
 * Week 2 실습: AlertingObserver 클래스 구현
 * 
 * Observer Pattern의 구체적인 Observer 구현체
 * 
 * 요구사항:
 * 1. ERROR, CRITICAL, WARNING 이벤트만 알림
 * 2. 심각도별 다른 처리
 * 3. 알림 히스토리 관리
 * 4. 알림 통계 제공
 */
public class AlertingObserver implements EventObserver {
    private final String observerId;
    private final List<AlertInfo> alertHistory;
    private final Map<String, Integer> severityCount;
    private final Set<String> monitoredSeverities;
    private final SimpleDateFormat dateFormatter;
    private int totalAlertCount = 0;

    /**
     * AlertingObserver 생성자
     * @param observerId Observer 식별자
     */
    public AlertingObserver(String observerId) {
        this.observerId = observerId;
        this.alertHistory = new ArrayList<>();
        this.severityCount = new HashMap<>();
        this.dateFormatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 모니터링할 심각도 레벨 설정
        this.monitoredSeverities = new HashSet<>();
        this.monitoredSeverities.add("ERROR");
        this.monitoredSeverities.add("CRITICAL");
        this.monitoredSeverities.add("WARNING");

        System.out.println("AlertingObserver created: " + observerId);
        System.out.println("Monitoring severities: " + monitoredSeverities);
    }

    @Override
    public void onEvent(ProcessEvent event) {
        try {
            String severity = extractSeverity(event);
            
            if (!shouldAlert(severity, event)) {
                // 알림 대상이 아님
                return;
            }

            // 알림 정보 생성
            AlertInfo alertInfo = new AlertInfo(event, severity);
            alertHistory.add(alertInfo);

            // 심각도별 카운트 증가
            severityCount.put(severity, severityCount.getOrDefault(severity, 0) + 1);
            totalAlertCount++;

            // 심각도별 다른 처리
            processAlertBySeverity(alertInfo);

        } catch (Exception e) {
            System.err.println("[ALERTER-" + observerId + "] Error processing alert: " + e.getMessage());
        }
    }

    @Override
    public String getObserverId() {
        return observerId;
    }

    /**
     * 이벤트에서 심각도 추출
     */
    private String extractSeverity(ProcessEvent event) {
        String eventType = event.getEventType().toUpperCase();
        String message = event.getMessage().toUpperCase();

        if (eventType.contains("CRITICAL") || message.contains("CRITICAL")) {
            return "CRITICAL";
        } else if (eventType.contains("ERROR") || eventType.contains("FAIL") || message.contains("ERROR")) {
            return "ERROR";
        } else if (eventType.contains("WARNING") || eventType.contains("WARN") || message.contains("WARNING")) {
            return "WARNING";
        } else {
            return "INFO"; // 기본값
        }
    }

    /**
     * 알림 대상인지 확인
     */
    private boolean shouldAlert(String severity, ProcessEvent event) {
        return monitoredSeverities.contains(severity);
    }

    /**
     * 심각도별 알림 처리
     */
    private void processAlertBySeverity(AlertInfo alertInfo) {
        String severity = alertInfo.getSeverity();

        switch (severity) {
            case "CRITICAL":
                sendCriticalAlert(alertInfo);
                break;
            case "ERROR":
                sendErrorAlert(alertInfo);
                break;
            case "WARNING":
                sendWarningAlert(alertInfo);
                break;
            default:
                System.out.println("[ALERTER-" + observerId + "] Unknown severity: " + severity);
        }
    }

    /**
     * CRITICAL 레벨 알림 발송
     */
    private void sendCriticalAlert(AlertInfo alertInfo) {
        System.err.println("\n" + "=".repeat(60));
        System.err.println("CRITICAL ALERT [" + observerId + "]");
        System.err.println("=".repeat(60));
        System.err.println("Event ID: " + alertInfo.getEvent().getEventId());
        System.err.println("Message: " + alertInfo.getEvent().getMessage());
        System.err.println("Source: " + alertInfo.getEvent().getSource());
        System.err.println("Time: " + alertInfo.getFormattedTimestamp());
        System.err.println("=".repeat(60));

        // 추가 알림 채널 시뮬레이션
        simulateNotificationChannels("CRITICAL", alertInfo);
    }

    /**
     * ERROR 레벨 알림 발송
     */
    private void sendErrorAlert(AlertInfo alertInfo) {
        System.err.println("\n[ERROR ALERT-" + observerId + "] " +
                alertInfo.getEvent().getMessage() +
                " (Source: " + alertInfo.getEvent().getSource() + ")");
        
        simulateNotificationChannels("ERROR", alertInfo);
    }

    /**
     * WARNING 레벨 알림 발송
     */
    private void sendWarningAlert(AlertInfo alertInfo) {
        System.out.println("[WARNING ALERT-" + observerId + "] " +
                alertInfo.getEvent().getMessage() +
                " (Source: " + alertInfo.getEvent().getSource() + ")");
        
        // WARNING은 대시보드만
        simulateNotificationChannels("WARNING", alertInfo);
    }

    /**
     * 알림 채널 시뮬레이션
     */
    private void simulateNotificationChannels(String severity, AlertInfo alertInfo) {
        switch (severity) {
            case "CRITICAL":
                System.err.println("[SMS Alert] Critical issue detected: " + alertInfo.getEvent().getEventId());
                System.err.println("[Email Alert] Sending to admin team...");
                System.err.println("[Slack Alert] Posted to #critical-alerts channel");
                break;
            case "ERROR":
                System.err.println("[Email Alert] Error notification sent");
                System.err.println("[Slack Alert] Posted to #errors channel");
                break;
            case "WARNING":
                System.out.println("[Dashboard Alert] Warning logged to monitoring dashboard");
                break;
        }
    }

    /**
     * 알림 히스토리를 반환하는 메소드
     */
    public List<AlertInfo> getAlertHistory() {
        return new ArrayList<>(alertHistory);
    }

    /**
     * 심각도별 알림 카운트를 반환하는 메소드
     */
    public Map<String, Integer> getSeverityCount() {
        return new HashMap<>(severityCount);
    }

    /**
     * 전체 알림 카운트를 반환하는 메소드
     */
    public int getTotalAlertCount() {
        return totalAlertCount;
    }

    /**
     * 알림 통계를 출력하는 메소드
     */
    public void printAlertStats() {
        System.out.println("\n=== Alert Statistics [" + observerId + "] ===");
        System.out.println("Total alerts sent: " + totalAlertCount);
        System.out.println("Monitored severities: " + monitoredSeverities);
        
        if (!severityCount.isEmpty()) {
            System.out.println("Alerts by severity:");
            severityCount.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .forEach(entry ->
                            System.out.println("  " + entry.getKey() + ": " + entry.getValue()));
        }
        System.out.println("=====================================\n");
    }

    /**
     * 최근 알림들을 출력하는 메소드
     */
    public void printRecentAlerts(int count) {
        System.out.println("\n=== Recent Alerts [" + observerId + "] (Last " + count + ") ===");
        if (alertHistory.isEmpty()) {
            System.out.println("No alerts in history");
        } else {
            int startIndex = Math.max(0, alertHistory.size() - count);
            for (int i = startIndex; i < alertHistory.size(); i++) {
                AlertInfo alert = alertHistory.get(i);
                System.out.printf("%d. [%s] %s - %s (Source: %s)\n",
                        i + 1,
                        alert.getSeverity(),
                        alert.getFormattedTimestamp(),
                        alert.getEvent().getMessage(),
                        alert.getEvent().getSource());
            }
        }
        System.out.println("===============================================\n");
    }

    /**
     * 특정 심각도의 알림만 조회
     */
    public List<AlertInfo> getAlertsBySeverity(String severity) {
        List<AlertInfo> filtered = new ArrayList<>();
        for (AlertInfo alert : alertHistory) {
            if (alert.getSeverity().equals(severity)) {
                filtered.add(alert);
            }
        }
        return filtered;
    }

    /**
     * Observer 정보 문자열 반환
     */
    @Override
    public String toString() {
        return String.format("AlertingObserver{id='%s', totalAlerts=%d, severities=%s}",
                observerId, totalAlertCount, monitoredSeverities);
    }

    /**
     * 알림 정보를 담는 내부 클래스
     */
    public static class AlertInfo {
        private final ProcessEvent event;
        private final String severity;
        private final long alertTimestamp;
        private final SimpleDateFormat formatter;

        public AlertInfo(ProcessEvent event, String severity) {
            this.event = event;
            this.severity = severity;
            this.alertTimestamp = System.currentTimeMillis();
            this.formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        }

        public ProcessEvent getEvent() {
            return event;
        }

        public String getSeverity() {
            return severity;
        }

        public long getAlertTimestamp() {
            return alertTimestamp;
        }

        public String getFormattedTimestamp() {
            return formatter.format(new Date(alertTimestamp));
        }

        @Override
        public String toString() {
            return String.format("AlertInfo{severity='%s', eventId='%s', timestamp='%s'}",
                    severity, event.getEventId(), getFormattedTimestamp());
        }
    }
}