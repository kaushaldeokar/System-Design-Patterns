package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Calendar {
    private final Map<String, Meeting> meetings = new ConcurrentHashMap<>();

    public List<Meeting> getMeetings() {
        return new ArrayList<>(meetings.values());
    }

    public void addMeeting(Meeting meeting) {
        if (meeting == null) {
            return;
        }
        String key = meeting.getMeetingId();
        meetings.put(key, meeting);
    }

    public void removeMeeting(Meeting meeting) {
        if (meeting == null) {
            return;
        }
        meetings.remove(meeting.getMeetingId());
    }
}