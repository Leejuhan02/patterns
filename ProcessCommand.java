package com.orca.patterns;

import java.util.UUID;

/**
 * Week 2 실습: ProcessCommand 클래스 구현
 * 
 * Command Pattern의 구체적인 Command 구현체
 * 
 * 요구사항:
 * 1. 데이터 처리 명령
 * 2. 실행/취소 상태 관리
 * 3. 이벤트 발행 기능 포함
 * 4. 실행 결과 저장
 */
public class ProcessCommand implements Command {
    private final String commandId;
    private final String description;
    private String inputData;
    private String result;
    private String originalData; // undo를 위한 원본 데이터
    private boolean executed = false;
    private EventPublisher eventPublisher;

    /**
     * ProcessCommand 생성자
     * @param inputData 처리할 입력 데이터
     * @param description 명령 설명
     */
    public ProcessCommand(String inputData, String description) {
        this.commandId = "CMD-" + UUID.randomUUID().toString().substring(0, 8);
        this.inputData = inputData;
        this.originalData = inputData; // 원본 데이터 백업
        this.description = description;
        System.out.println("ProcessCommand created: " + commandId + " - " + description);
    }

    /**
     * EventPublisher와 함께 생성하는 생성자
     */
    public ProcessCommand(String inputData, String description, EventPublisher eventPublisher) {
        this(inputData, description);
        this.eventPublisher = eventPublisher;
    }

    /**
     * EventPublisher 설정
     */
    public void setEventPublisher(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public boolean execute() {
        try {
            if (executed) {
                System.out.println("Command already executed: " + commandId);
                return false;
            }

            System.out.println("Executing command: " + description);
            
            // 실제 데이터 처리 로직 (시뮬레이션)
            if ("null".equals(inputData)) {
                throw new IllegalArgumentException("Cannot process null data");
            }
            
            // 다양한 처리 타입 시뮬레이션
            result = processData(inputData);
            executed = true;

            // 성공 이벤트 발행
            publishEvent("COMMAND_EXECUTED", "Command executed successfully: " + commandId);
            
            System.out.println("Command executed successfully. Result: " + result);
            return true;

        } catch (Exception e) {
            System.err.println("Command execution failed: " + e.getMessage());
            
            // 실패 이벤트 발행
            publishEvent("COMMAND_FAILED", "Command execution failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean undo() {
        try {
            if (!executed) {
                System.out.println("Command not executed yet: " + commandId);
                return false;
            }

            System.out.println("Undoing command: " + description);

            // 원본 데이터로 복원
            inputData = originalData;
            result = null;
            executed = false;

            // 취소 이벤트 발행
            publishEvent("COMMAND_UNDONE", "Command undone successfully: " + commandId);
            
            System.out.println("Command undone successfully");
            return true;

        } catch (Exception e) {
            System.err.println("Command undo failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getCommandId() {
        return commandId;
    }

    /**
     * 데이터 처리 로직 (시뮬레이션)
     */
    private String processData(String data) {
        if (data == null || data.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid input data");
        }

        // 다양한 처리 타입 시뮬레이션
        if (data.toLowerCase().contains("reverse")) {
            return new StringBuilder(data).reverse().toString();
        } else if (data.toLowerCase().contains("uppercase")) {
            return data.toUpperCase();
        } else if (data.toLowerCase().contains("sort")) {
            char[] chars = data.toCharArray();
            java.util.Arrays.sort(chars);
            return new String(chars);
        } else {
            // 기본 처리: 접두사 추가
            return "Processed: " + data + " [" + System.currentTimeMillis() + "]";
        }
    }

    /**
     * 이벤트 발행 유틸리티 메소드
     */
    private void publishEvent(String eventType, String message) {
        if (eventPublisher != null) {
            ProcessEvent event = new ProcessEvent(eventType, message, "ProcessCommand");
            eventPublisher.publishEvent(event);
        }
    }

    // 추가 유틸리티 메소드들

    /**
     * 명령 실행 여부 확인
     * @return 실행 여부
     */
    public boolean isExecuted() {
        return executed;
    }

    /**
     * 실행 결과 반환
     * @return 실행 결과 (실행되지 않았으면 null)
     */
    public String getResult() {
        return result;
    }

    /**
     * 입력 데이터 반환
     * @return 입력 데이터
     */
    public String getInputData() {
        return inputData;
    }

    /**
     * 원본 데이터 반환
     * @return 원본 데이터
     */
    public String getOriginalData() {
        return originalData;
    }

    /**
     * 명령 정보 문자열 반환
     * @return 명령 정보
     */
    @Override
    public String toString() {
        return String.format("ProcessCommand{id='%s', description='%s', executed=%s, result='%s'}",
                commandId, description, executed, result);
    }

    /**
     * 명령의 상세 상태 정보 출력
     */
    public void printStatus() {
        System.out.println("=== Command Status ===");
        System.out.println("ID: " + commandId);
        System.out.println("Description: " + description);
        System.out.println("Executed: " + executed);
        System.out.println("Input Data: " + inputData);
        System.out.println("Original Data: " + originalData);
        System.out.println("Result: " + (result != null ? result : "None"));
        System.out.println("=====================");
    }
}