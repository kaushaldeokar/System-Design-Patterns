package entity;

import enums.Floor;
import enums.SpotType;

public class Spot {
    private String id;
    private SpotType spotType;
    private Boolean vacant;
    private Floor floor;

    public Spot(String id, SpotType spotType, Floor floor) {
        this.id = id;
        this.spotType = spotType;
        this.vacant = true;
        this.floor = floor;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    public void setSpotType(SpotType spotType) {
        this.spotType = spotType;
    }

    public Boolean getVacant() {
        return vacant;
    }

    public void setVacant(Boolean vacant) {
        this.vacant = vacant;
    }

    public Floor getFloor() {
        return floor;
    }

    public void setFloor(Floor floor) {
        this.floor = floor;
    }
}