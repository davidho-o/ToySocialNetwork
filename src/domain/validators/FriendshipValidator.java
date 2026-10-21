package domain.validators;

import domain.Friendship;
import domain.Tuple;

public class FriendshipValidator implements Validator<Friendship>{
    @Override
    public void validate(Friendship entity) throws ValidationException {
        String message = "";

        if(entity==null) message += "Friendship cannot be null!\n";

        if(entity!=null && entity.getId() == null) message+="Friendship's ID cannot be null!\n";
        else if (entity!=null){
            Long id1 = entity.getId().getLeft();
            Long id2 = entity.getId().getRight();

            if(id1 == null || id2 == null) message+="Users ID cannot be null!\n";
            else{
                if(id1<0 || id2<0) message+="Users ID cannot be negative numbers!\n";
                if(id1.equals(id2)) message+="A user cannot be friends with themselves!\n";
            }

        }

        if(!message.isEmpty()) throw new ValidationException(message);

    }
}
