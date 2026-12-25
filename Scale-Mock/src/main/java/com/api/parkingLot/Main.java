package com.api.parkingLot;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

// ─────────────────────────────────────────────────────────────
// 1. Vehicle types & pricing
// ─────────────────────────────────────────────────────────────

enum VehicleType {
    TWO_WHEELER,
    FOUR_WHEELER,
    TRUCK
}

interface PricingStrategy {
    int costPerUnit(VehicleType type);
}

class DefaultHourlyPricingStrategy implements PricingStrategy {
    private final Map<VehicleType, Integer> rates;

    public DefaultHourlyPricingStrategy(Map<VehicleType, Integer> rates) {
        this.rates = Map.copyOf(rates);
    }

    @Override
    public int costPerUnit(VehicleType type) {
        return rates.getOrDefault(type, 0);
    }
}

// ─────────────────────────────────────────────────────────────
// 2. Vehicle hierarchy + Factory
// ─────────────────────────────────────────────────────────────

abstract class Vehicle {
    private final VehicleType vehicleType;
    private final String vehicleNumber;

    protected Vehicle(VehicleType vehicleType, String vehicleNumber) {
        this.vehicleType = vehicleType;
        this.vehicleNumber = vehicleNumber;
    }

    public VehicleType getType() { return vehicleType; }
    public String getVehicleNumber() { return vehicleNumber; }
}

class Bike extends Vehicle {
    public Bike(String vehicleNumber) { super(VehicleType.TWO_WHEELER, vehicleNumber); }
}

class Car extends Vehicle {
    public Car(String vehicleNumber) { super(VehicleType.FOUR_WHEELER, vehicleNumber); }
}

class Truck extends Vehicle {
    public Truck(String vehicleNumber) { super(VehicleType.TRUCK, vehicleNumber); }
}

class VehicleFactory {
    public static Vehicle create(VehicleType type, String number) {
        return switch (type) {
            case TWO_WHEELER  -> new Bike(number);
            case FOUR_WHEELER -> new Car(number);
            case TRUCK        -> new Truck(number);
        };
    }
}

// ─────────────────────────────────────────────────────────────
// 3. Spot — encapsulated availability
// ─────────────────────────────────────────────────────────────

class Spot {
    private final VehicleType vehicleType;
    private final int spotNumber;
    private final AtomicBoolean available = new AtomicBoolean(true);

    public Spot(VehicleType vehicleType, int spotNumber) {
        this.vehicleType = vehicleType;
        this.spotNumber = spotNumber;
    }

    public VehicleType getSpotType() { return vehicleType; }
    public int getSpotNumber() { return spotNumber; }
    public boolean isAvailable() { return available.get(); }

    public boolean tryBook() { return available.compareAndSet(true, false); }
    public void markAvailable() { available.set(true); }
}

class SpotFactory {
    public static Spot create(VehicleType type, int number) {
        return new Spot(type, number);
    }
}

// ─────────────────────────────────────────────────────────────
// 4. Floor — encapsulated spots
// ─────────────────────────────────────────────────────────────

class Floor {
    private final int floorNumber;
    private final Map<Integer, Spot> spots = new ConcurrentHashMap<>();

    public Floor(int floorNumber) { this.floorNumber = floorNumber; }

    public int getFloorNumber() { return floorNumber; }

    public void addSpot(Spot spot) {
        spots.put(spot.getSpotNumber(), spot);
    }

    public Spot getSpot(int spotNumber) { return spots.get(spotNumber); }

    public Map<Integer, Spot> getSpotsView() { return Map.copyOf(spots); }
}

// ─────────────────────────────────────────────────────────────
// 5. Ticket
// ─────────────────────────────────────────────────────────────

class Ticket {
    private final Spot spot;
    private final Vehicle vehicle;
    private final int startTime;
    private int endTime;
    private int cost;

    public Ticket(Spot spot, Vehicle vehicle, int startTime) {
        this.spot = spot;
        this.vehicle = vehicle;
        this.startTime = startTime;
        this.endTime = -1;
        this.cost = -1;
    }

    public Spot getSpot() { return spot; }
    public Vehicle getVehicle() { return vehicle; }
    public int getStartTime() { return startTime; }
    public int getEndTime() { return endTime; }
    public int getCost() { return cost; }

    public void setEndTime(int endTime) { this.endTime = endTime; }
    public void setCost(int cost) { this.cost = cost; }
}

// ─────────────────────────────────────────────────────────────
// 6. Billing
// ─────────────────────────────────────────────────────────────

interface Billing {
    int calculateBill(Ticket ticket);
}

class StandardBilling implements Billing {
    private final PricingStrategy pricing;

    public StandardBilling(PricingStrategy pricing) { this.pricing = pricing; }

    @Override
    public int calculateBill(Ticket ticket) {
        int duration = ticket.getEndTime() - ticket.getStartTime();
        return duration * pricing.costPerUnit(ticket.getVehicle().getType());
    }
}

// ─────────────────────────────────────────────────────────────
// 7. TicketManager — single owner of ticket state
// ─────────────────────────────────────────────────────────────

class TicketManager {
    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();
    private final Billing billing;

    public TicketManager(Billing billing) { this.billing = billing; }

    public Ticket create(Vehicle vehicle, Spot spot, int startTime) {
        Ticket ticket = new Ticket(spot, vehicle, startTime);
        tickets.put(vehicle.getVehicleNumber(), ticket);
        return ticket;
    }

    public Optional<Ticket> get(String vehicleNumber) {
        return Optional.ofNullable(tickets.get(vehicleNumber));
    }

    public void close(Ticket ticket, int endTime) {
        ticket.setEndTime(endTime);
        ticket.setCost(billing.calculateBill(ticket));
        tickets.put(ticket.getVehicle().getVehicleNumber(), ticket);
    }

    public void remove(String vehicleNumber) {
        tickets.remove(vehicleNumber);
    }
}

// ─────────────────────────────────────────────────────────────
// 8. Gates
// ─────────────────────────────────────────────────────────────

class EntryGate {
    private final int gateNumber;
    public EntryGate(int gateNumber) { this.gateNumber = gateNumber; }
    public int getGateNumber() { return gateNumber; }
}

class ExitGate {
    private final int gateNumber;
    public ExitGate(int gateNumber) { this.gateNumber = gateNumber; }
    public int getGateNumber() { return gateNumber; }

    public boolean pay(Ticket ticket) {
        return ticket.getCost() >= 0;
    }
}

// ─────────────────────────────────────────────────────────────
// 9. ParkingLot — O(1) spot lookup via per-type queue
// ─────────────────────────────────────────────────────────────

class ParkingLot {
    private final Map<Integer, Floor> floors = new ConcurrentHashMap<>();
    private final Map<Integer, EntryGate> entryGates = new ConcurrentHashMap<>();
    private final Map<Integer, ExitGate> exitGates = new ConcurrentHashMap<>();
    private final TicketManager ticketManager;

    private final Map<VehicleType, ConcurrentLinkedQueue<Spot>> freeSpots =
            new ConcurrentHashMap<>();

    public ParkingLot(TicketManager ticketManager) {
        this.ticketManager = ticketManager;
        // Now initialises a queue for every enum constant, including TRUCK.
        for (VehicleType t : VehicleType.values()) {
            freeSpots.put(t, new ConcurrentLinkedQueue<>());
        }
    }

    public void addFloor(Floor floor) {
        floors.put(floor.getFloorNumber(), floor);
        for (Spot spot : floor.getSpotsView().values()) {
            freeSpots.get(spot.getSpotType()).offer(spot);
        }
    }

    public void addEntryGate(EntryGate gate) { entryGates.put(gate.getGateNumber(), gate); }
    public void addExitGate(ExitGate gate)   { exitGates.put(gate.getGateNumber(), gate); }

    public Ticket entry(int gateNumber, Vehicle vehicle) {
        EntryGate gate = entryGates.get(gateNumber);
        if (gate == null) throw new IllegalArgumentException("Invalid entry gate: " + gateNumber);

        Spot spot = acquireSpot(vehicle.getType());
        if (spot == null) throw new IllegalStateException("No available spot for " + vehicle.getType());

        int startTime = (int) (System.currentTimeMillis() / 1000);
        return ticketManager.create(vehicle, spot, startTime);
    }

    public Ticket exit(int gateNumber, Vehicle vehicle) {
        ExitGate gate = exitGates.get(gateNumber);
        if (gate == null) throw new IllegalArgumentException("Invalid exit gate: " + gateNumber);

        Ticket ticket = ticketManager.get(vehicle.getVehicleNumber())
                .orElseThrow(() -> new IllegalStateException("No ticket for " + vehicle.getVehicleNumber()));

        int endTime = (int) (System.currentTimeMillis() / 1000);
        ticketManager.close(ticket, endTime);

        if (!gate.pay(ticket)) {
            throw new IllegalStateException("Payment failed for " + vehicle.getVehicleNumber());
        }

        ticket.getSpot().markAvailable();
        freeSpots.get(ticket.getSpot().getSpotType()).offer(ticket.getSpot());
        ticketManager.remove(vehicle.getVehicleNumber());
        return ticket;
    }

    private Spot acquireSpot(VehicleType type) {
        Spot candidate = freeSpots.get(type).poll();
        if (candidate != null && candidate.tryBook()) {
            return candidate;
        }
        return null;
    }
}

// ─────────────────────────────────────────────────────────────
// 10. Main — full flow demo (now includes a truck)
// ─────────────────────────────────────────────────────────────

public class Main {
    public static void main(String[] args) throws InterruptedException {
        PricingStrategy pricing = new DefaultHourlyPricingStrategy(Map.of(
                VehicleType.TWO_WHEELER,  10,
                VehicleType.FOUR_WHEELER, 20,
                VehicleType.TRUCK,        40
        ));
        TicketManager ticketManager = new TicketManager(new StandardBilling(pricing));

        Floor floor1 = new Floor(1);
        floor1.addSpot(SpotFactory.create(VehicleType.FOUR_WHEELER, 1));
        floor1.addSpot(SpotFactory.create(VehicleType.TWO_WHEELER,  2));
        floor1.addSpot(SpotFactory.create(VehicleType.FOUR_WHEELER, 3));
        floor1.addSpot(SpotFactory.create(VehicleType.TRUCK,        4));

        ParkingLot lot = new ParkingLot(ticketManager);
        lot.addFloor(floor1);
        lot.addEntryGate(new EntryGate(1));
        lot.addExitGate(new ExitGate(2));

        Vehicle car   = VehicleFactory.create(VehicleType.FOUR_WHEELER, "KA-01-1234");
        Vehicle bike  = VehicleFactory.create(VehicleType.TWO_WHEELER,  "KA-01-5678");
        Vehicle truck = VehicleFactory.create(VehicleType.TRUCK,        "KA-01-9012");

        Ticket carTicket   = lot.entry(1, car);
        Ticket bikeTicket  = lot.entry(1, bike);
        Ticket truckTicket = lot.entry(1, truck);
        System.out.println("Car entered   → spot " + carTicket.getSpot().getSpotNumber());
        System.out.println("Bike entered  → spot " + bikeTicket.getSpot().getSpotNumber());
        System.out.println("Truck entered → spot " + truckTicket.getSpot().getSpotNumber());

        Thread.sleep(2000);

        Ticket truckExit = lot.exit(2, truck);
        System.out.println("Truck exited  → duration=" + (truckExit.getEndTime() - truckExit.getStartTime())
                + "s, cost=" + truckExit.getCost());

        // Truck spot is now reusable
        Vehicle truck2 = VehicleFactory.create(VehicleType.TRUCK, "KA-01-7777");
        Ticket truck2Ticket = lot.entry(1, truck2);
        System.out.println("Second truck entered → spot " + truck2Ticket.getSpot().getSpotNumber());
    }
}