package entity;

import enums.SpotType;

public abstract class Vehicle {
    private String id;
    private String vehicleNumber;
    private SpotType spotType;

    public Vehicle(String id, String vehicleNumber) {
        this.id = id;
        this.vehicleNumber = vehicleNumber;
        this.spotType=null;
    }

    public Vehicle() {

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public SpotType getSpotType() {
        return spotType;
    }

    protected void setSpotType(SpotType spotType){
        this.spotType=spotType;
    }
}