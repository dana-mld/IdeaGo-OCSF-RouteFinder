package org.example.serverSide.server.serverModel;

public class Person implements java.io.Serializable{
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private String email;

    public Person()
    {

    }
    public Person(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }



    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }




    public int getId() {
        return id;
    }

}
