package observer;

import model.Movie;
import model.Seat;

public interface Observer {
    void notifyObserver(Movie movie);
}
