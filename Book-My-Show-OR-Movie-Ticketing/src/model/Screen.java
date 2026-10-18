package model;

import java.util.ArrayList;
import java.util.List;

public class Screen {
    private Long id;
    private String name;
    private List<Seat> seats;

    public Screen(Long id, String name) {
        this.id = id;
        this.name = name;
        this.seats = new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }

    public void addSeat(Seat seat) {
        this.seats.add(seat);
    }

    public void removeSeat(Seat seat) {
        this.seats.remove(seat);
    }
}