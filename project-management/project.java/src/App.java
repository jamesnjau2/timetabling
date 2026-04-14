import model.Course;
import model.Room;
import model.Timetable;
import model.User;
import service.*;

import java.util.List;
import java.util.Scanner;

public class App {

    static Scanner sc = new Scanner(System.in);
    static LoginService loginService                       = new LoginService();
    static UserService userService                         = new UserService();
    static CourseService courseService                     = new CourseService();
    static RoomService roomService                         = new RoomService();
    static TimetableService timetableService               = new TimetableService();
    static LecturerAvailabilityService availabilityService = new LecturerAvailabilityService();

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("      UNIVERSITY TIMETABLE SYSTEM         ");
        System.out.println("==========================================");

        boolean running = true;
        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> handleLogin();
                case "2" -> handleRegister();
                case "0" -> { System.out.println("Goodbye."); running = false; }
                default  -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // AUTH
    // -------------------------------------------------------------------------

    private static void handleLogin() {
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();

        User user = loginService.login(username, password);
        if (user == null) return;

        switch (user.getRole()) {
            case "admin"    -> adminMenu(user);
            case "lecturer" -> lecturerMenu(user);
            case "student"  -> studentMenu(user);
            default         -> System.out.println("[WARNING] Unknown role.");
        }
    }

    private static void handleRegister() {
        System.out.print("Username: ");
        String username = sc.nextLine().trim();
        System.out.print("Password: ");
        String password = sc.nextLine().trim();
        System.out.print("Role (admin / lecturer / student): ");
        String role = sc.nextLine().trim().toLowerCase();

        if (!role.equals("admin") && !role.equals("lecturer") && !role.equals("student")) {
            System.out.println("[WARNING] Invalid role. Must be admin, lecturer, or student.");
            return;
        }
        userService.register(username, password, role);
    }

    // -------------------------------------------------------------------------
    // ADMIN MENU
    // -------------------------------------------------------------------------

    private static void adminMenu(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- ADMIN MENU [" + user.getUsername() + "] ---");
            System.out.println("1. Manage Courses");
            System.out.println("2. Manage Rooms");
            System.out.println("3. Manage Timetable");
            System.out.println("4. View Audit Log");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> manageCourses(user);
                case "2" -> manageRooms(user);
                case "3" -> manageTimetable(user);
                case "4" -> {
                    System.out.print("How many recent entries to show? (default 20): ");
                    String n = sc.nextLine().trim();
                    int limit = n.isEmpty() ? 20 : Integer.parseInt(n);
                    AuditService.printRecentLogs(limit);
                }
                case "0" -> {
                    AuditService.log(user.getId(), "LOGOUT", user.getUsername() + " logged out.");
                    System.out.println("Logged out.");
                    active = false;
                }
                default -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    private static void manageCourses(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- COURSE MANAGEMENT ---");
            System.out.println("1. View All Courses");
            System.out.println("2. Add Course");
            System.out.println("3. Delete Course");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> {
                    List<Course> courses = courseService.getAllCourses();
                    if (courses.isEmpty()) { System.out.println("No courses found."); break; }
                    System.out.printf("%-5s %-12s %s%n", "ID", "Code", "Name");
                    System.out.println("-".repeat(40));
                    for (Course c : courses)
                        System.out.printf("%-5d %-12s %s%n", c.getId(), c.getCourseCode(), c.getCourseName());
                }
                case "2" -> {
                    System.out.print("Course Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Course Code: ");
                    String code = sc.nextLine().trim();
                    if (courseService.addCourse(name, code))
                        AuditService.log(user.getId(), "ADD_COURSE", "Added course: " + code + " - " + name);
                }
                case "3" -> {
                    System.out.print("Course ID to delete: ");
                    int id = Integer.parseInt(sc.nextLine().trim());
                    if (courseService.deleteCourse(id))
                        AuditService.log(user.getId(), "DELETE_COURSE", "Deleted course ID: " + id);
                }
                case "0" -> active = false;
                default  -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    private static void manageRooms(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- ROOM MANAGEMENT ---");
            System.out.println("1. View All Rooms");
            System.out.println("2. Add Room");
            System.out.println("3. Delete Room");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> {
                    List<Room> rooms = roomService.getAllRooms();
                    if (rooms.isEmpty()) { System.out.println("No rooms found."); break; }
                    System.out.printf("%-5s %-20s %s%n", "ID", "Room Name", "Capacity");
                    System.out.println("-".repeat(35));
                    for (Room r : rooms)
                        System.out.printf("%-5d %-20s %d%n", r.getId(), r.getRoomName(), r.getCapacity());
                }
                case "2" -> {
                    System.out.print("Room Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Capacity: ");
                    int cap = Integer.parseInt(sc.nextLine().trim());
                    if (roomService.addRoom(name, cap))
                        AuditService.log(user.getId(), "ADD_ROOM", "Added room: " + name);
                }
                case "3" -> {
                    System.out.print("Room ID to delete: ");
                    int id = Integer.parseInt(sc.nextLine().trim());
                    if (roomService.deleteRoom(id))
                        AuditService.log(user.getId(), "DELETE_ROOM", "Deleted room ID: " + id);
                }
                case "0" -> active = false;
                default  -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    private static void manageTimetable(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- TIMETABLE MANAGEMENT ---");
            System.out.println("1. View Full Timetable");
            System.out.println("2. Add Timetable Entry");
            System.out.println("3. Delete Timetable Entry");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> printTimetable(timetableService.getAllEntries());
                case "2" -> {
                    System.out.print("Module ID: ");
                    int moduleId = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Room ID: ");
                    int roomId = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Lecturer ID: ");
                    int lecId = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Day (e.g. Monday): ");
                    String day = sc.nextLine().trim();
                    System.out.print("Start Time (HH:MM): ");
                    String start = sc.nextLine().trim();
                    System.out.print("End Time (HH:MM): ");
                    String end = sc.nextLine().trim();
                    if (timetableService.addEntry(moduleId, roomId, lecId, day, start, end))
                        AuditService.log(user.getId(), "ADD_TIMETABLE",
                            "Added entry: module=" + moduleId + " room=" + roomId + " " + day + " " + start + "-" + end);
                }
                case "3" -> {
                    System.out.print("Entry ID to delete: ");
                    int id = Integer.parseInt(sc.nextLine().trim());
                    if (timetableService.deleteEntry(id))
                        AuditService.log(user.getId(), "DELETE_TIMETABLE", "Deleted timetable entry ID: " + id);
                }
                case "0" -> active = false;
                default  -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // LECTURER MENU
    // -------------------------------------------------------------------------

    private static void lecturerMenu(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- LECTURER MENU [" + user.getUsername() + "] ---");
            System.out.println("1. View My Timetable");
            System.out.println("2. Manage My Availability");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> {
                    printTimetable(timetableService.getByLecturer(user.getId()));
                    AuditService.log(user.getId(), "VIEW_TIMETABLE", user.getUsername() + " viewed their timetable.");
                }
                case "2" -> manageAvailability(user);
                case "0" -> {
                    AuditService.log(user.getId(), "LOGOUT", user.getUsername() + " logged out.");
                    System.out.println("Logged out.");
                    active = false;
                }
                default -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    private static void manageAvailability(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- MY AVAILABILITY ---");
            System.out.println("1. View My Availability");
            System.out.println("2. Add Availability Slot");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> {
                    List<String> slots = availabilityService.getAvailability(user.getId());
                    if (slots.isEmpty()) System.out.println("No availability set.");
                    else slots.forEach(s -> System.out.println("  " + s));
                }
                case "2" -> {
                    System.out.print("Day (e.g. Monday): ");
                    String day = sc.nextLine().trim();
                    System.out.print("Start Time (HH:MM): ");
                    String start = sc.nextLine().trim();
                    System.out.print("End Time (HH:MM): ");
                    String end = sc.nextLine().trim();
                    if (availabilityService.setAvailability(user.getId(), day, start, end))
                        AuditService.log(user.getId(), "SET_AVAILABILITY",
                            user.getUsername() + " set availability: " + day + " " + start + "-" + end);
                }
                case "0" -> active = false;
                default  -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // STUDENT MENU
    // -------------------------------------------------------------------------

    private static void studentMenu(User user) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- STUDENT MENU [" + user.getUsername() + "] ---");
            System.out.println("1. View Full Timetable");
            System.out.println("0. Logout");
            System.out.print("Choice: ");
            switch (sc.nextLine().trim()) {
                case "1" -> {
                    printTimetable(timetableService.getAllEntries());
                    AuditService.log(user.getId(), "VIEW_TIMETABLE", user.getUsername() + " viewed the timetable.");
                }
                case "0" -> {
                    AuditService.log(user.getId(), "LOGOUT", user.getUsername() + " logged out.");
                    System.out.println("Logged out.");
                    active = false;
                }
                default -> System.out.println("[WARNING] Invalid option.");
            }
        }
    }

    // -------------------------------------------------------------------------
    // HELPERS
    // -------------------------------------------------------------------------

    private static void printTimetable(List<Timetable> entries) {
        if (entries.isEmpty()) { System.out.println("No timetable entries found."); return; }
        System.out.printf("%-5s %-10s %-8s %-10s %-12s %-8s%n",
            "ID", "Module", "Room", "Lecturer", "Day", "Time");
        System.out.println("-".repeat(60));
        for (Timetable t : entries)
            System.out.printf("%-5d %-10d %-8d %-10d %-12s %s-%s%n",
                t.getId(), t.getModuleId(), t.getRoomId(), t.getLecturerId(),
                t.getDayOfWeek(), t.getStartTime(), t.getEndTime());
    }
}
