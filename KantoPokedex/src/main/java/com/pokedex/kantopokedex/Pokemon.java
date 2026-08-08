package com.pokedex.kantopokedex;

public class Pokemon {

    protected String name;
    protected int id;

    public Pokemon(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name;
    }
}