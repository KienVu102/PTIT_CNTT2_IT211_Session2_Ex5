package com.example.session2_ex5.model;

public class Treasure {
    private Long id;
    private String name;
    private String power;

    public Treasure() {}

    public Treasure(Long id, String name, String power) {
        this.id = id;
        this.name = name;
        this.power = power;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPower() { return power; }
    public void setPower(String power) { this.power = power; }
}