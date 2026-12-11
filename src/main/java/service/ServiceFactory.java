package service;

import domain.FriendRequest;
import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.*;
import repository.Repository;
import repository.RepositoryFactory;

/**
 * Factory class implementing the Singleton pattern that builds the services of the application.
 * The repositories are created through {@link RepositoryFactory}, so the type of storage
 * (memory, file or database) is chosen only by the configuration file.
 * Every caller receives the same service objects, so the observers registered on a service
 * are notified no matter which window changed the data.
 */
public class ServiceFactory {
    private static ServiceFactory instance = null;

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final FriendRequestService requestService;
    private final ReportService reportService;
    private final int pageSize;

    /**
     * Builds the validators, the repositories and the services, and reads the page size
     * from the configuration file. Called only once, by {@link #getInstance()}.
     *
     * @throws repository.RepositoryException if the configuration file is missing or contains invalid values
     */
    private ServiceFactory() {
        RepositoryFactory factory = RepositoryFactory.getInstance();

        Validator<User> nameLengthRule = user -> {
            if (user.getFirstName().length() < 2 || user.getLastName().length() < 2) {
                throw new ValidationException("First and last names must have at least 2 characters!");
            }
        };
        Validator<User> userValidator = new UserValidator().andThen(nameLengthRule);

        Repository<Long, User> userRepo = factory.createUserRepository(userValidator);
        Repository<Tuple<Long, Long>, Friendship> friendshipRepo =
                factory.createFriendshipRepository(new FriendshipValidator());

        Repository<Long, FriendRequest> requestRepo = factory.createFriendRequestRepository(new FriendRequestValidator());

        userService = new UserService(userRepo, friendshipRepo);
        friendshipService = new FriendshipService(userRepo, friendshipRepo);
        requestService = new FriendRequestService(requestRepo, userRepo, friendshipRepo);
        reportService = new ReportService(userRepo, friendshipRepo, requestRepo);
        pageSize = factory.getPageSize();
    }

    /**
     * Retrieves the single instance of the {@link ServiceFactory} (Singleton pattern),
     * creating it the first time the method is called.
     *
     * @return the singleton instance of {@link ServiceFactory}
     * @throws repository.RepositoryException if the services cannot be built because of the configuration file
     */
    public static ServiceFactory getInstance() {
        if (instance == null) {
            instance = new ServiceFactory();
        }
        return instance;
    }

    /**
     * Returns the service that manages the users.
     *
     * @return the single {@link UserService} of the application
     */
    public UserService getUserService() {
        return userService;
    }

    /**
     * Returns the service that manages the friendships.
     *
     * @return the single {@link FriendshipService} of the application
     */
    public FriendshipService getFriendshipService() {
        return friendshipService;
    }

    /**
     * Returns the service that manages the friend requests.
     *
     * @return the single {@link FriendRequestService} of the application
     */
    public FriendRequestService getFriendRequestService() {
        return requestService;
    }

    /**
     * Returns the service that computes the reports.
     *
     * @return the single {@link ReportService} of the application
     */
    public ReportService getReportService() {
        return reportService;
    }

    /**
     * Returns the number of elements shown on a page, read from the "page.size" configuration property.
     *
     * @return the page size, always greater than 0
     */
    public int getPageSize() {
        return pageSize;
    }
}
