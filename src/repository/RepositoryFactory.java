package repository;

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
}
