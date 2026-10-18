package repository;

import domain.Entity;
import domain.validators.Validator;

import java.io.*;
import java.util.Arrays;
import java.util.List;

public abstract class AbstractFileRepository <ID, E extends Entity<ID>> extends InMemoryRepository<ID, E>{

    private final String fileName;
    public AbstractFileRepository(Validator<E> validator, String fileName) {
        super(validator);
        this.fileName = fileName;
    }

    public abstract E extractEntity(List<String> attributes);
    public abstract String createEntityAsString(E entity);

    private void loadData() throws FileNotFoundException {
        try(BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    List<String> attributes = Arrays.asList(line.split(";"));
                    E entity = extractEntity(attributes);
                    super.save(entity);
                }
            }
        } catch(FileNotFoundException _) {
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected void writeToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (E entity : findAll()) {
                bw.write(createEntityAsString(entity));
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public E save(E entity) {
        E result = super.save(entity);
        if (result == null) { // daca s a salvat cu succes
            writeToFile();
        }
        return result;
    }

    @Override
    public E delete(ID id) {
        E result = super.delete(id);
        if (result != null) { // daca entitatea a fost stearsa cu succes
            writeToFile();
        }
        return result;
    }

    @Override
    public E update(E entity) {
        E result = super.update(entity);
        if (result == null) { // daca s a modificat cu succes
            writeToFile();
        }
        return result;
    }
}

