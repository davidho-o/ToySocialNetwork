package repository;

import domain.*;
import domain.validators.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Function;

/**
 * Factory class implementing the Singleton pattern for creating repositories
 * (for Users, Friendships and Friend requests) based on configuration settings loaded from a properties file.
 * Refactored for Lab 4 using functional interfaces (Function / Supplier) to eliminate switch statements.
 */
public class RepositoryFactory {
    private static RepositoryFactory instance = null;
    private final Properties properties = new Properties();

    // repository type + their creating functions
    private final Map<RepositoryType, Function<Validator<User>, Repository<Long, User>>> userRepoCreators;
    private final Map<RepositoryType, Function<Validator<Friendship>, Repository<Tuple<Long, Long>, Friendship>>> friendshipRepoCreators;
    private final Map<RepositoryType, Function<Validator<FriendRequest>, Repository<Long, FriendRequest>>> requestRepoCreators;
    private final Map<RepositoryType, Function<Validator<Message>, MessageRepository>> messageRepoCreators;

    /**
     * Instantiates a new Repository factory and loads the configuration properties
     * from the "config.properties" resource file.
     *
     * @throws RepositoryException if the "config.properties" file cannot be found
     */
    private RepositoryFactory() {
        try(InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")){
            if(input == null) throw new RepositoryException("File config.properties wasn't found!");
            properties.load(input);
        }catch (IOException e){
            throw new RepositoryException("Error at reading config file: ", e);
        }

        userRepoCreators = new EnumMap<>(RepositoryType.class);
        userRepoCreators.put(RepositoryType.MEMORY, validator -> new InMemoryRepository<>(validator, InMemoryRepository::nextLongId));
        userRepoCreators.put(RepositoryType.FILE, validator -> {
            String userFile = properties.getProperty("repository.file.users");
            if (userFile == null) throw new RepositoryException("repository.file.users is missing!");
            return new UserFileRepository(validator, userFile);
        });
        userRepoCreators.put(RepositoryType.DATABASE, validator -> new UserDBRepository(validator,
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")));

        friendshipRepoCreators = new EnumMap<>(RepositoryType.class);
        friendshipRepoCreators.put(RepositoryType.MEMORY,InMemoryRepository::new);
        friendshipRepoCreators.put(RepositoryType.FILE, validator -> {
            String friendshipFile = properties.getProperty("repository.file.friendships");
            if (friendshipFile == null) throw new RepositoryException("repository.file.friendships is missing!");
            return new FriendshipFileRepository(validator, friendshipFile);
        });
        friendshipRepoCreators.put(RepositoryType.DATABASE, validator -> new FriendshipDBRepository(validator,
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")));

        requestRepoCreators = new EnumMap<>(RepositoryType.class);
        requestRepoCreators.put(RepositoryType.MEMORY, validator -> new InMemoryRepository<>(validator, InMemoryRepository::nextLongId));
        requestRepoCreators.put(RepositoryType.DATABASE, validator -> new FriendRequestDBRepository(validator,
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")));

        messageRepoCreators = new EnumMap<>(RepositoryType.class);
        messageRepoCreators.put(RepositoryType.DATABASE, validator -> new MessageDBRepository(validator,
                properties.getProperty("db.url"),
                properties.getProperty("db.user"),
                properties.getProperty("db.password")));

    }

    /**
     * Retrieves the single instance of the {@link RepositoryFactory} (Singleton pattern).
     *
     * @return the singleton instance of {@link RepositoryFactory}
     */
    public static RepositoryFactory getInstance() {
        if (instance == null) {
            instance = new RepositoryFactory();
        }
        return instance;
    }

    /**
     * Retrieves and parses the repository type specified in the configuration properties.
     *
     * @return the corresponding {@link RepositoryType} enum value
     * @throws RepositoryException if the "repository.type" property is missing or if the type is unknown
     */
    private RepositoryType getRepositoryType(){
        String repoTypeStr = properties.getProperty("repository.type");

        if(repoTypeStr==null) throw new RepositoryException("Repository type not found!");

        try {
            return RepositoryType.valueOf(repoTypeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RepositoryException("Type of repository unknown: " + repoTypeStr);
        }
    }

    /**
     * Retrieves the number of elements shown on a page, from the "page.size" configuration property.
     *
     * @return the page size, always greater than 0
     * @throws RepositoryException if the "page.size" property is missing, is not a number or is not positive
     */
    public int getPageSize() {
        String pageSizeStr = properties.getProperty("page.size");

        if (pageSizeStr == null) throw new RepositoryException("page.size is missing!");

        try {
            int pageSize = Integer.parseInt(pageSizeStr.trim());
            if (pageSize <= 0) throw new RepositoryException("page.size must be greater than 0: " + pageSizeStr);
            return pageSize;
        } catch (NumberFormatException e) {
            throw new RepositoryException("page.size is not a valid number: " + pageSizeStr);
        }
    }

    /**
     * Creates and returns a user repository instance depending on the configured repository type
     * (MEMORY, FILE, or DATABASE).
     *
     * @param validator the validator to be used by the user repository
     * @return a {@link Repository} of type {@link User} with {@link Long} identifier
     * @throws RepositoryException if there isn't any implementation mapped for the parsed type,
     *                             or if required configuration properties are missing
     */
    public Repository<Long, User> createUserRepository(Validator<User> validator) {
        RepositoryType type = getRepositoryType();
        Function<Validator<User>, Repository<Long, User>> creator = userRepoCreators.get(type);

        if (creator == null) {
            throw new RepositoryException("There isn't any implementation for: " + type);
        }
        // apply() is calling the lambda saved in map
        return creator.apply(validator);
    }

    /**
     * Creates and returns a friendship repository instance depending on the configured repository type
     * (MEMORY, FILE, or DATABASE).
     *
     * @param validator the validator to be used by the friendship repository
     * @return a {@link Repository} of type {@link Friendship} with a {@link Tuple} of {@link Long} identifiers
     * @throws RepositoryException if there isn't any implementation mapped for the parsed type,
     *                             or if required configuration properties are missing
     */
    public Repository<Tuple<Long, Long>, Friendship> createFriendshipRepository(Validator<Friendship> validator) {
        RepositoryType type = getRepositoryType();
        Function<Validator<Friendship>, Repository<Tuple<Long, Long>, Friendship>> creator = friendshipRepoCreators.get(type);

        if (creator == null) {
            throw new RepositoryException("There isn't any implementation for: " + type);
        }
        return creator.apply(validator);
    }

    /**
     * Creates and returns a friend request repository depending on the configured repository type.
     * Only MEMORY and DATABASE have an implementation; friend requests are not stored in files.
     *
     * @param validator the validator to be used by the friend request repository
     * @return a {@link Repository} of {@link FriendRequest} entities with {@link Long} identifiers
     * @throws RepositoryException if there isn't any implementation mapped for the configured type
     */
    public Repository<Long,FriendRequest> createFriendRequestRepository(Validator<FriendRequest> validator){
        RepositoryType type = getRepositoryType();

        Function<Validator<FriendRequest>,Repository<Long,FriendRequest>> creator = requestRepoCreators.get(type);

        if (creator == null) {
            throw new RepositoryException("There isn't any implementation for: " + type);
        }

        return creator.apply(validator);
    }

    /**
     * Creates the message repository for the type set in the configuration file.
     * Only the DATABASE type is available for messages.
     *
     * @param validator the validator used by the repository before a message is saved
     * @return the message repository, which can also load the conversation between two users
     * @throws RepositoryException if the type is missing or unknown, or there is no message repository for it
     */
    public MessageRepository createMessageRepository(Validator<Message> validator) {
        RepositoryType type = getRepositoryType();
        Function<Validator<Message>, MessageRepository> creator = messageRepoCreators.get(type);

        if (creator == null) {
            throw new RepositoryException("There isn't any implementation for: " + type);
        }
        return creator.apply(validator);
    }
}