package main.java.com.library;

public class Member {
    private int id;
    private String name;
    private String phone;

    public Member(int id, String name) {
        this(id, name, "");
    }

    public Member(int id, String name, String phone) {
        this.id = id;
        this.name = name == null ? "" : name;
        this.phone = phone == null ? "" : phone;
    }

    // copy constructor
    public Member(Member other) {
        this(other.id, other.name, other.phone);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return id + " - " + name + (phone.isEmpty() ? "" : " (" + phone + ")");
    }
}
