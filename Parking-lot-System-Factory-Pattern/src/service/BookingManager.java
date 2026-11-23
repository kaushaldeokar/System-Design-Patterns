package service;

import entity.Gate;
import entity.Spot;
import entity.Ticket;
import entity.Vehicle;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BookingManager {

    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();

    public Ticket createTicket(Vehicle vehicle, Spot spot, Gate entryGate) {
        Ticket ticket = new Ticket(
                UUID.randomUUID().toString(),
                vehicle,
                entryGate,
                spot,
                LocalDateTime.now()
        );
        tickets.put(vehicle.getId(), ticket);
        return ticket;
    }

    public Ticket getTicket(String vehicleId) {
        return tickets.get(vehicleId);
    }
}