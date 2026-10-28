import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import repository.Repository;
import repository.RepositoryFactory;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        RepositoryFactory factory = RepositoryFactory.getInstance();

        Repository<Long, User> userRepo =
                factory.createUserRepository(new UserValidator());

        Repository<Tuple<Long, Long>, Friendship> friendshipRepo =
                factory.createFriendshipRepository(new FriendshipValidator());

        UserService userService = new UserService(userRepo, friendshipRepo);
        FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);
        CommunityService communityService = new CommunityService(userRepo, friendshipRepo);

        ConsoleUI ui = new ConsoleUI(userService, friendshipService, communityService);
        ui.run();
    }
}