package model;

public class User implements Observer {
    private String id;
    private String name;
    private Calendar calendar;

    public User() {
    }

    public User(String id, String name) {
        this.id = id;
        this.name = name;
        this.calendar = new Calendar();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Calendar getCalendar() {
        return calendar;
    }

    public void setCalendar(Calendar calendar) {
        this.calendar = calendar;
    }

    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public void update(Meeting o) {
        System.out.println("User " + this.name + " updated for Meeting " + o.toString());
    }
}