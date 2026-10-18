package model;

import enums.SeatType;

public class Seat {
    private Long id;
    private String seatNo;
    private SeatType type;

    public Seat(Long id, String seatNo, SeatType type) {
        this.id = id;
        this.seatNo = seatNo;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSeatNo() {
        return seatNo;
    }

    public void setSeatNo(String seatNo) {
        this.seatNo = seatNo;
    }

    public SeatType getType() {
        return type;
    }

    public void setType(SeatType type) {
        this.type = type;
    }
}