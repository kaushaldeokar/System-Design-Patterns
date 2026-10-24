import model.Meeting;
import model.MeetingRoom;
import model.User;
import service.MeetingSchedular;

import java.time.LocalDateTime;

public class Demo {


    static {

    }

    public static void main(String[] args) {

        MeetingSchedular meetingSchedular = MeetingSchedular.INSTANCE;

        // User Alice and Bob
        User Alice = new User("1","Alice");
        User Bob = new User("2","Bob");
        meetingSchedular.addUser(Alice);
        meetingSchedular.addUser(Bob);

        // Add the Room
        MeetingRoom meetingRoom = new MeetingRoom("1","B-204","4");
        meetingSchedular.addMeetingRoom(meetingRoom);


        // create meeting
        Meeting meeting = new Meeting(
                "1",
                meetingRoom,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2),
                meetingSchedular.getUsers()
        );

        meetingSchedular.addMeeting(meeting);

        System.out.println("*************************");
        meeting.setEndTime(LocalDateTime.now().plusHours(3));
        meetingSchedular.updateMeeting(meeting);
        System.out.println("*************************");







    }
}
