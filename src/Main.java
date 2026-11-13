import domain.Friendship;
import domain.Tuple;
import domain.User;
import domain.validators.FriendshipValidator;
import domain.validators.UserValidator;
import domain.validators.ValidationException;
import domain.validators.Validator;
import repository.Repository;
import repository.RepositoryFactory;
import repository.UsersCriterias;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;

void main() {
    RepositoryFactory factory = RepositoryFactory.getInstance();

    //for lab 4
    Validator<User> baseUserValidator = new UserValidator();
    Validator<User> nameLengthRule = user -> {
        if (user.getFirstName().length() < 2 || user.getLastName().length() < 2) {
            throw new ValidationException("First and last names must have at least 2 characters!");
        }
    };
    Validator<User> composedValidator = baseUserValidator.andThen(nameLengthRule);

    Repository<Long, User> userRepo =
            factory.createUserRepository(composedValidator);

    //for lab 4
    userRepo.findAll(UsersCriterias.firstNameStartsWith("A"))
            .forEach(System.out::println);

    //should show Popescu Ana, but not Popescu Ion
    userRepo.findAll(
            UsersCriterias.withLastName("Popescu")
                    .and(Predicate.not(UsersCriterias.firstNameStartsWith("I"))))
            .forEach(System.out::println);

    Repository<Tuple<Long, Long>, Friendship> friendshipRepo =
            factory.createFriendshipRepository(new FriendshipValidator());

    UserService userService = new UserService(userRepo, friendshipRepo);
    FriendshipService friendshipService = new FriendshipService(userRepo, friendshipRepo);
    CommunityService communityService = new CommunityService(userRepo, friendshipRepo);

    ConsoleUI ui = new ConsoleUI(userService, friendshipService, communityService);
    ui.run();
}