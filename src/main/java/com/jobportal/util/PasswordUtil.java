
package com.jobportal.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Password ko secure hash mein convert karega
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // Entered password ko stored hash se verify karega
    public static boolean checkPassword(
            String password, String hashedPassword) {

        return BCrypt.checkpw(password, hashedPassword);
    }
}
