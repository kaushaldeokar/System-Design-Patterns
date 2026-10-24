package model;

public class MeetingRoom {
    private String roomID;
    private String roomName;
    private String capacity;
    private final Calendar calendar;

    public MeetingRoom(String roomID, String roomName, String capacity) {
        this.roomID = roomID;
        this.roomName = roomName;
        this.capacity = capacity;
        this.calendar = new Calendar();
    }

    public String getRoomID() {
        return roomID;
    }

    public void setRoomID(String roomID) {
        this.roomID = roomID;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public Calendar getCalendar() {
        return calendar;
    }

}