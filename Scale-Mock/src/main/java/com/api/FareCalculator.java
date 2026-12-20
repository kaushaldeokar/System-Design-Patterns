package com.api;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// ---------- Domain ----------
enum Ride {
    SCOOTER(1, 1),
    BIKE(5, 2),
    CAB(10, 3);

    private final int chargePerKm;
    private final int chargePerMin;

    Ride(int chargePerKm, int chargePerMin) {
        this.chargePerKm = chargePerKm;
        this.chargePerMin = chargePerMin;
    }
    public double getChargePerKM()  { return chargePerKm; }
    public double getChargePerMin() { return chargePerMin; }
}

record FareRequest(int distanceKm, int durationMin, Ride ride, double multiplier) {
    FareRequest {
        if (distanceKm < 0 || durationMin < 0)
            throw new IllegalArgumentException("distance/duration must be >= 0");
        if (ride == null) throw new IllegalArgumentException("ride required");
        if (multiplier <= 0)
            throw new IllegalArgumentException("multiplier must be > 0");
    }
}

// ---------- Strategy interface ----------
interface FareStrategy {
    double calculateFare(FareRequest request);
}

// ---------- Base fare (fixes Math.min bug: now sums km + time) ----------
class BaseFareStrategy implements FareStrategy {
    @Override
    public double calculateFare(FareRequest r) {
        double kmCharge  = r.ride().getChargePerKM()  * r.distanceKm();
        double minCharge = r.ride().getChargePerMin() * r.durationMin();
        return (kmCharge + minCharge) * r.multiplier();
    }
}

// ---------- Concrete strategies ----------
class StandardStrategy implements FareStrategy {
    private final FareStrategy base = new BaseFareStrategy();
    @Override public double calculateFare(FareRequest r) { return base.calculateFare(r); }
}

class SurgeStrategy implements FareStrategy {
    private final FareStrategy base = new BaseFareStrategy();
    private final double factor;
    SurgeStrategy(double factor) { this.factor = factor; }
    @Override public double calculateFare(FareRequest r) {
        return base.calculateFare(r) * factor;
    }
}

class PoolStrategy implements FareStrategy {
    private final FareStrategy base = new BaseFareStrategy();
    private final double discount;
    PoolStrategy(double discount) { this.discount = discount; }
    @Override public double calculateFare(FareRequest r) {
        return base.calculateFare(r) * discount;
    }
}

class NightStrategy implements FareStrategy {
    private final FareStrategy base = new BaseFareStrategy();
    private final double nightMultiplier;
    NightStrategy(double nightMultiplier) { this.nightMultiplier = nightMultiplier; }
    @Override public double calculateFare(FareRequest r) {
        return base.calculateFare(r) * nightMultiplier;
    }
}

// ---------- Composition: stack surcharges/discounts ----------
class CompositeStrategy implements FareStrategy {
    private final FareStrategy base;
    private final List<FareStrategy> modifiers;

    CompositeStrategy(FareStrategy base, List<FareStrategy> modifiers) {
        this.base = base;
        this.modifiers = List.copyOf(modifiers);
    }

    @Override
    public double calculateFare(FareRequest r) {
        double baseFare = base.calculateFare(r);
        double total = baseFare;
        for (FareStrategy m : modifiers) {
            total += (m.calculateFare(r) - baseFare);
        }
        return total;
    }
}

// ---------- Rule enum + registry (runtime swap, OCP) ----------
enum PricingRule {
    STANDARD, SURGE, POOL, NIGHT,
    SURGE_NIGHT, POOL_NIGHT
}

final class PricingContext {
    private final Map<PricingRule, FareStrategy> registry = new ConcurrentHashMap<>();

    public static PricingContext INSTANCE = new PricingContext();

    public static PricingContext getINSTANCE(){
        return INSTANCE;
    }

    private PricingContext() {
        FareStrategy base = new StandardStrategy();
        registry.put(PricingRule.STANDARD,    base);
        registry.put(PricingRule.SURGE,       new SurgeStrategy(1.5));
        registry.put(PricingRule.POOL,        new PoolStrategy(0.8));
        registry.put(PricingRule.NIGHT,       new NightStrategy(1.2));
        registry.put(PricingRule.SURGE_NIGHT, new CompositeStrategy(
                base, List.of(new SurgeStrategy(1.5), new NightStrategy(1.2))));
        registry.put(PricingRule.POOL_NIGHT,  new CompositeStrategy(
                base, List.of(new PoolStrategy(0.8), new NightStrategy(1.2))));
    }

    public double fare(PricingRule rule, FareRequest req) {
        FareStrategy s = registry.get(rule);
        if (s == null) throw new IllegalArgumentException("Unknown rule: " + rule);
        return s.calculateFare(req);
    }

    /** Open/Closed: register new pricing schemes at runtime. */
    public void register(PricingRule rule, FareStrategy strategy) {
        registry.put(rule, strategy);
    }
}

// ---------- Client ----------
//public class Main {
//    public static void main(String[] args) {
//        PricingContext ctx = PricingContext.getINSTANCE();
//        FareRequest req = new FareRequest(10, 9, Ride.BIKE, 1.0);
//
//        System.out.printf("STANDARD    = %.2f%n", ctx.fare(PricingRule.STANDARD,    req)); // 68.00
//        System.out.printf("SURGE       = %.2f%n", ctx.fare(PricingRule.SURGE,       req)); // 102.00
//        System.out.printf("POOL        = %.2f%n", ctx.fare(PricingRule.POOL,        req)); // 54.40
//        System.out.printf("NIGHT       = %.2f%n", ctx.fare(PricingRule.NIGHT,       req)); // 81.60
//        System.out.printf("SURGE_NIGHT = %.2f%n", ctx.fare(PricingRule.SURGE_NIGHT, req)); // 122.40
//        System.out.printf("POOL_NIGHT  = %.2f%n", ctx.fare(PricingRule.POOL_NIGHT,  req)); // 65.28
//    }
//}



////Learning
//Factory Mathods with Decorator Design
//Singleton
// DONOT use the abstract factory every where its over Engineering
// ENMS to hold the strategy based variables


