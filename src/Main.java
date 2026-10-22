import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import repository.FriendshipFileRepository;
import repository.Repository;
import repository.UserFileRepository;
import service.SocialNetworkService;
import ui.ConsoleUI;

public class Main {
    public static void main(String[] args) {
        String fileNameUsers = "users.txt";
        String fileNameFriendships = "friendships.txt";

        Repository<Long, User> userRepo = new UserFileRepository(new UserValidator(), fileNameUsers);
        Repository<Tuple<Long, Long>, Friendship> friendshipRepo = new FriendshipFileRepository(new FriendshipValidator(), fileNameFriendships);

        SocialNetworkService service = new SocialNetworkService(userRepo, friendshipRepo);
        ConsoleUI ui = new ConsoleUI(service);
        ui.run();
    }
}