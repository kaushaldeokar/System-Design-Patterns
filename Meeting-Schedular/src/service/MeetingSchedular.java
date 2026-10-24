package service;

import model.Meeting;
import model.MeetingRoom;
import model.User;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public enum MeetingSchedular {
    INSTANCE;

    private final Map<String, MeetingRoom> meetingRooms = new ConcurrentHashMap<>();
    private final Map<String, User> users = new ConcurrentHashMap<>();


    // add user method

    public void addUser(User user) {
        users.put(user.getId(),user);
    }

    // add room
    public void addMeetingRoom(MeetingRoom meetingRoom) {
        meetingRooms.put(meetingRoom.getRoomID(),meetingRoom);
    }

    public Map<String,User> getUsers(){
        return users;
    }

    public MeetingRoom getMeetingRoom(String roomID) {
        return meetingRooms.get(roomID);
    }

    public User getUser(String id) {
        return users.get(id);
    }

    // add meeting update user calender and meeting room calender
    public Meeting addMeeting(Meeting meeting) {
        // update the room calender
        meeting.getMeetingRoom().getCalendar().addMeeting(meeting);

        //update user calenders
        meeting.updateUserCalenders();
        meeting.notifyObservers(meeting);
        return meeting;
    }

    // make change in meeting schedule update both user and meeting calender
    public void updateMeeting(Meeting meeting) {
        meeting.updateStartTimeAndEndTime(meeting.getStartTime(), meeting.getEndTime());
    }

    // check meeting schedule for user and Room
    public Object[] getMeetings(User user) {
        return user.getCalendar().getMeetings().toArray();
    }







}
