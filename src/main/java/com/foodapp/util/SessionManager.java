package com.foodapp.util;

import com.foodapp.model.Cart;
import com.foodapp.model.User;

/** Simple singleton holding the currently authenticated user for this app session. */
public class SessionManager {

    private static User currentUser;

    private SessionManager() { }

    public static void login(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static void logout() {
        currentUser = null;
        Cart.getInstance().clear();
    }
}
