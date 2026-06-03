package Pokedex;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
public class PokemonService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Cache<String, Pokemon> cache;

    private static final String POKEAPI_URL = "https://pokeapi.co/api/v2/pokemon/";

    public PokemonService(Cache<String, Pokemon> cache) {
        this.cache = cache;
    }

    public Pokemon getPokemon(String name) {
        // Normalize input
        String normalized = name.trim().toLowerCase();

        // Check cache first
        Pokemon cached = cache.getIfPresent(normalized);
        if (cached != null) {
            return cached;
        }

        // Fetch from PokeAPI
        try {
            String url = POKEAPI_URL + normalized;
            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root == null) {
                throw new RuntimeException("Empty response from PokeAPI");
            }

            Pokemon pokemon = new Pokemon();
            pokemon.setName(root.get("name").asText());
            pokemon.setId(root.get("id").asInt());
            pokemon.setHeight(root.get("height").asInt());
            pokemon.setWeight(root.get("weight").asInt());
            pokemon.setBaseExperience(root.has("base_experience") ? root.get("base_experience").asInt(0) : 0);

            // Types – extract all type names
            JsonNode typesNode = root.get("types");
            String types = StreamSupport.stream(typesNode.spliterator(), false)
                    .map(t -> t.get("type").get("name").asText())
                    .collect(Collectors.joining(", "));
            pokemon.setTypes(types);

            // Abilities – extract all ability names
            JsonNode abilitiesNode = root.get("abilities");
            String abilities = StreamSupport.stream(abilitiesNode.spliterator(), false)
                    .map(a -> a.get("ability").get("name").asText())
                    .collect(Collectors.joining(", "));
            pokemon.setAbilities(abilities);

            // Sprite – official artwork
            JsonNode sprites = root.get("sprites").get("other").get("official-artwork");
            if (sprites != null && sprites.has("front_default") && !sprites.get("front_default").isNull()) {
                pokemon.setSpriteUrl(sprites.get("front_default").asText());
            } else {
                // Fallback to default front sprite
                pokemon.setSpriteUrl(root.get("sprites").get("front_default").asText());
            }

            // Store in cache (only after successful fetch)
            cache.put(normalized, pokemon);
            return pokemon;

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch Pokemon: " + e.getMessage());
        }
    }
}
