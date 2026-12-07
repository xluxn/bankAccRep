
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Customer {

    private String name;
    private String username;
    private String passwordHash;
    private int accountNumber;

    public Customer(String name, String username,
                    String passwordHash, int accountNumber) {
        this.name = name;
        this.username = username;
        this.passwordHash = passwordHash;
        this.accountNumber = accountNumber;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hash = md.digest(
                password.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b & 0xff));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Hashing unavailable.", e);
        }
    }

    public boolean checkPassword(String password) {
        return passwordHash.equals(hashPassword(password));
    }
}
