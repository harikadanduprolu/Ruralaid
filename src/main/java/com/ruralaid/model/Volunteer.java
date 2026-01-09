package com.ruralaid.model;

public class Volunteer extends User {
    public Volunteer() {
        super();
        setRole(UserRole.VOLUNTEER);
    }

    public Volunteer(long id, String name, String email, String phone) {
        super(id, name, email, phone, UserRole.VOLUNTEER);
    }
}
