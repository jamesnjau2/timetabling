package service;

import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;

/**
 * Console-based Two-Factor Authentication (2FA) using a one-time password (OTP).
 * Generates a 6-digit OTP, displays it on the console (simulating delivery),
 * and validates the user's input against it within a time window.
 */
public class OtpService {

    private static final int OTP_LENGTH        = 6;
    private static final long EXPIRY_MILLIS    = 5 * 60 * 1000L; // 5 minutes

    // Stores pending OTPs: username -> [otp, expiryTime]
    private static final Map<String, long[]> otpStore = new HashMap<>();

    private static final SecureRandom random = new SecureRandom();

    /**
     * Generates and "delivers" an OTP for the given username.
     * In a real system this would be sent via email or SMS.
     * For this console application it is printed directly.
     */
    public static void generateAndDisplay(String username) {
        int otp = 100000 + random.nextInt(900000); // always 6 digits
        long expiry = System.currentTimeMillis() + EXPIRY_MILLIS;

        otpStore.put(username, new long[]{ otp, expiry });

        System.out.println("--------------------------------------------------");
        System.out.println("  Two-Factor Authentication");
        System.out.println("  Your one-time password is: " + otp);
        System.out.println("  This code expires in 5 minutes.");
        System.out.println("--------------------------------------------------");
    }

    /**
     * Validates the OTP entered by the user.
     *
     * @param username  the username attempting login
     * @param inputOtp  the OTP string entered by the user
     * @return true if the OTP is correct and has not expired
     */
    public static boolean validate(String username, String inputOtp) {
        if (!otpStore.containsKey(username)) {
            System.out.println("[ERROR] No OTP found for user: " + username);
            return false;
        }

        long[] entry  = otpStore.get(username);
        long storedOtp = entry[0];
        long expiry    = entry[1];

        if (System.currentTimeMillis() > expiry) {
            otpStore.remove(username);
            System.out.println("[ERROR] OTP has expired. Please log in again.");
            return false;
        }

        try {
            long entered = Long.parseLong(inputOtp.trim());
            if (entered == storedOtp) {
                otpStore.remove(username); // OTP is single-use
                return true;
            } else {
                System.out.println("[ERROR] Incorrect OTP.");
                return false;
            }
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Invalid OTP format. Enter the 6-digit code.");
            return false;
        }
    }
}
