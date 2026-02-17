package org.example.serverSide.server.serverModel;


public final class PasswordUtil {

    private PasswordUtil() {}

    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        return true;
    }
}
