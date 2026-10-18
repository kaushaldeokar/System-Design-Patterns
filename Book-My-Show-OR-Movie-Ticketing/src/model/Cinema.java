package model;

import java.util.ArrayList;
import java.util.List;

public class Cinema {
    private Long id;
    private String cinemaName;
    private City city;
    private List<Screen> screens;

    public Cinema(Long id, String cinemaName, City city) {
        this.id = id;
        this.cinemaName = cinemaName;
        this.city = city;
        this.screens = new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCinemaName() {
        return cinemaName;
    }

    public void setCinemaName(String cinemaName) {
        this.cinemaName = cinemaName;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public List<Screen> getScreens() {
        return screens;
    }

    public void setScreens(List<Screen> screens) {
        this.screens = screens;
    }

    // Convenience mutators — keep aggregate manipulation here, not in callers
    public void addScreen(Screen screen) {
        this.screens.add(screen);
    }

    public void removeScreen(Screen screen) {
        this.screens.remove(screen);
    }
}