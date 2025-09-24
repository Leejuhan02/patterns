package com.orca.patterns;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.List;

/**
 * Week 2 실습: EventPublisher 클래스 구현 (Observer Pattern - Subject)
 * 
 * Observer Pattern의 Subject/Publisher 구현
 * 
 * 요구사항:
 * 1. Observer들을 관리할 수 있어야 합니다 (추가/제거)
 * 2. 이벤트를 모든 Observer에게 알릴 수 있어야 합니다
 * 3. Thread-safe해야 합니다
 * 4. 예외 처리가 포함되어야 합니다
 */
public class EventPublisher {
    // Thread-safe한 Observer 목록
    private final List<EventObserver> observers;
    private final String publisherId;

    /**
     * EventPublisher 생성자
     * @param publisherId Publisher 식별자
     */
    public EventPublisher(String publisherId) {
        this.observers = new CopyOnWriteArrayList<>();
        this.publisherId = publisherId;
        System.out.println("EventPublisher created with ID: " + publisherId);
    }

    /**
     * 기본 생성자 (ID 자동 생성)
     */
    public EventPublisher() {
        this("DEFAULT-PUBLISHER");
    }

    /**
     * Observer 등록 메소드
     * @param observer 등록할 Observer
     */
    public synchronized void addObserver(EventObserver observer) {
        if (observer == null) {
            System.out.println("Cannot add null observer");
            return;
        }

        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("Observer added: " + observer.getObserverId() + " to Publisher: " + publisherId);
        } else {
            System.out.println("Observer already registered: " + observer.getObserverId());
        }
    }

    /**
     * Observer 등록 (subscribe 메소드 별명)
     */
    public synchronized void subscribe(EventObserver observer) {
        addObserver(observer);
    }

    /**
     * Observer 제거 메소드
     * @param observer 제거할 Observer
     */
    public synchronized void removeObserver(EventObserver observer) {
        if (observer == null) {
            System.out.println("Cannot remove null observer");
            return;
        }

        if (observers.remove(observer)) {
            System.out.println("Observer removed: " + observer.getObserverId() + " from Publisher: " + publisherId);
        } else {
            System.out.println("Observer not found: " + observer.getObserverId());
        }
    }

    /**
     * Observer 제거 (unsubscribe 메소드 별명)
     */
    public synchronized void unsubscribe(EventObserver observer) {
        removeObserver(observer);
    }

    /**
     * 이벤트 발행 메소드
     * @param event 발행할 이벤트
     */
    public void publishEvent(ProcessEvent event) {
        if (event == null) {
            System.out.println("Cannot publish null event");
            return;
        }

        System.out.println("Publishing event: " + event.getEventType() + " to " + observers.size() + " observers");

        // 모든 observer에게 이벤트 알림 (예외 처리 포함)
        for (EventObserver observer : observers) {
            try {
                observer.onEvent(event);
            } catch (Exception e) {
                System.err.println("Error notifying observer " + observer.getObserverId() + ": " + e.getMessage());
                // 한 Observer의 예외가 다른 Observer에게 영향을 주지 않도록 계속 진행
            }
        }
    }

    /**
     * 등록된 Observer 수 반환
     * @return Observer 수
     */
    public int getObserverCount() {
        return observers.size();
    }

    /**
     * Publisher ID 반환
     * @return Publisher ID
     */
    public String getPublisherId() {
        return publisherId;
    }

    /**
     * 모든 Observer 제거
     */
    public synchronized void clearObservers() {
        int count = observers.size();
        observers.clear();
        System.out.println("Cleared " + count + " observers from Publisher: " + publisherId);
    }

    /**
     * Publisher 정보 문자열 반환
     */
    @Override
    public String toString() {
        return String.format("EventPublisher{id='%s', observerCount=%d}", publisherId, observers.size());
    }
}