package entity;

import enums.SpotType;

public class TwoWheeler extends Vehicle{

    public TwoWheeler(String id, String vehicleNumber) {
        super(id, vehicleNumber);
        super.setSpotType(SpotType.TwoWheeler);
    }
}
