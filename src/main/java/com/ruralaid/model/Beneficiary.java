package com.ruralaid.model;

public class Beneficiary extends User {
    public Beneficiary() {
        super();
        setRole(UserRole.BENEFICIARY);
    }

    public Beneficiary(long id, String name, String email, String phone) {
        super(id, name, email, phone, UserRole.BENEFICIARY);
    }
}
