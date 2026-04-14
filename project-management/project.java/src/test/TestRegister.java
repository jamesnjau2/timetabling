package test;

import service.UserService;

public class TestRegister {

    public static void main(String[] args) {
        UserService userService = new UserService();

        boolean result = userService.register("admin", "admin123", "admin");

        if (result) {
            System.out.println("[SUCCESS] Registration test passed.");
        } else {
            System.out.println("[FAILED] Registration test failed.");
        }
    }
}
