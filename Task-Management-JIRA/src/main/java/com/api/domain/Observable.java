package com.api.domain;

import java.util.ArrayList;
import java.util.List;

public class Observable {
    private final List<Observer> observers ;

    public Observable(){
        this.observers = new ArrayList<>();
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    public void notifyAll(String message) {
        for (Observer observer : observers) {
            observer.notify(message);
        }
    }
}
