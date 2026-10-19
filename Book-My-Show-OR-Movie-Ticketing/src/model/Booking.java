package model;

import enums.SeatStatus;

import java.util.ArrayList;
import java.util.List;

public class Booking {
    private Long id;
    private Long userId;
    private Long cinemaId;
    private Long screenId;
    private Long showId;
    private List<ShowSeat> seats;
    private double price;

    public Booking(Long id, Long userId, Long cinemaId, Long screenId,
                   Long showId, List<ShowSeat> seats, double price) {
        this.id = id;
        this.userId = userId;
        this.cinemaId = cinemaId;
        this.screenId = screenId;
        this.showId = showId;
        this.seats = (seats == null) ? new ArrayList<>() : new ArrayList<>(seats);
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCinemaId() {
        return cinemaId;
    }

    public void setCinemaId(Long cinemaId) {
        this.cinemaId = cinemaId;
    }

    public Long getScreenId() {
        return screenId;
    }

    public void setScreenId(Long screenId) {
        this.screenId = screenId;
    }

    public Long getShowId() {
        return showId;
    }

    public void setShowId(Long showId) {
        this.showId = showId;
    }

    public List<ShowSeat> getSeats() {
        return seats;
    }

    public void setSeats(List<ShowSeat> seats) {
        this.seats = (seats == null) ? new ArrayList<>() : new ArrayList<>(seats);
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    /**
     * Confirms (books) every seat in this booking.
     * Only seats currently LOCKED by this booking's user are confirmed.
     * Returns true only if all seats transitioned successfully.
     */
    public boolean confirmSeats() {
        if (seats == null || seats.isEmpty()) return false;

        for (ShowSeat s : seats) {
            if (s.getStatus() != SeatStatus.LOCKED
                    || !userId.equals(s.getLockedBy())) {
                return false;
            }
        }
        for (ShowSeat s : seats) {
            s.setStatus(SeatStatus.BOOKED);
            s.setLockedBy(null);
        }
        return true;
    }
}