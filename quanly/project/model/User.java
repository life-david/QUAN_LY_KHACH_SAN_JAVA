package project.model;

public class User {
    private int id;
    private String username;
    private String password;
    private String type;      // "customer" or "admin"
    private String fullName;
    private String email;
    private String phone;

    public User(int id, String username, String password, String type, String fullName, String email, String phone) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.type = type;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}