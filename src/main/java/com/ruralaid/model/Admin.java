package com.ruralaid.model;

public class Admin extends User {
    public Admin() {
        super();
        setRole(UserRole.ADMIN);
    }

    public Admin(long id, String name, String email, String phone) {
        super(id, name, email, phone, UserRole.ADMIN);
    }
}
