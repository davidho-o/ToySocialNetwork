package repository;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Factory class implementing the Singleton pattern for creating repositories
 * (for both Users and Friendships) based on configuration settings loaded from a properties file.
 */
public class RepositoryFactory {
    private static RepositoryFactory instance = null;
    private final Properties properties = new Properties();

    /**
     * Instantiates a new Repository factory and loads the configuration properties
     * from the "config.properties" resource file.
     *
     * @throws RepositoryException if the "config.properties" file cannot be found
     */
    public RepositoryFactory() {
        try(InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")){
            if(input == null) throw new RepositoryException("config.properties");
            properties.load(input);
        }catch (IOException e){
            e.printStackTrace();
        }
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
     * Creates and returns a user repository instance depending on the configured repository type
     * (MEMORY, FILE, or DATABASE).
     *
     * @param validator the validator to be used by the user repository
     * @return a {@link Repository} of type {@link User} with {@link Long} identifier
     * @throws RepositoryException if the repository type is unknown, or if required configuration properties are missing
     */
    public Repository<Long, User> createUserRepository(Validator<User> validator){
        RepositoryType type = getRepositoryType();

        switch(type){
            case MEMORY -> {
                return new InMemoryRepository<>(validator);
            }
            case FILE -> {
                String userFile = properties.getProperty("repository.file.users");
                if(userFile==null) throw new RepositoryException("Property repository.file.users is missing!");

                return new UserFileRepository(validator, userFile);
            }
            case DATABASE ->{
                String url = properties.getProperty("db.url");
                String user = properties.getProperty("db.user");
                String password = properties.getProperty("db.password");
                return new UserDBRepository(validator, url, user, password);
            }
            default -> throw new RepositoryException("Type of repository unknown: " + type);
        }
    }

    /**
     * Creates and returns a friendship repository instance depending on the configured repository type
     * (MEMORY, FILE, or DATABASE).
     *
     * @param validator the validator to be used by the friendship repository
     * @return a {@link Repository} of type {@link Friendship} with a {@link Tuple} of {@link Long} identifiers
     * @throws RepositoryException if the repository type is unknown, or if required configuration properties are missing
     */
    public Repository<Tuple<Long,Long>, Friendship> createFriendshipRepository(Validator<Friendship> validator){
        RepositoryType type = getRepositoryType();

        switch(type){
            case MEMORY -> {
                return new InMemoryRepository<>(validator);
            }
            case FILE -> {
                String friendshipFile = properties.getProperty("repository.file.friendships");
                if(friendshipFile==null) throw new RepositoryException("Property repository.file.friendships is missing!");

                return new FriendshipFileRepository(validator, friendshipFile);
            }
            case DATABASE ->{
                String url = properties.getProperty("db.url");
                String user = properties.getProperty("db.user");
                String password = properties.getProperty("db.password");
                return new FriendshipDBRepository(validator, url, user, password);
            }
            default -> throw new RepositoryException("Type of repository unknown: " + type);
        }
    }
}