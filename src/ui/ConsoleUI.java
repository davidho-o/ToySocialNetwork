package ui;

import domain.Friendship;
import domain.User;
import domain.validators.ValidationException;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;

import java.util.Scanner;

/**
 * User Interface class providing a command-line interface (Console UI)
 * for interacting with the application services (Users, Friendships, and Communities).
 */
public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final CommunityService communityService;
    private final Scanner scanner;

    /**
     * Instantiates a new Console UI with the required application services.
     *
     * @param userService       the service for managing users
     * @param friendshipService the service for managing friendships
     * @param communityService  the service for analyzing social communities
     */
    public ConsoleUI(UserService userService, FriendshipService friendshipService, CommunityService communityService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Runs the console application loop, displaying the menu and processing user choices.
     */
    public void run() {
        while (true) {
            printMenu();
            System.out.print("Option: ");
            String option = scanner.nextLine().trim();

            switch (option) {
                case "1" -> uiAddUser();
                case "2" -> uiRemoveUser();
                case "3" -> uiAddFriendship();
                case "4" -> uiRemoveFriendship();
                case "5" -> uiPrintAllUsers();
                case "6" -> uiPrintAllFriendships();
                case "7" -> uiNumberOfCommunities();
                case "8" -> uiMostSocialCommunity();
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid input. Try again.");
            }
        }
    }

    /**
     * Prints the main menu options to the console.
     */
    private void printMenu() {
        System.out.println("\n================ MENU ================");
        System.out.println("1. Add User");
        System.out.println("2. Delete User");
        System.out.println("3. Add Friendship");
        System.out.println("4. Delete Friendship");
        System.out.println("5. Show all Users");
        System.out.println("6. Show all Friendships");
        System.out.println("7. No. of communities");
        System.out.println("8. Most sociable community");
        System.out.println("0. Exit");
        System.out.println("=======================================");
    }

    /* USERS */

    /**
     * Handles user input for adding a new user and invokes the user service.
     */
    private void uiAddUser() {
        try {
            System.out.print("User ID: ");
            Long id = Long.parseLong(scanner.nextLine().trim());
            System.out.print("First name: ");
            String firstName = scanner.nextLine().trim();
            System.out.print("Last name: ");
            String lastName = scanner.nextLine().trim();

            User user = new User(id, firstName, lastName);
            userService.addUser(user);
            System.out.println("User added successfully!");
        } catch (NumberFormatException e) {
            System.out.println("ID must be a valid number!");
        } catch (ValidationException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Handles user input for removing an existing user by their ID and invokes the user service.
     */
    private void uiRemoveUser() {
        try {
            System.out.print("User ID to remove: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            User removed = userService.removeUser(id);
            if (removed != null) {
                System.out.println("User " + removed.getFirstName() + " " + removed.getLastName() + " was removed.");
            } else {
                System.out.println("User with ID " + id + " does not exist.");
            }
        } catch (NumberFormatException e) {
            System.out.println("ID must be a valid number!");
        } catch (ValidationException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Displays all registered users to the console.
     */
    private void uiPrintAllUsers() {
        System.out.println("\n--- Users List ---");
        Iterable<User> users = userService.getAllUsers();
        boolean empty = true;
        for (User u : users) {
            empty = false;
            System.out.println("ID: " + u.getId() + " | " + u.getFirstName() + " " + u.getLastName());
        }
        if (empty) {
            System.out.println("No users registered.");
        }
    }

    /* FRIENDSHIPS */

    /**
     * Handles user input for creating a new friendship between two users and invokes the friendship service.
     */
    private void uiAddFriendship() {
        try {
            System.out.print("First user ID: ");
            Long id1 = Long.parseLong(scanner.nextLine().trim());
            System.out.print("Second user ID: ");
            Long id2 = Long.parseLong(scanner.nextLine().trim());

            friendshipService.addFriendship(id1, id2);
            System.out.println("Friendship added successfully!");
        } catch (NumberFormatException e) {
            System.out.println("IDs must be valid numbers!");
        } catch (ValidationException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Handles user input for removing an existing friendship between two users and invokes the friendship service.
     */
    private void uiRemoveFriendship() {
        try {
            System.out.print("First user ID: ");
            Long id1 = Long.parseLong(scanner.nextLine().trim());
            System.out.print("Second user ID: ");
            Long id2 = Long.parseLong(scanner.nextLine().trim());

            friendshipService.removeFriendship(id1, id2);
            System.out.println("Friendship removed successfully!");
        } catch (NumberFormatException e) {
            System.out.println("IDs must be valid numbers!");
        } catch (ValidationException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Displays all registered friendships to the console.
     */
    private void uiPrintAllFriendships() {
        System.out.println("\n--- Friendships List ---");
        Iterable<Friendship> friendships = friendshipService.getAllFriendships();
        boolean empty = true;
        for (Friendship f : friendships) {
            empty = false;
            System.out.println("Friendship between ID " + f.getId().getLeft() +
                    " and ID " + f.getId().getRight() +
                    " [Created at: " + f.getDate() + "]");
        }
        if (empty) {
            System.out.println("No friendships registered.");
        }
    }

    /* COMMUNITIES */

    /**
     * Computes and prints the total number of connected communities in the network.
     */
    private void uiNumberOfCommunities() {
        int count = communityService.numberOfCommunities();
        System.out.println("\nTotal number of communities: " + count);
    }

    /**
     * Computes and prints the most sociable community/ies (having the longest path/diameter).
     */
    private void uiMostSocialCommunity() {
        System.out.println("\nMost sociable community/ies:");
        Iterable<Iterable<User>> result = communityService.getMostSocialCommunities();

        for (Iterable<User> community : result) {
            System.out.print("Members: [ ");
            for (User u : community) {
                System.out.print(u.getFirstName() + " " + u.getLastName() + " (ID: " + u.getId() + ") ");
            }
            System.out.println("]");
        }
    }
}