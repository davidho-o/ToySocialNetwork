package repository;

import domain.User;

import java.util.function.Predicate;

/**
 * Utilitary class with filtering criterias for users
 * Each static method returns a {@code Predicate<User>}
 */
public class UsersCriterias {
    //private constructor to prevent instantiating (bcuz it's a utilitary class)
    private UsersCriterias() {}

    public static Predicate<User> withLastName(String lastName){
        return user -> user.getLastName().equalsIgnoreCase(lastName);
    }

    public static Predicate<User> withFirstName(String firstName){
        return user -> user.getFirstName().equalsIgnoreCase(firstName);
    }

    public static Predicate<User> firstNameStartsWith(String prefix){
        return user -> user.getFirstName().toLowerCase().startsWith(prefix.toLowerCase());
    }
}
