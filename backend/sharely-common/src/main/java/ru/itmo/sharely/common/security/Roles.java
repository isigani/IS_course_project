package ru.itmo.sharely.common.security;

public final class Roles {

    public static final String CLIENT = "CLIENT";
    public static final String EMPLOYEE = "EMPLOYEE";
    public static final String TECHNICIAN = "TECHNICIAN";
    public static final String MANAGER = "MANAGER";
    public static final String ADMIN = "ADMIN";
    public static final String SERVICE = "SERVICE";

    public static final String[] STAFF = {EMPLOYEE, TECHNICIAN, MANAGER, ADMIN};

    public static final String[] MANAGEMENT = {MANAGER, ADMIN};

    private Roles() {
    }
}
