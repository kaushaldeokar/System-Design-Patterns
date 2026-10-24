package model;

import java.util.ArrayList;
import java.util.List;

public class Observable {

    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void notifyObservers(Meeting o) {
        for (Observer observer : observers) {
            observer.update(o);
        }
    }
}
