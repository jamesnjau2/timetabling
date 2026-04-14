package service;

import model.User;
import util.PasswordUtil;

import java.util.Scanner;

public class LoginService {

    private final UserService userService = new UserService();

    /**
     * Authenticates a user with username, password, and a console OTP (2FA).
     * Returns the authenticated User on success, or null on failure.
     */
    public User login(String username, String password) {
        User user = userService.getUserByUsername(username);

        if (user == null) {
            AuditService.log(0, "LOGIN_FAILED", "Unknown username: " + username);
            System.out.println("[FAILED] User not found.");
            return null;
        }

        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            AuditService.log(user.getId(), "LOGIN_FAILED", "Wrong password for user: " + username);
            System.out.println("[FAILED] Incorrect password.");
            return null;
        }

        // Password verified — proceed to 2FA
        OtpService.generateAndDisplay(username);

        Scanner sc = new Scanner(System.in);
        System.out.print("Enter OTP: ");
        String inputOtp = sc.nextLine().trim();

        if (!OtpService.validate(username, inputOtp)) {
            AuditService.log(user.getId(), "2FA_FAILED", "OTP verification failed for: " + username);
            System.out.println("[FAILED] 2FA verification failed.");
            return null;
        }

        AuditService.log(user.getId(), "LOGIN_SUCCESS", "User '" + username + "' passed 2FA and logged in.");
        System.out.println("[SUCCESS] Welcome, " + username + " [" + user.getRole() + "]");
        return user;
    }
}
