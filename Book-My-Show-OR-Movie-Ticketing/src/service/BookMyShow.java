package service;

import model.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public enum BookMyShow {

    INSTANCE;

    private final Map<Long, City>   cities   = new ConcurrentHashMap<>();
    private final Map<Long, Cinema> cinemas  = new ConcurrentHashMap<>();
    private final Map<Long, Movie>  movies   = new ConcurrentHashMap<>();
    private final Map<Long, User>   users    = new ConcurrentHashMap<>();
    private final Map<Long, Show>   shows    = new ConcurrentHashMap<>();

    // ---------- read access ----------

    public Map<Long, City>   getCities()   { return Collections.unmodifiableMap(cities); }
    public Map<Long, Cinema> getCinemas()  { return Collections.unmodifiableMap(cinemas); }
    public Map<Long, Movie>  getMovies()   { return Collections.unmodifiableMap(movies); }
    public Map<Long, User>   getUsers()    { return Collections.unmodifiableMap(users); }
    public Map<Long, Show>   getShows()    { return Collections.unmodifiableMap(shows); }

    public City   getCity(Long id)   { return cities.get(id); }
    public Cinema getCinema(Long id) { return cinemas.get(id); }
    public Movie  getMovie(Long id)  { return movies.get(id); }
    public User   getUser(Long id)   { return users.get(id); }
    public Show   getShow(Long id)   { return shows.get(id); }

    // ---------- write access (validated, invariant-preserving) ----------

    public City addCity(Long id, String name) {
        return cities.computeIfAbsent(id, k -> new City(k, name));
    }

    public Movie addMovie(Long id, String title) {
        return movies.computeIfAbsent(id, k -> new Movie(k, title));
    }

    public Cinema addCinema(Long id, String name, Long cityId) {
        City city = cities.get(cityId);
        if (city == null) {
            throw new IllegalArgumentException("Unknown city: " + cityId);
        }
        return cinemas.computeIfAbsent(id, k -> new Cinema(k, name, city));
    }

    public User createUser(Long id, String name) {
        return users.computeIfAbsent(id, k -> new User(k, name));
    }

    public Show addShow(Long id,
                        Long movieId,
                        Long cinemaId,
                        Long screenId,
                        java.time.LocalDateTime dateTime) {
        Movie  movie  = movies.get(movieId);
        Cinema cinema = cinemas.get(cinemaId);
        if (movie == null)  throw new IllegalArgumentException("Unknown movie: " + movieId);
        if (cinema == null) throw new IllegalArgumentException("Unknown cinema: " + cinemaId);

        Screen screen = cinema.getScreens().stream()
                .filter(s -> s.getId().equals(screenId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Screen " + screenId + " not found in cinema " + cinemaId));

        return shows.computeIfAbsent(id,
                k -> new Show(k, movie, cinema, screen, dateTime));
    }

    // ---------- optionally expose a few conveniences ----------

    public Cinema addCinema(Long id, String name, City city) {
        return addCinema(id, name, city.getId());
    }


    // ---------- queries ----------

    /**
     * All movies currently registered in the system.
     */
    public List<Movie> getAllMovies() {
        return List.copyOf(movies.values());
    }

    /**
     * All shows for a given movie across all cinemas.
     * Returns an empty list if the movie doesn't exist or has no shows.
     */

    public List<Show> getShowsForMovie(Long movieId) {
        Movie movie = movies.get(movieId);
        if (movie == null) throw new IllegalArgumentException("Unknown movie: " + movieId);
        return shows.values().stream()
                .filter(s -> movieId.equals(s.getMovie().getId()))
                .toList();
    }

    public List<Show> getShowsForMovieInCity(Long movieId, Long cityId) {
        return getShowsForMovie(movieId).stream()
                .filter(s -> s.getCinema() != null
                        && s.getCinema().getCity() != null
                        && cityId.equals(s.getCinema().getCity().getId()))
                .toList();
    }




}