package model;

public class User {
  private final String name, location, phone;

  public User(String name, String location, String phone) {
    this.name = name;
    this.location = location;
    this.phone = phone;
  }

  public String getName() {
    return name;
  }

  public String getLocation() {
    return location;
  }

  public String getPhone() {
    return phone;
  }
}
