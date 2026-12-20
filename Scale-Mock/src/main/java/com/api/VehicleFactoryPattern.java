package com.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// ---------- Product abstraction ----------
interface Vehicle {
    void engine();
}

class Truck implements Vehicle {
    @Override public void engine() { System.out.println("Truck"); }
}
class Car implements Vehicle {
    @Override public void engine() { System.out.println("Car"); }
}
class Bike implements Vehicle {
    @Override public void engine() { System.out.println("Bike"); }
}
class DefaultVehicle implements Vehicle {
    @Override public void engine() { System.out.println("Default"); }
}

// ---------- Parameter object (fixes "hard-coded construction") ----------
final class VehicleSpec {
    private final String label;     // e.g. "Sports Car"
    private final int horsePower;

    VehicleSpec(String label, int horsePower) {
        this.label = label;
        this.horsePower = horsePower;
    }
    String label()      { return label; }
    int horsePower()    { return horsePower; }

    static VehicleSpec empty() { return new VehicleSpec("", 0); }
}

// ---------- Creator abstraction (Factory Method) ----------
abstract class VehicleCreator {
    /** Subclass hook: decides which concrete Vehicle to instantiate. */
    public abstract Vehicle create(VehicleSpec spec);

    /** Key under which this creator registers itself. */
    public abstract String type();
}

// ---------- Concrete creators (each owns its creation logic) ----------
class TruckCreator extends VehicleCreator {
    @Override public String type() { return "truck"; }
    @Override public Vehicle create(VehicleSpec spec) {
        System.out.println("[creating Truck, hp=" + spec.horsePower() + "]");
        return new Truck();
    }
}
class CarCreator extends VehicleCreator {
    @Override public String type() { return "car"; }
    @Override public Vehicle create(VehicleSpec spec) {
        System.out.println("[creating Car, label=" + spec.label() + "]");
        return new Car();
    }
}
class BikeCreator extends VehicleCreator {
    @Override public String type() { return "bike"; }
    @Override public Vehicle create(VehicleSpec spec) {
        System.out.println("[creating Bike]");
        return new Bike();
    }
}
class DefaultCreator extends VehicleCreator {
    @Override public String type() { return "default"; }
    @Override public Vehicle create(VehicleSpec spec) { return new DefaultVehicle(); }
}

// ---------- Registry / Dispatcher (runtime request handling) ----------
class VehicleFactory {
    private final Map<String, VehicleCreator> creators = new ConcurrentHashMap<>();

    // Dynamic registration — no edit to this class when new types appear
    public VehicleFactory register(VehicleCreator creator) {
        creators.put(creator.type().toLowerCase(), creator);
        return this;   // fluent
    }

    /**
     * Runtime entry point: takes a String request (+ optional spec)
     * and delegates to the matching creator. Never uses new/switch here.
     */
    public Vehicle createVehicle(String requestType, VehicleSpec spec) {
        if (spec == null) spec = VehicleSpec.empty();
        VehicleCreator creator = (requestType == null)
                ? creators.get("default")
                : creators.getOrDefault(requestType.toLowerCase(), creators.get("default"));
        return creator.create(spec);   // Factory Method invoked
    }

    public Vehicle createVehicle(String requestType) {
        return createVehicle(requestType, VehicleSpec.empty());
    }
}

// ---------- Client ----------
//public class Main {
//    public static void main(String[] args) {
//        // 1. Build factory and register creators (could be loaded from config/SPI)
//        VehicleFactory factory = new VehicleFactory()
//                .register(new TruckCreator())
//                .register(new CarCreator())
//                .register(new BikeCreator())
//                .register(new DefaultCreator());
//
//        // 2. Runtime requests — String-driven, no new on concrete vehicles
//        factory.createVehicle("car",   new VehicleSpec("Sports", 450)).engine();
//        factory.createVehicle("bike").engine();
//        factory.createVehicle("truck", new VehicleSpec("Hauler", 600)).engine();
//        factory.createVehicle("plane").engine();   // -> Default
//
//        // 3. Dynamic registration at runtime (Open/Closed)
//        factory.register(new VehicleCreator() {
//            @Override public String type() { return "scooter"; }
//            @Override public Vehicle create(VehicleSpec spec) {
//                return () -> System.out.println("Scooter");
//            }
//        });
//        factory.createVehicle("scooter").engine();
//    }
//}



public class VehicleFactoryPattern {
}



