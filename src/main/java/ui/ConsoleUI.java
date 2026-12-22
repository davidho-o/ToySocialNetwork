package ui;

import domain.Friendship;
import domain.User;
import domain.validators.ValidationException;
import repository.RepositoryException;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import utils.paging.Page;

import java.util.Scanner;
import java.util.function.IntFunction;

/**
 - User Interface class providing a command-line interface (Console UI)

 - for interacting with the application services (Users, Friendships, and Communities).

 */
public class ConsoleUI {
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final CommunityService communityService;
    private final Scanner scanner;
    private final int pageSize;

    /**
     * Instantiates a new Console UI with the required application services.
     *
     * @param userService       the service for managing users
     * @param friendshipService the service for managing friendships
     * @param communityService  the service for analyzing social communities
     * @param pageSize          the number of elements shown on a page, read from the configuration file
     */
    public ConsoleUI(UserService userService, FriendshipService friendshipService, CommunityService communityService, int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
        this.scanner = new Scanner(System.in);
        this.pageSize = pageSize;
    }

    /**
     * Runs the console application loop, displaying the menu and processing user choices.
     */
    public void run() {
        while (true) {
            printMenu();
            System.out.print("Option: ");
            String option = scanner.nextLine().trim();
            try{
                switch (option) {
                    case "1" -> uiAddUser();
                    case "2" -> uiRemoveUser();
                    case "3" -> uiAddFriendship();
                    case "4" -> uiRemoveFriendship();
                    case "5" -> uiPrintAllUsers();
                    case "6" -> uiPrintAllFriendships();
                    case "7" -> uiNumberOfCommunities();
                    case "8" -> uiMostSocialCommunity();
                    case "9" -> uiBrowseUsers();
                    case "10" -> uiBrowseFriends();
                    case "0" -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid input. Try again.");
                }
            }catch(RepositoryException e){
                System.out.println("Error: " + e.getMessage());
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
        System.out.println("9. Show Users (page by page)");
        System.out.println("10. Show friends of a user (page by page)");
        System.out.println("0. Exit");
        System.out.println("=======================================");
    }

    /* USERS */

    /**
     * Handles user input for adding a new user (names, username and password) and invokes the user service.
     */
    private void uiAddUser() {
        try {
            System.out.print("First name: ");
            String firstName = scanner.nextLine().trim();
            System.out.print("Last name: ");
            String lastName = scanner.nextLine().trim();

            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Password: ");
            String rawPassword = scanner.nextLine();

            User user = new User(null, firstName, lastName, username, null);
            userService.addUser(user, rawPassword);
            System.out.println("User added successfully! ID: " + user.getId());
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

        if (!users.iterator().hasNext()) {
            System.out.println("No users registered.");
        } else {
            users.forEach(u -> System.out.println("ID: " + u.getId() + " | " + u.getFirstName() + " " + u.getLastName()));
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

        if (!friendships.iterator().hasNext()) {
            System.out.println("No friendships registered.");
        } else {
            friendships.forEach(f -> System.out.println("Friendship between ID " + f.getId().getLeft() +
                    " and ID " + f.getId().getRight() +
                    " [Created at: " + f.getDate() + "]"));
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

        result.forEach(community -> {
            System.out.print("Members: [ ");
            community.forEach(u -> System.out.print(u.getFirstName() + " " + u.getLastName() + " (ID: " + u.getId() + ") "));
            System.out.println("]");
        });
    }

    /* PAGING */

    /**
     * Shows the users page by page, letting the user move to the next or previous page.
     */
    private void uiBrowseUsers() {
        try {
            browsePages("Users", "No users registered.",
                    pageNumber -> userService.getUsersOnPage(pageNumber, pageSize));
        } catch (UnsupportedOperationException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Reads a user ID and shows the friends of that user page by page,
     * letting the user move to the next or previous page.
     */
    private void uiBrowseFriends() {
        try {
            System.out.print("User ID: ");
            Long id = Long.parseLong(scanner.nextLine().trim());

            browsePages("Friends of user with ID " + id, "User with ID " + id + " has no friends.",
                    pageNumber -> friendshipService.getFriendsOnPage(id, pageNumber, pageSize));
        } catch (NumberFormatException e) {
            System.out.println("ID must be a valid number!");
        } catch (ValidationException | UnsupportedOperationException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Shows one page at a time and reads navigation commands (n - next, p - previous, q - quit)
     * until the user goes back to the menu. Every page is requested again from the service,
     * so the elements and the number of pages are always up to date.
     *
     * @param title        the title printed above every page
     * @param emptyMessage the message printed when there are no elements at all
     * @param pageLoader   loads the page with the given number (pages are numbered from 0)
     */
    private void browsePages(String title, String emptyMessage, IntFunction<Page<User>> pageLoader) {
        int pageNumber = 0;

        while (true) {
            Page<User> page = pageLoader.apply(pageNumber);
            int totalPages = numberOfPages(page.getTotalNumberOfElements());

            if (totalPages == 0) {
                System.out.println(emptyMessage);
                return;
            }
            if (pageNumber >= totalPages) {
                // elements were removed in the meantime, so this page no longer exists: go to the new last page
                pageNumber = totalPages - 1;
                continue;
            }

            System.out.println("\n--- " + title + " ---");
            page.getElementsOnPage().forEach(u ->
                    System.out.println("ID: " + u.getId() + " | " + u.getFirstName() + " " + u.getLastName()));
            System.out.println("Page " + (pageNumber + 1) + " of " + totalPages);

            System.out.print("n - next page, p - previous page, q - back to menu: ");
            String command = scanner.nextLine().trim().toLowerCase();

            switch (command) {
                case "n" -> {
                    if (pageNumber + 1 < totalPages) pageNumber++;
                    else System.out.println("This is the last page.");
                }
                case "p" -> {
                    if (pageNumber > 0) pageNumber--;
                    else System.out.println("This is the first page.");
                }
                case "q" -> {
                    return;
                }
                default -> System.out.println("Invalid command. Use n, p or q.");
            }
        }
    }

    /**
     * Computes how many pages are needed for the given number of elements, rounding up
     * (for example 7 elements with 3 on a page need 3 pages).
     *
     * @param totalNumberOfElements the total number of elements
     * @return the number of pages, 0 if there are no elements
     */
    private int numberOfPages(int totalNumberOfElements) {
        return (totalNumberOfElements + pageSize - 1) / pageSize;
    }
}