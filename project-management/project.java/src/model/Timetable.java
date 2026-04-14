package model;

public class Timetable {

    private int id;
    private int moduleId;   // FK to Module
    private int roomId;     // FK to Room
    private int lecturerId; // FK to User (lecturer)
    private String dayOfWeek;
    private String startTime;
    private String endTime;

    public Timetable() {}

    public Timetable(int id, int moduleId, int roomId, int lecturerId,
                     String dayOfWeek, String startTime, String endTime) {
        this.id = id;
        this.moduleId = moduleId;
        this.roomId = roomId;
        this.lecturerId = lecturerId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getModuleId() { return moduleId; }
    public void setModuleId(int moduleId) { this.moduleId = moduleId; }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public int getLecturerId() { return lecturerId; }
    public void setLecturerId(int lecturerId) { this.lecturerId = lecturerId; }

    public String getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(String dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    @Override
    public String toString() {
        return "Timetable{id=" + id + ", moduleId=" + moduleId + ", roomId=" + roomId
                + ", lecturerId=" + lecturerId + ", day='" + dayOfWeek
                + "', " + startTime + "-" + endTime + "}";
    }
}
