package entity;

import java.time.LocalDateTime;

public class Ticket {
    private String id;
    private Vehicle vehicle;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private Gate entryGate;
    private Gate exitGate;
    private Spot spot;

    public Ticket(String id, Vehicle vehicle, Gate entryGate, Spot spot, LocalDateTime entryTime) {
        this.id = id;
        this.vehicle = vehicle;
        this.entryGate = entryGate;
        this.spot = spot;
        this.entryTime = entryTime;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public Vehicle getVehicle() { return vehicle; }
    public void setVehicle(Vehicle vehicle) { this.vehicle = vehicle; }

    public LocalDateTime getEntryTime() { return entryTime; }
    public void setEntryTime(LocalDateTime entryTime) { this.entryTime = entryTime; }

    public LocalDateTime getExitTime() { return exitTime; }
    public void setExitTime(LocalDateTime exitTime) { this.exitTime = exitTime; }

    public Gate getEntryGate() { return entryGate; }
    public void setEntryGate(Gate entryGate) { this.entryGate = entryGate; }

    public Gate getExitGate() { return exitGate; }
    public void setExitGate(Gate exitGate) { this.exitGate = exitGate; }

    public Spot getSpot() { return spot; }
    public void setSpot(Spot spot) { this.spot = spot; }
}