package com.pokedex.kantopokedex;

public class DetailedPokemon {

    private String name;
    private int id;
    private String type;
    private double height;
    private double weight;
    private String spriteUrl;
    private String description;

    public DetailedPokemon(String name, int id, String type, double height,
                           double weight, String spriteUrl, String description) {
        this.name = name;
        this.id = id;
        this.type = type;
        this.height = height;
        this.weight = weight;
        this.spriteUrl = spriteUrl;
        this.description = description;
    }

    public String getName() { return name; }
    public int getId() { return id; }
    public String getType() { return type; }
    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public String getSpriteUrl() { return spriteUrl; }
    public String getDescription() { return description; }

    @Override
    public String toString() {
        return name + " (#" + id + ")\n" +
                "Type: " + type + "\n" +
                "Height: " + height + " ft\n" +
                "Weight: " + weight + " lbs\n" +
                description;
    }
}