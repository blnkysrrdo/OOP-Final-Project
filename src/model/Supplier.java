package model;

public class Supplier {

    private final String id;
    private String name;
    private String contact;
    private boolean active;

    public Supplier(String id, String name, String contact, boolean active) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public boolean isActive() {
        return active;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return id + " - " + name;
    }
}
