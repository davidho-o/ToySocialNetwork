package repository;

import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.Validator;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class RepositoryFactory {
    private static RepositoryFactory instance = null;
    private final Properties properties = new Properties();

    public RepositoryFactory() {
        try(InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")){
            if(input == null) throw new RepositoryException("config.properties");
            properties.load(input);
        }catch (IOException e){
            e.printStackTrace();
        }
    }

    public static RepositoryFactory getInstance() {
        if (instance == null) {
            instance = new RepositoryFactory();
        }
        return instance;
    }

    private RepositoryType getRepositoryType(){
        String repoTypeStr = properties.getProperty("repository.type");

        if(repoTypeStr==null) throw new RepositoryException("Repository type not found!");

        try {
            return RepositoryType.valueOf(repoTypeStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RepositoryException("Type of repository unknown: " + repoTypeStr);
        }
    }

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
