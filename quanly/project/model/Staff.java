package project.model;


public class Staff {
    public int id;
    public String name;
    public int year;
    public String phone;
    public String email;
    public String position;

    public Staff(int id, String name, int year, String phone, String email, String position) {
        this.id = id;
        this.name = name;
        this.year = year;
        this.phone = phone;
        this.email = email;
        this.position = position;
    }
    
}