package com.example.javaconfig.model;

// A plain Java class: NO @Component, NO @Service. Spring only knows it
// because CollegeConfig registers it with @Bean.
public class College {

    private final String name;
    private final String city;
    private final String code;

    public College(String name, String city, String code) {
        this.name = name;
        this.city = city;
        this.code = code;
        System.out.println(">>> College bean created: " + name);
    }

    public String getName() { return name; }
    public String getCity() { return city; }
    public String getCode() { return code; }
}
