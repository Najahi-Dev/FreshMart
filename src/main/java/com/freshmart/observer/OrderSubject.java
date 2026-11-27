package com.freshmart.observer;

/**
 * OBSERVER PATTERN - the subject interface.
 * Order implements this so observers can subscribe to its status changes.
 */
public interface OrderSubject {

    void attach(OrderObserver observer);

    void detach(OrderObserver observer);

    void notifyObservers();
}
