package org.example.serverSide.server.serverModel.repositories;

import org.example.serverSide.server.adapters.PersonAdapter;
import org.example.serverSide.server.serverModel.IPersonRepository;
import org.example.serverSide.server.serverModel.Person;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonRepository extends Repository implements IPersonRepository {

    private final PersonAdapter personAdapter;

    public PersonRepository(Connection conn) {
        super(conn);
        this.personAdapter = new PersonAdapter();
    }

    @Override
    public boolean addPerson(Person person) {
        String sql = "INSERT INTO person (name, email) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, person.getName());
            stmt.setString(2, person.getEmail());

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                int generatedId = keys.getInt(1);
                person.setId(generatedId);
                return true;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    @Override
    public boolean deletePerson(int id) {
        String sql = "DELETE FROM person WHERE person_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Person searchPersonByID(int id) {
        String sql = "SELECT person_id, name, email FROM person WHERE person_id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return personAdapter.adapt(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return null;
    }

    @Override
    public List<Person> personList() {
        List<Person> persons = new ArrayList<>();
        String sql = "SELECT person_id, name, email FROM person";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                persons.add(personAdapter.adapt(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return persons;
    }
}