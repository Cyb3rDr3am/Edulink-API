package edulink.utility;

import org.apache.commons.lang3.RandomStringUtils;

import java.security.SecureRandom;

public class CheckField {

    private static final char[] POSSIBLE_CHARACTERS = 
        (new String("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789")).toCharArray();
    private static final int LENGTH_PASSWORD = 8;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public static boolean isEmptyField(String field) {
        return field == null || field.trim().equals("");
    }

    public static String generatePassword() {
        return RandomStringUtils.random(
            LENGTH_PASSWORD, 
            0,
            POSSIBLE_CHARACTERS.length-1,
            false, 
            false, 
            POSSIBLE_CHARACTERS, 
            SECURE_RANDOM
        );
    }
}
