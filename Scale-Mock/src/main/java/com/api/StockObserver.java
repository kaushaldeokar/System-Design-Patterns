package com.api;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

// ---------- Pull-capable event ----------
final class StockEvent {
    private final Stock stock;
    private final BigDecimal oldPrice;
    private final BigDecimal newPrice;

    StockEvent(Stock stock, BigDecimal oldPrice, BigDecimal newPrice) {
        this.stock = stock;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
    }

    public Stock stock()   { return stock; }
    public BigDecimal oldPrice() { return oldPrice; }
    public BigDecimal newPrice() { return newPrice; }

    /** PULL: observer fetches current state from the subject. */
    public BigDecimal pullPrice() { return stock.getPrice(); }
}

// ---------- Observer contract ----------
@FunctionalInterface
interface Observer {
    void onStockEvent(StockEvent event);
}

// ---------- Reusable publisher (composition) ----------
final class StockPublisher {
    private final CopyOnWriteArrayList<Observer> observers = new CopyOnWriteArrayList<>();

    public void subscribe(Observer o) {
        Objects.requireNonNull(o, "observer");
        observers.add(o);
    }

    public void unsubscribe(Observer o) {
        observers.remove(o);
    }

    /** Package-private: only the owning subject should publish. */
    void publish(StockEvent event) {
        for (Observer o : observers) {          // COW: safe against concurrent remove
            try {
                o.onStockEvent(event);
            } catch (RuntimeException ex) {
                // isolate failures — one bad observer must not break others
                System.err.println("Observer failed: " + ex);
            }
        }
    }

    int observerCount() { return observers.size(); }
}

// ---------- Subject ----------
final class Stock {
    private final String name;
    private volatile BigDecimal price;          // visibility for pullers
    private final StockPublisher publisher;     // composition, not inheritance

    public Stock(String name, BigDecimal initialPrice) {
        this.name = Objects.requireNonNull(name);
        this.price = Objects.requireNonNull(initialPrice);
        this.publisher = new StockPublisher();
    }

    public String getName() { return name; }

    public BigDecimal getPrice() { return price; }   // PULL path

    public void subscribe(Observer o)   { publisher.subscribe(o); }
    public void unsubscribe(Observer o) { publisher.unsubscribe(o); }

    public void setPrice(BigDecimal newPrice) {
        Objects.requireNonNull(newPrice);
        synchronized (this) {                    // atomic old->new transition
            BigDecimal old = this.price;
            if (old.compareTo(newPrice) == 0) return;   // no duplicate notify
            this.price = newPrice;
            // Event is a snapshot: observers pulling see newPrice
            publisher.publish(new StockEvent(this, old, newPrice));
        }
    }
}

// ---------- Concrete observers ----------
final class Display implements Observer {
    @Override public void onStockEvent(StockEvent e) {
        // PUSH example
        System.out.printf("Display: %s %.2f -> %.2f%n",
                e.stock().getName(), e.oldPrice(), e.newPrice());
    }
}

final class Alert implements Observer {
    private final BigDecimal threshold;
    public Alert(BigDecimal threshold) { this.threshold = threshold; }

    @Override public void onStockEvent(StockEvent e) {
        // PULL example: decide using pulled state
        BigDecimal current = e.pullPrice();
        if (current.compareTo(threshold) > 0) {
            System.out.printf("ALERT: %s above threshold (%.2f > %.2f)%n",
                    e.stock().getName(), current, threshold);
        }
    }
}

final class LogAgent implements Observer {
    @Override public void onStockEvent(StockEvent e) {
        System.out.printf("LOG: %s %.2f -> %.2f%n",
                e.stock().getName(), e.oldPrice(), e.newPrice());
    }
}

// ---------- Demo ----------
//public class Main {
//    public static void main(String[] args) {
//        Stock ioc = new Stock("IOC", BigDecimal.valueOf(100));
//
//        Observer display = new Display();
//        Observer alert   = new Alert(BigDecimal.valueOf(105));
//        Observer log     = new LogAgent();
//
//        ioc.subscribe(display);
//        ioc.subscribe(alert);
//        ioc.subscribe(log);
//
//        ioc.setPrice(BigDecimal.valueOf(101));   // all notified
//        ioc.setPrice(BigDecimal.valueOf(106));   // alert fires (pull)
//        ioc.setPrice(BigDecimal.valueOf(106));   // duplicate suppressed
//
//        ioc.unsubscribe(alert);
//        ioc.setPrice(BigDecimal.valueOf(110));   // alert not notified
//    }
//}

//Learning -
//Use Composition rather than Inheritance in Observer
//Use Big Decimal / Integer if required
//for concurreny on list use copy on write array


public class StockObserver{

}
