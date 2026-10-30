package repository;

import domain.Entity;
import domain.validators.Validator;
import domain.validators.ValidationException;

import java.io.*;
import java.util.Arrays;
import java.util.List;

/**
 * Abstract base class for a file-backed repository.
 * Extends InMemoryRepository to store entities in memory while synchronizing them with a text file.
 *
 * @param <ID> the type of the entity's unique identifier
 * @param <E>  the type of the entity, extending Entity<ID>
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
        super(validator);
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

    private void loadData() {
        try(BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (!line.trim().isEmpty()) {
                    try {
                        List<String> attributes = Arrays.asList(line.split(";", -1));
                        E entity = extractEntity(attributes);
                        super.save(entity);
                    } catch (NumberFormatException | IndexOutOfBoundsException | ValidationException | java.time.format.DateTimeParseException e) {
                        System.err.println("Warning [Line " + lineNumber + " from " + fileName +"]: " + e.getMessage() + " -> Line was ignored.");
                    }
                }
            }
        } catch(FileNotFoundException ignored) {
        } catch (IOException e) {
            throw new RepositoryException("Error reading the filename: " + fileName, e);
        }
    }

    protected void writeToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (E entity : findAll()) {
                bw.write(createEntityAsString(entity));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RepositoryException("Error writing into the filename: " + fileName, e);
        }
    }

    /**
     * Saves the entity in the repository and synchronizes the file.
     *
     * @param entity the entity to be saved, must not be null
     * @return null if the entity was successfully saved, otherwise returns the existing entity
     * @throws IllegalArgumentException if the entity is null
     * @throws ValidationException      if the entity is invalid
     */
    @Override
    public E save(E entity) {
        E result = super.save(entity);
        if (result == null) {
            writeToFile();
        }
        return result;
    }

    /**
     * Deletes the entity with the specified ID and synchronizes the file.
     *
     * @param id the ID of the entity to be deleted, must not be null
     * @return the deleted entity, or null if it did not exist
     * @throws IllegalArgumentException if the ID is null
     */
    @Override
    public E delete(ID id) {
        E result = super.delete(id);
        if (result != null) {
            writeToFile();
        }
        return result;
    }

    /**
     * Updates the specified entity in the repository and synchronizes the file.
     *
     * @param entity the entity to be updated, must not be null
     * @return null if the entity was successfully updated, otherwise returns the entity
     * @throws IllegalArgumentException if the entity is null
     * @throws ValidationException      if the entity is invalid
     */
    @Override
    public E update(E entity) {
        E result = super.update(entity);
        if (result == null) {
            writeToFile();
        }
        return result;
    }
}