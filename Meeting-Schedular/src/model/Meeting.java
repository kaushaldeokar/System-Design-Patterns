package model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public class Meeting extends Observable {
    private String meetingId;
    private MeetingRoom meetingRoom;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Map<String, User> users;

    public Meeting(String meetingId,MeetingRoom meetingRoom, LocalDateTime startTime, LocalDateTime endTime, Map<String, User> users) {
        this.meetingId = meetingId;
        this.meetingRoom = meetingRoom;
        this.startTime = startTime;
        this.endTime = endTime;
        this.users = new HashMap<>();
        if (users != null) {
            for (User user : users.values()) {
                addUser(user);
            }
        }
    }

    public String getMeetingId() {
        return meetingId;
    }

    public void setMeetingId(String meetingId) {
        this.meetingId = meetingId;
    }

    public MeetingRoom getMeetingRoom() {
        return meetingRoom;
    }

    public void setMeetingRoom(MeetingRoom meetingRoom) {
        this.meetingRoom = meetingRoom;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public void updateStartTimeAndEndTime(LocalDateTime startTime, LocalDateTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
        notifyObservers(this);
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Map<String, User> getUsers() {
        return users;
    }

    public void setUsers(Map<String, User> users) {
        this.users = new HashMap<>();
        if (users != null) {
            for (User user : users.values()) {
                addUser(user);
            }
        }
    }

    public void addUser(User user) {
        if (user == null) {
            return;
        }
        if (users == null) {
            users = new HashMap<>();
        }
        users.put(user.getId(), user);
        addObserver(user);
    }

    public void updateUserCalenders(){
        for(User user : users.values()){
            user.getCalendar().addMeeting(this);
        }
    }

    @Override
    public String toString() {
        return "Meeting{" +
                "meetingId='" + meetingId + '\'' +
                ", meetingRoom=" + (meetingRoom != null ? meetingRoom.getRoomName() : "null") +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", participants=" + (users != null ? users.size() : 0) +
                '}';
    }
}