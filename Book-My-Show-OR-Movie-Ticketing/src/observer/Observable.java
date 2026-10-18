package observer;

import model.Movie;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Observable {
    private final List<Observer> observers = new CopyOnWriteArrayList<>();

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void notifyObservers(Movie event) {
        for (Observer observer : observers) {
            observer.notifyObserver(event);
        }
    }
}