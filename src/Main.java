import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import repository.FriendshipFileRepository;
import repository.Repository;
import repository.UserFileRepository;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        String fileNameUsers = "data/users.txt";
        String fileNameFriendships = "data/friendships.txt";

        Repository<Long, User> userRepo =
                new UserFileRepository(new UserValidator(), fileNameUsers);
        Repository<Tuple<Long,Long>, Friendship> friendshipRepo =
                new FriendshipFileRepository(new FriendshipValidator(), fileNameFriendships);

        UserService userService = new UserService(userRepo, friendshipRepo);
        FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);
        CommunityService communityService = new CommunityService(userRepo, friendshipRepo);

        ConsoleUI ui = new ConsoleUI(userService, friendshipService, communityService);
        ui.run();
    }
}