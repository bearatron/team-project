package data_access;

import entities.FoodTruck;
import entities.User;
import entities.UserType;
import use_case.login.LoginDataAccessInterface;
import use_case.signup.SignUpDataAccessInterface;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Local persistent account storage with salted PBKDF2 password hashes. */
public class FileAccountDataAccessObject implements LoginDataAccessInterface,
        SignUpDataAccessInterface {
    private static final int SALT_LENGTH = 16;
    private static final int HASH_LENGTH_BITS = 256;
    private static final int HASH_ITERATIONS = 120_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final LocalPropertiesFile propertiesFile;

    /**
     * Creates account storage at the given path.
     *
     * @param path the local account file
     */
    public FileAccountDataAccessObject(Path path) {
        this.propertiesFile = new LocalPropertiesFile(path);
    }

    @Override
    public synchronized boolean createAccount(User user, String password, FoodTruck truck,
                                             BigDecimal minimumPrice,
                                             BigDecimal maximumPrice) {
        final Properties properties = propertiesFile.read();
        final String prefix = userPrefix(user.getUserName());
        if (properties.containsKey(prefix + "type")) {
            return false;
        }

        final byte[] salt = new byte[SALT_LENGTH];
        RANDOM.nextBytes(salt);
        properties.setProperty(prefix + "type", user.getUserType().name());
        properties.setProperty(prefix + "salt", Base64.getEncoder().encodeToString(salt));
        properties.setProperty(prefix + "hash", encodeHash(password, salt));

        if (user.getUserType() == UserType.OWNER) {
            if (truck == null || minimumPrice == null || maximumPrice == null) {
                throw new IllegalArgumentException("Owner accounts require a truck and price range.");
            }
            storeTruck(properties, prefix, truck, minimumPrice, maximumPrice);
        }
        propertiesFile.write(properties);
        return true;
    }

    @Override
    public synchronized User findUser(String username) {
        final String normalizedUsername = clean(username);
        final Properties properties = propertiesFile.read();
        final String type = properties.getProperty(userPrefix(normalizedUsername) + "type");
        if (type == null) {
            return null;
        }
        return new User(normalizedUsername, UserType.valueOf(type));
    }

    @Override
    public synchronized boolean passwordMatches(String username, String password) {
        if (password == null) {
            return false;
        }
        final Properties properties = propertiesFile.read();
        final String prefix = userPrefix(clean(username));
        final String encodedSalt = properties.getProperty(prefix + "salt");
        final String encodedHash = properties.getProperty(prefix + "hash");
        if (encodedSalt == null || encodedHash == null) {
            return false;
        }

        try {
            final byte[] salt = Base64.getDecoder().decode(encodedSalt);
            final byte[] expectedHash = Base64.getDecoder().decode(encodedHash);
            final byte[] actualHash = deriveHash(password, salt);
            return MessageDigest.isEqual(expectedHash, actualHash);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    private static void storeTruck(Properties properties, String prefix, FoodTruck truck,
                                   BigDecimal minimumPrice, BigDecimal maximumPrice) {
        final String truckPrefix = prefix + "truck.";
        properties.setProperty(truckPrefix + "name", encode(truck.getName()));
        properties.setProperty(truckPrefix + "latitude",
                Double.toString(truck.getLocation().getLatitude()));
        properties.setProperty(truckPrefix + "longitude",
                Double.toString(truck.getLocation().getLongitude()));
        properties.setProperty(truckPrefix + "cuisines",
                encode(String.join("\n", truck.getCuisineType())));
        properties.setProperty(truckPrefix + "minimumPrice", minimumPrice.toPlainString());
        properties.setProperty(truckPrefix + "maximumPrice", maximumPrice.toPlainString());
    }

    private static String encodeHash(String password, byte[] salt) {
        return Base64.getEncoder().encodeToString(deriveHash(password, salt));
    }

    private static byte[] deriveHash(String password, byte[] salt) {
        final PBEKeySpec keySpec = new PBEKeySpec(password.toCharArray(), salt,
                HASH_ITERATIONS, HASH_LENGTH_BITS);
        try {
            final SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(keySpec).getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Password hashing is unavailable.", exception);
        } finally {
            keySpec.clearPassword();
        }
    }

    private static String userPrefix(String username) {
        final String encodedName = Base64.getUrlEncoder().withoutPadding().encodeToString(
                username.getBytes(StandardCharsets.UTF_8));
        return "user." + encodedName + ".";
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
