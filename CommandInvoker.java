package com.orca.patterns;

import java.util.*;
import java.util.concurrent.*;

/**
 * Week 2 실습: CommandInvoker 클래스 구현
 * 
 * Command Pattern의 Invoker 역할을 하는 클래스
 * 
 * 요구사항:
 * 1. 명령 실행 관리
 * 2. 실행 히스토리 관리
 * 3. 동기/비동기 실행 지원
 * 4. 실행 통계 제공
 */
public class CommandInvoker {
    private final List<Command> commandHistory;
    private final ExecutorService executorService;
    private final Map<String, Integer> executionStats;
    private EventPublisher eventPublisher;

    /**
     * CommandInvoker 생성자
     */
    public CommandInvoker() {
        this.commandHistory = new ArrayList<>();
        this.executorService = Executors.newFixedThreadPool(5); // 비동기 실행용
        this.executionStats = new HashMap<>();
        System.out.println("CommandInvoker initialized");
    }

    /**
     * EventPublisher 설정 (이벤트 발행용)
     */
    public void setEventPublisher(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    /**
     * 동기적으로 명령을 실행하는 메소드
     * @param command 실행할 명령
     * @return 실행 성공 여부
     */
    public boolean executeCommand(Command command) {
        try {
            System.out.println("Invoker executing command: " + command.getCommandId());

            // 실행 전 이벤트 발행
            publishEvent("COMMAND_INVOKED", "Command invocation started: " + command.getCommandId());

            boolean success = command.execute();

            if (success) {
                // 히스토리에 추가
                commandHistory.add(command);

                // 통계 업데이트
                updateExecutionStats(command.getClass().getSimpleName(), true);
                System.out.println("Command executed successfully by invoker");

                // 성공 이벤트 발행
                publishEvent("COMMAND_COMPLETED", "Command completed successfully: " + command.getCommandId());
            } else {
                // 실패 통계 업데이트
                updateExecutionStats(command.getClass().getSimpleName(), false);
                System.err.println("Command execution failed");

                // 실패 이벤트 발행
                publishEvent("COMMAND_FAILED", "Command execution failed: " + command.getCommandId());
            }

            return success;

        } catch (Exception e) {
            System.err.println("Error in command execution: " + e.getMessage());
            updateExecutionStats(command.getClass().getSimpleName(), false);
            publishEvent("COMMAND_ERROR", "Command execution error: " + e.getMessage());
            return false;
        }
    }

    /**
     * 비동기적으로 명령을 실행하는 메소드
     * @param command 실행할 명령
     * @return Future 객체 (실행 결과를 나중에 확인 가능)
     */
    public Future<Boolean> executeCommandAsync(Command command) {
        return executorService.submit(() -> {
            System.out.println("Async execution started for command: " + command.getCommandId());
            try {
                Thread.sleep(100); // 비동기 실행 시뮬레이션
                return executeCommand(command);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Async execution interrupted: " + e.getMessage());
                return false;
            }
        });
    }

    /**
     * 마지막 명령을 취소하는 메소드
     * @return 취소 성공 여부
     */
    public boolean undoLastCommand() {
        if (commandHistory.isEmpty()) {
            System.out.println("No commands to undo");
            return false;
        }

        Command lastCommand = commandHistory.get(commandHistory.size() - 1);
        System.out.println("Undoing last command: " + lastCommand.getCommandId());

        boolean success = lastCommand.undo();

        if (success) {
            System.out.println("Last command undone successfully");
            publishEvent("COMMAND_UNDONE", "Command undone: " + lastCommand.getCommandId());
        } else {
            System.err.println("Failed to undo last command");
        }

        return success;
    }

    /**
     * 특정 명령을 취소하는 메소드
     * @param commandId 취소할 명령의 ID
     * @return 취소 성공 여부
     */
    public boolean undoCommand(String commandId) {
        for (Command command : commandHistory) {
            if (command.getCommandId().equals(commandId)) {
                System.out.println("Undoing command: " + commandId);
                boolean success = command.undo();
                if (success) {
                    publishEvent("COMMAND_UNDONE", "Command undone: " + commandId);
                }
                return success;
            }
        }

        System.out.println("Command not found: " + commandId);
        return false;
    }

    /**
     * 명령 히스토리를 반환하는 메소드
     * @return 명령 히스토리 (읽기 전용)
     */
    public List<Command> getCommandHistory() {
        return new ArrayList<>(commandHistory);
    }

    /**
     * 실행 통계를 반환하는 메소드
     * @return 실행 통계
     */
    public Map<String, Integer> getExecutionStats() {
        return new HashMap<>(executionStats);
    }

    /**
     * 모든 대기 중인 비동기 작업을 완료하고 종료하는 메소드
     */
    public void shutdown() {
        try {
            System.out.println("Shutting down CommandInvoker...");
            executorService.shutdown();
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
            System.out.println("CommandInvoker shut down completed");
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 실행 통계 업데이트
     */
    private void updateExecutionStats(String commandType, boolean success) {
        String key = commandType + (success ? "_SUCCESS" : "_FAILURE");
        executionStats.put(key, executionStats.getOrDefault(key, 0) + 1);
    }

    /**
     * 실행 통계 출력
     */
    public void printExecutionStats() {
        System.out.println("\n=== Execution Statistics ===");
        if (executionStats.isEmpty()) {
            System.out.println("No commands executed yet");
        } else {
            executionStats.forEach((key, value) ->
                    System.out.println(key + ": " + value));
        }
        System.out.println("Total commands in history: " + commandHistory.size());
        System.out.println("============================\n");
    }

    /**
     * 명령 히스토리 출력
     */
    public void printCommandHistory() {
        System.out.println("\n=== Command History ===");
        if (commandHistory.isEmpty()) {
            System.out.println("No commands in history");
        } else {
            for (int i = 0; i < commandHistory.size(); i++) {
                Command cmd = commandHistory.get(i);
                System.out.printf("%d. %s - %s\n", i + 1, cmd.getCommandId(), cmd.getDescription());
            }
        }
        System.out.println("=======================\n");
    }

    /**
     * 이벤트 발행 유틸리티 메소드
     */
    private void publishEvent(String eventType, String message) {
        if (eventPublisher != null) {
            ProcessEvent event = new ProcessEvent(
                    eventType,
                    message,
                    "CommandInvoker"
            );
            eventPublisher.publishEvent(event);
        }
    }
}