package concurrency;

import enums.SeatStatus;
import model.Booking;
import model.Show;
import model.ShowSeat;
import model.User;
import service.BookMyShow;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public enum BookingManager {
    INSTANCE;

    private final BookMyShow bookMyShow = BookMyShow.INSTANCE;

    private final Map<Long, Booking> bookings = new ConcurrentHashMap<>();
    private final Map<Long, Map<Long, Booking>> bookingsByUser = new ConcurrentHashMap<>(); // userId -> bookingId -> Booking

    private final Map<Long, Object> showLocks = new ConcurrentHashMap<>();
    private final Map<Long, Map<Long, String>> seatLocks = new ConcurrentHashMap<>();

    public Booking createBooking(Long bookingId,
                                 Long userId,
                                 Long showId,
                                 List<ShowSeat> showSeats,
                                 double price) {

        if (showSeats == null || showSeats.isEmpty())
            throw new IllegalArgumentException("No seats selected");

        Show show = bookMyShow.getShow(showId);
        if (show == null) throw new IllegalArgumentException("Unknown show: " + showId);

        User user = bookMyShow.getUser(userId);
        if (user == null) throw new IllegalArgumentException("Unknown user: " + userId);

        if (showSeats.stream().anyMatch(Objects::isNull))
            throw new IllegalArgumentException("Null seat in selection");

        // Lock the seats//

        // try for payment //

        // payment confirm //

        // change seat status

        for (ShowSeat showSeat : showSeats) {
            showSeat.setStatus(SeatStatus.BOOKED);
        }



        Booking booking = new Booking(
                bookingId, userId,
                show.getCinema().getId(),
                show.getScreen().getId(),
                showId, showSeats, price);

        // Register
        bookings.put(bookingId, booking);
        bookingsByUser
                .computeIfAbsent(userId, k -> new ConcurrentHashMap<>())
                .put(bookingId, booking);

        return booking;
    }
}