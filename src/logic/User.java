package logic;

public class User {
    private int id;
    private String name;
    private String username;
    private String role;
    private String state;

    public User(int id, String name, String username, String role, String state) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.role = role;
        this.state = state;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getState() { return state; }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", state='" + state + '\'' +
                '}';
    }
}