import concurrency.BookingManager;
import enums.SeatType;
import model.*;
import service.BookMyShow;

import java.time.LocalDateTime;
import java.util.List;

public class BookMyShowDemo {

    public static void main(String[] args) {
        BookMyShow bookMyShow = BookMyShow.INSTANCE;

        // ---------- setup ----------
        City nyc = bookMyShow.addCity(1L, "New York");

        // build a screen with seats (physical layout only — no status here)
        Screen screen1 = new Screen(10L, "Screen 1");
        screen1.addSeat(new Seat(1L, "A1", SeatType.SILVER));
        screen1.addSeat(new Seat(2L, "A2", SeatType.GOLD));
        screen1.addSeat(new Seat(3L, "A3", SeatType.PLATINUM));
        screen1.addSeat(new Seat(4L, "A4", SeatType.PLATINUM));

        Cinema amc = bookMyShow.addCinema(100L, "AMC Times Square", nyc.getId());
        amc.addScreen(screen1);

        Movie matrix = bookMyShow.addMovie(1000L, "The Matrix");

        Show matrixShow = bookMyShow.addShow(
                5000L, matrix.getId(), amc.getId(), screen1.getId(),
                LocalDateTime.now().plusHours(2));

        // ---------- scenario: Alice books A1 + A2 ----------
        // (delegates to your booking flow — SeatLockManager, payment, etc.)
        // ... call into booking service here

        System.out.println("Demo ran: show " + matrixShow.getId()
                + " at " + matrixShow.getDateTime());

        // User Flow
        User alice  = bookMyShow.createUser(200L, "Alice");
        matrix.addObserver(alice);
        matrix.notifyObservers(matrix);

        List<Show> shows = bookMyShow.getShowsForMovieInCity(matrix.getId(), nyc.getId());

        // try booking the first show available

        Show show = shows.getFirst();

        // Booking creation

        // ---------- pick seats ----------
        List<ShowSeat> desiredSeats = List.of(
                show.getShowSeats().get(0),   // A1
                show.getShowSeats().get(1)    // A2
        );

        // ---------- book ----------
        Booking booking = BookingManager.INSTANCE.createBooking(
                9000L,               // bookingId
                alice.getId(),       // userId
                show.getId(),        // showId
                desiredSeats,
                500.0                // price — TODO: compute from pricing strategy
        );

        if (booking == null) {
            System.out.println("Booking failed — seats unavailable");
            return;
        }

        System.out.println("Booking " + booking.getId() + " created for "
                + alice.getId() + " — seats: " + booking.getSeats());

        System.out.println(booking.getSeats().get(0).getStatus());








    }
}