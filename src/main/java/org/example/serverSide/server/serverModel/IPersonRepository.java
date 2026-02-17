package org.example.serverSide.server.serverModel;

import java.util.List;

public interface IPersonRepository {
    boolean addPerson(Person person);
    boolean deletePerson(int id);
    Person searchPersonByID(int id);
    List<Person> personList();
}