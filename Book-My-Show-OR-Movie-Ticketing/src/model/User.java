package model;

import observer.Observer;

public class User implements Observer {

    private Long id;
    private String name;

    public User(Long id, String name) {
        this.id = id;
        this.name = name;
    }


    @Override
    public void notifyObserver(Movie movie){
        System.out.println("Observer notified for release of movie " + movie.getName());
    }

    public Long getId() {
        return id;
    }
}
