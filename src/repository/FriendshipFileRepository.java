package repository;

import domain.Friendship;
import domain.Tuple;
import domain.validators.Validator;

import java.time.LocalDateTime;
import java.util.List;

public class FriendshipFileRepository extends AbstractFileRepository<Tuple<Long,Long>, Friendship>{
    public FriendshipFileRepository(Validator<Friendship> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    public Friendship extractEntity(List<String> attributes) {
        Long id1 = Long.parseLong(attributes.get(0));
        Long id2 = Long.parseLong(attributes.get(1));
        LocalDateTime date = LocalDateTime.parse(attributes.get(2));
        return new Friendship(id1, id2,date);
    }

    @Override
    public String createEntityAsString(Friendship entity) {
        return entity.getId().getLeft() + ";" +
                entity.getId().getRight() + ";" +
                entity.getDate().toString();
    }
}
