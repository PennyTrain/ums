package main.java.university.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

//https://gist.github.com/ToastShaman/11120277
//https://github.com/pranaypallav/Password_Security_Services/blob/master/PasswordUtils.java
/**
 * Creates and checks salted password hashes using Java's built-in cryptography.
 * Stored format: algorithm$iterations$Base64Salt$Base64Hash.
 */
public final class PasswordUtils {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;
    private static final int MAX_VERIFY_ITERATIONS = 10_000_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtils() {
    }

    /**
     * Creates a new hash, including a fresh salt, for a registration or reset.
     * The caller remains responsible for clearing its password array.
     *
     * @param password the password to hash
     * @return the complete stored password-hash string
     * @throws GeneralSecurityException if the cryptographic operation fails
     */
    public static String hashPassword(char[] password)
            throws GeneralSecurityException {

        if (password == null || password.length == 0) {
            throw new IllegalArgumentException("Password must not be empty.");
        }

        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);

        byte[] hash = derive(password, salt, ITERATIONS);

        try {
            return ALGORITHM + "$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);
        } finally {
            Arrays.fill(hash, (byte) 0);
        }
    }

    /**
     * Checks a login password against a stored hash. Unsupported or malformed
     * stored values return false; unavailable cryptography is reported separately.
     * This method does not modify the caller's password array.
     *
     * @param password the password entered by the user
     * @param storedHash the complete password_hash value read from JSON
     * @return true when the password matches
     * @throws GeneralSecurityException if the cryptographic operation fails
     */
    public static boolean verifyPassword(char[] password, String storedHash)
            throws GeneralSecurityException {

        if (password == null || password.length == 0 || storedHash == null) {
            return false;
        }

        try {
            String[] parts = storedHash.split("\\$", -1);

            if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            // Bound the amount of work requested by an imported hash string.
            if (iterations < 1 || iterations > MAX_VERIFY_ITERATIONS) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_BYTES || expectedHash.length != KEY_BITS / 8) {
                return false;
            }

            byte[] actualHash = derive(password, salt, iterations);

            try {
                return MessageDigest.isEqual(expectedHash, actualHash);
            } finally {
                Arrays.fill(actualHash, (byte) 0);
            }

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations)
            throws GeneralSecurityException {

        PBEKeySpec specification = new PBEKeySpec(
                password, salt, iterations, KEY_BITS
        );

        try {
            return SecretKeyFactory.getInstance(ALGORITHM)
                    .generateSecret(specification)
                    .getEncoded();
        } finally {
            specification.clearPassword();
        }
    }
}
