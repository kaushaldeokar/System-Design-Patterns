package service;

import entity.Spot;
import enums.Floor;
import enums.SpotType;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SpotManager {

    public final Map<String, Spot> spots = new ConcurrentHashMap<>();


    public void initSpot(){
        for(int i=1;i<=10;i++){
            Spot spot = new Spot(String.valueOf(i), SpotType.TwoWheeler, Floor.FIRST);
            spots.computeIfAbsent(spot.getId(),s -> spot);
        }

        for(int i=11;i<=20;i++){
            Spot spot = new Spot( String.valueOf(i), SpotType.FourWheeler, Floor.SECOND);
            spots.computeIfAbsent(spot.getId(),s -> spot);
        }
    }

    public Spot getAvailableSpot(SpotType spotType) {
        for (Map.Entry<String, Spot> entry : spots.entrySet()) {
            Spot spot = entry.getValue();
            if (spot.getSpotType() == spotType && Boolean.TRUE.equals(spot.getVacant())) {
                return spot;
            }
        }
        return null;
    }

    public void markSpotOccupied(Spot spot) {
        Spot existing = spots.get(spot.getId());
        if (existing == null) {
            throw new IllegalArgumentException("Unknown spot: " + spot.getId());
        }
        existing.setVacant(false);
    }




}
