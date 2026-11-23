import entity.*;

public class Main {
    public static void main(String[] args) {
        ParkingLotSystem parkingLotSystem = new ParkingLotSystem();

        Gate entryGate = new Gate("1","1");

        Vehicle vehicle = new TwoWheeler("1","MP68T1199");

        // check for spot //

        Spot spot = parkingLotSystem.getAvailableSpot(vehicle);

        // try creating ticket

        Ticket ticket = parkingLotSystem.checkIn(spot,vehicle,entryGate);


        System.out.println(ticket.getVehicle().getVehicleNumber());







    }
}