package database;

import models.User;

/**
 * SessionManager — global singleton that holds the currently logged-in user.
 * Call SessionManager.login(user) after successful auth.
 * Call SessionManager.getUser() anywhere to check who is logged in.
 */
public class SessionManager {

    private static User currentUser = null;

    public static void login(User user) { currentUser = user; }
    public static void logout()         { currentUser = null; }

    public static User    getUser()      { return currentUser; }
    public static boolean isLoggedIn()   { return currentUser != null; }

    public static boolean isAdmin()   { return isLoggedIn() && currentUser.getRole() == User.Role.ADMIN;   }
    public static boolean isDoctor()  { return isLoggedIn() && currentUser.getRole() == User.Role.DOCTOR;  }
    public static boolean isPatient() { return isLoggedIn() && currentUser.getRole() == User.Role.PATIENT; }

    public static String linkedId() {
        return isLoggedIn() ? currentUser.getLinkedId() : "";
    }
}
