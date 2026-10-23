package ui;

import domain.Friendship;
import domain.User;
import domain.validators.ValidationException;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;

import java.util.Scanner;

public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final CommunityService communityService;
    private final Scanner scanner;

    public ConsoleUI(UserService userService, FriendshipService friendshipService, CommunityService communityService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
        this.scanner = new Scanner(System.in);
    }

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

    private void uiPrintAllUsers() {
        System.out.println("\n--- Users List ---");
        Iterable<User> users = userService.getAllUsers();
        boolean empty = true;
        for (User u : users) {
            empty = false;
            System.out.println("ID: " + u.getId() + " | " + u.getFirstName() + " " + u.getLastName() +
                    " | Friends count: " + u.getFriends().size());
        }
        if (empty) {
            System.out.println("No users registered.");
        }
    }

    /* FRIENDSHIPS */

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

    private void uiPrintAllFriendships() {
        System.out.println("\n--- Friendships List ---");
        Iterable<Friendship> friendships = friendshipService.getAllFriendships();
        boolean empty = true;
        for (Friendship f : friendships) {
            empty = false;
            System.out.println("ID: " + f.getId() + " | Friendship between ID " + f.getIdUser1() +
                    " and ID " + f.getIdUser2() +
                    " [Created at: " + f.getDate() + "]");
        }
        if (empty) {
            System.out.println("No friendships registered.");
        }
    }

    /* COMMUNITIES */

    private void uiNumberOfCommunities() {
        int count = communityService.numberOfCommunities();
        System.out.println("\nTotal number of communities: " + count);
    }

    private void uiMostSocialCommunity() {
        System.out.println("\nMost sociable community/ies:");
        Iterable<Iterable<User>> result = communityService.getMostSocialCommunity();

        for (Iterable<User> community : result) {
            System.out.print("Members: [ ");
            for (User u : community) {
                System.out.print(u.getFirstName() + " " + u.getLastName() + " (ID: " + u.getId() + ") ");
            }
            System.out.println("]");
        }
    }
}