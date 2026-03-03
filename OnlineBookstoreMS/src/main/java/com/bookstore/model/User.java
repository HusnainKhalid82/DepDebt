package com.bookstore.model;

import java.util.Date;

/**
 * Represents a registered user/customer of the bookstore.
 */
public class User {

    private int userId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String role;        // "CUSTOMER", "ADMIN"
    private boolean active;
    private Date registeredOn;

    public User() {}

    public User(int userId, String name, String email, String phone,
                String address, String role) {
        this.userId       = userId;
        this.name         = name;
        this.email        = email;
        this.phone        = phone;
        this.address      = address;
        this.role         = role;
        this.active       = true;
        this.registeredOn = new Date();
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    public int getUserId()             { return userId; }
    public void setUserId(int id)      { this.userId = id; }

    public String getName()            { return name; }
    public void setName(String name)   { this.name = name; }

    public String getEmail()           { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone()           { return phone; }
    public void setPhone(String p)     { this.phone = p; }

    public String getAddress()         { return address; }
    public void setAddress(String a)   { this.address = a; }

    public String getRole()            { return role; }
    public void setRole(String role)   { this.role = role; }

    public boolean isActive()          { return active; }
    public void setActive(boolean a)   { this.active = a; }

    public Date getRegisteredOn()      { return registeredOn; }
    public void setRegisteredOn(Date d){ this.registeredOn = d; }

    @Override
    public String toString() {
        return "User{userId=" + userId + ", name='" + name +
               "', email='" + email + "', role='" + role + "'}";
    }
}
