package com.orca.patterns;

/**
 * Week 2 실습: Command 인터페이스 구현
 * 
 * Command Pattern의 Command 인터페이스
 * 
 * 요구사항:
 * 1. 명령을 실행하는 메소드
 * 2. 명령을 취소하는 메소드 (가능한 경우)
 * 3. 명령 설명을 반환하는 메소드
 * 4. 명령 ID를 반환하는 메소드
 */
public interface Command {
    /**
     * 명령을 실행하는 메소드
     * @return 성공하면 true, 실패하면 false
     */
    boolean execute();
    
    /**
     * 명령을 취소하는 메소드
     * @return 성공하면 true, 실패하면 false
     */
    boolean undo();
    
    /**
     * 명령 설명을 반환하는 메소드
     * @return 명령에 대한 설명
     */
    String getDescription();
    
    /**
     * 명령 ID를 반환하는 메소드
     * @return 명령의 고유 식별자
     */
    String getCommandId();
}