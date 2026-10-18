package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Show {
    private Long id;
    private Movie movie;
    private Cinema cinema;
    private Screen screen;
    private LocalDateTime dateTime;
    private List<ShowSeat> showSeats;

    public Show(Long id, Movie movie, Cinema cinema, Screen screen,
                LocalDateTime dateTime) {
        this.id = id;
        this.movie = movie;
        this.cinema = cinema;
        this.screen = screen;
        this.dateTime = dateTime;
        this.showSeats = new ArrayList<>();

        // One ShowSeat per physical seat on the screen — this is where per-show
        // availability lives (NOT on Seat).
        for (Seat seat : screen.getSeats()) {
            this.showSeats.add(new ShowSeat(seat));
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public Cinema getCinema() {
        return cinema;
    }

    public void setCinema(Cinema cinema) {
        this.cinema = cinema;
    }

    public Screen getScreen() {
        return screen;
    }

    public void setScreen(Screen screen) {
        this.screen = screen;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public List<ShowSeat> getShowSeats() {
        return showSeats;
    }

    public void setShowSeats(List<ShowSeat> showSeats) {
        this.showSeats = showSeats;
    }
}