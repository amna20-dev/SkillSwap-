
package com.example.skillswap.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseUtils {

    // Get Firebase Authentication instance
    public static FirebaseAuth getAuth() {
        return FirebaseAuth.getInstance();
    }

    // Get Firestore database instance
    public static FirebaseFirestore getDatabase() {
        return FirebaseFirestore.getInstance();
    }

    // Get currently logged-in student
    public static FirebaseUser getCurrentUser() {
        return getAuth().getCurrentUser();
    }

    // Get current student's user ID
    public static String getCurrentUserId() {

        FirebaseUser user = getCurrentUser();

        if (user != null) {
            return user.getUid();
        }

        return null;
    }

    // Check whether student is logged in
    public static boolean isLoggedIn() {
        return getCurrentUser() != null;
    }
}
