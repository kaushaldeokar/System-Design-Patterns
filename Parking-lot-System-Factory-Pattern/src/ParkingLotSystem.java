import entity.Gate;
import entity.Spot;
import entity.Ticket;
import entity.Vehicle;
import service.BookingManager;
import service.SpotManager;

public class ParkingLotSystem {

    private final SpotManager spotManager;
    private final BookingManager bookingManager;

    public ParkingLotSystem(){
        this.bookingManager = new BookingManager();
        this.spotManager = new SpotManager();
        initParkingLot();
    }


    public void initParkingLot(){
        //fill the spot to use//
        spotManager.initSpot();
    }

    public Spot getAvailableSpot(Vehicle vehicle){
        Spot spot = spotManager.getAvailableSpot(vehicle.getSpotType());
        if(spot==null)throw new RuntimeException("No Spot Available");
        return spot;
    }

    public Ticket checkIn(Spot spot, Vehicle vehicle, Gate entryGate){
        spotManager.markSpotOccupied(spot);
        return bookingManager.createTicket(vehicle,spot,entryGate);
    }

}
