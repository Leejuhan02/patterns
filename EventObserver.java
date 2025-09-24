package com.orca.patterns;

/**
 * Week 2 실습: EventObserver 인터페이스 구현
 * 
 * Observer Pattern의 Observer 인터페이스
 * 
 * 요구사항:
 * 1. 이벤트를 받아 처리하는 메소드가 있어야 합니다
 * 2. Observer의 식별자를 반환하는 메소드가 있어야 합니다
 */
public interface EventObserver {
    /**
     * 이벤트를 받아 처리하는 메소드
     * @param event 처리할 이벤트
     */
    void onEvent(ProcessEvent event);
    
    /**
     * Observer의 식별자를 반환하는 메소드
     * @return Observer ID
     */
    String getObserverId();
}