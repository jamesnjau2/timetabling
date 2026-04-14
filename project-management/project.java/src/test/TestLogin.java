package test;

import model.User;
import service.LoginService;

public class TestLogin {

    public static void main(String[] args) {
        LoginService loginService = new LoginService();

        User user = loginService.login("admin", "admin123");

        if (user != null) {
            System.out.println("[SUCCESS] Logged in as: " + user);
        } else {
            System.out.println("[FAILED] Login failed.");
        }
    }
}
