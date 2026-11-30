package repository;

import domain.Entity;
import domain.validators.Validator;
import domain.validators.ValidationException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Abstract base class for a file-backed repository.
 * Extends InMemoryRepository to store entities in memory while synchronizing them with a text file.
 *
 * @param <ID> the type of the entity's unique identifier
 * @param <E>  the type of the entity, extending {@code Entity<ID>}
 */
public abstract class AbstractFileRepository <ID, E extends Entity<ID>> extends InMemoryRepository<ID, E>{

    private final String fileName;

    /**
     * Constructs an AbstractFileRepository and loads existing data from the specified file.
     *
     * @param validator the validator used to validate entities
     * @param fileName  the path to the text file used for storage
     */
    public AbstractFileRepository(Validator<E> validator, String fileName) {
        this(validator, fileName, null);
    }

    /**
     * Constructs an AbstractFileRepository with an id generator and loads existing data from the specified file.
     *
     * @param validator   the validator used to validate entities
     * @param fileName    the path to the text file used for storage
     * @param idGenerator the function that gives a new id, knowing the ids already used,
     *                    or null if the entities must come with their own id
     */
    public AbstractFileRepository(Validator<E> validator, String fileName, Function<Set<ID>, ID> idGenerator) {
        super(validator, idGenerator);
        this.fileName = fileName;
        loadData();
    }

    /**
     * Extracts an entity from a list of string attributes.
     * Must be implemented by concrete subclasses.
     *
     * @param attributes a list of strings representing the entity's fields
     * @return the constructed entity of type E
     */
    public abstract E extractEntity(List<String> attributes);

    /**
     * Creates a string representation of the given entity to be written to the file.
     * Must be implemented by concrete subclasses.
     *
     * @param entity the entity to be converted into a string
     * @return the formatted string representation of the entity
     */
    public abstract String createEntityAsString(E entity);

    /**
     * Reads all lines from the file using Java NIO Files.lines and populates the memory repository
     */
    private void loadData() {
        Path path = Path.of(fileName);

        //it will be created at the first save
        if(!Files.exists(path)) return;

        try(Stream<String> lines = Files.lines(path)){
            lines.filter(line->!line.trim().isEmpty())
                    .forEach(line->{
                        try{
                            List<String> attributes = Arrays.asList(line.split(";",-1));
                            E entity = extractEntity(attributes);
                            super.save(entity);
                        }catch(NumberFormatException | IndexOutOfBoundsException | ValidationException |
                               DateTimeParseException e){
                            System.err.println("Warning [" + fileName + "]: " + e.getMessage() + " -> Line was ignored.");
                        }
                    });
        } catch (IOException e) {
            throw new RepositoryException("Error reading the file: " + fileName, e);
        }
    }

    protected void writeToFile() {
        try {
            List<String> lines = StreamSupport.stream(findAll().spliterator(),false)
                    .map(this::createEntityAsString)
                    .collect(Collectors.toList());

            Files.write(Path.of(fileName),lines);
        } catch (IOException e) {
            throw new RepositoryException("Error writing into the filename: " + fileName, e);
        }
    }

    /**
     * Saves the entity in the repository and synchronizes the file.
     *
     * @param entity the entity to be saved, must not be null
     * @return Optional.empty if the entity was successfully saved,
     *      otherwise returns an Optional containing the existing entity
     * @throws IllegalArgumentException if the entity is null
     * @throws ValidationException      if the entity is invalid
     */
    @Override
    public Optional<E> save(E entity) {
        Optional<E> result = super.save(entity);
        if (result.isEmpty()) {
            writeToFile();
        }
        return result;
    }

    /**
     * Deletes the entity with the specified ID and synchronizes the file.
     *
     * @param id the ID of the entity to be deleted, must not be null
     * @return an Optional containing the deleted entity,
     *          or Optional.empty() if it did not exist
     * @throws IllegalArgumentException if the ID is null
     */
    @Override
    public Optional<E> delete(ID id) {
        Optional<E> result = super.delete(id);
        if (result.isPresent()) {
            writeToFile();
        }
        return result;
    }

    /**
     * Updates the specified entity in the repository and synchronizes the file.
     *
     * @param entity the entity to be updated, must not be null
     * @return Optional.empty() if the entity was successfully updated,
     *          otherwise returns an Optional containing the entity
     * @throws IllegalArgumentException if the entity is null
     * @throws ValidationException      if the entity is invalid
     */
    @Override
    public Optional<E> update(E entity) {
        Optional<E> result = super.update(entity);
        if (result.isEmpty()) {
            writeToFile();
        }
        return result;
    }
}