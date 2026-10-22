package repository;

import domain.Entity;
import domain.Friendship;
import domain.Tuple;
import domain.validators.Validator;

import java.time.LocalDateTime;
import java.util.List;

public class FriendshipFileRepository extends AbstractFileRepository<Long, Friendship>{
    public FriendshipFileRepository(Validator<Friendship> validator, String fileName) {
        super(validator, fileName);
    }

    @Override
    public Friendship extractEntity(List<String> attributes) {
        Long id = Long.parseLong(attributes.get(0).trim());
        Long id1 = Long.parseLong(attributes.get(1));
        Long id2 = Long.parseLong(attributes.get(2));
        LocalDateTime date = LocalDateTime.parse(attributes.get(3));
        return new Friendship(id,id1, id2,date);
    }

    @Override
    public String createEntityAsString(Friendship entity) {
        return entity.getId() + ";" +
                entity.getIdUser1()+ ";" +
                entity.getIdUser2() + ";" +
                entity.getDate().toString();
    }
}
