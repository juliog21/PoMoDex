//AI generated code to get API working(understand it now)
package com.pokedex.kantopokedex;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class PokeAPIService {

    public DetailedPokemon fetchPokemon(String name) {
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + name.toLowerCase());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            JSONObject json = new JSONObject(response.toString());

            String rawName = json.getString("name");
            String pokeName = rawName.substring(0, 1).toUpperCase() + rawName.substring(1);
            int id = json.getInt("id");

            if (id > 151) return null;

            double heightFt = json.getInt("height") * 0.328084;
            double weightLbs = json.getInt("weight") * 0.220462;
            double height = Math.round(heightFt * 10.0) / 10.0;
            double weight = Math.round(weightLbs * 10.0) / 10.0;

            JSONArray typesArray = json.getJSONArray("types");
            StringBuilder typeBuilder = new StringBuilder();
            for (int i = 0; i < typesArray.length(); i++) {
                String rawType = typesArray.getJSONObject(i)
                        .getJSONObject("type")
                        .getString("name");
                String cap = rawType.substring(0, 1).toUpperCase() + rawType.substring(1);
                if (i > 0) typeBuilder.append("/");
                typeBuilder.append(cap);
            }

            String spriteUrl = json.getJSONObject("sprites").getString("front_default");
            String description = fetchDescription(id);

            return new DetailedPokemon(pokeName, id, typeBuilder.toString(),
                    height, weight, spriteUrl, description);

        } catch (Exception e) {
            System.out.println("API Error: " + e.getMessage());
            return null;
        }
    }

    private String fetchDescription(int id) {
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon-species/" + id);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            JSONObject json = new JSONObject(response.toString());
            JSONArray entries = json.getJSONArray("flavor_text_entries");

            for (int i = 0; i < entries.length(); i++) {
                JSONObject entry = entries.getJSONObject(i);
                if (entry.getJSONObject("language").getString("name").equals("en")) {
                    return entry.getString("flavor_text")
                            .replace("\n", " ")
                            .replace("\f", " ");
                }
            }

        } catch (Exception e) {
            System.out.println("Description Error: " + e.getMessage());
        }
        return "No description available.";
    }

    public List<String> fetchKantoPokemonNames() {
        List<String> names = new ArrayList<>();
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon?limit=151");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            JSONObject json = new JSONObject(response.toString());
            JSONArray results = json.getJSONArray("results");

            for (int i = 0; i < results.length(); i++) {
                String raw = results.getJSONObject(i).getString("name");
                names.add(raw.substring(0, 1).toUpperCase() + raw.substring(1));
            }

        } catch (Exception e) {
            System.out.println("API Error: " + e.getMessage());
        }
        return names;
    }


    // Name-based cry (Had to find mp3 file from different site)
    public String fetchPokemonSoundUrl(String name) {
        String formatted = name.toLowerCase();
//        Currently not working
//                .replace("♀", "f")
//                .replace("♂", "m")
//                .replace(".", "")
//                .replace("'", "")
//                .replace(" ", "");
//
        return "https://play.pokemonshowdown.com/audio/cries/"
                + formatted + ".mp3";
    }
}