package Pokedex;


//import com.pokedex.model.Pokemon;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pokemon")
@CrossOrigin(origins = "*") // allow frontend from any origin
public class PokemonController {

    private final PokemonService pokemonService;

    public PokemonController(PokemonService pokemonService) {
        this.pokemonService = pokemonService;
    }

    // GET /api/v1/pokemon/{name}
    @GetMapping("/{name}")
    public ResponseEntity<?> getPokemon(@PathVariable String name) {
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body("{\"error\":\"Pokemon name is required\"}");
        }
        try {
            Pokemon pokemon = pokemonService.getPokemon(name);
            return ResponseEntity.ok(pokemon);
        } catch (Exception e) {
            // If it's a 404 from PokeAPI, return 404
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("{\"error\":\"Pokemon not found: " + name + "\"}");
        }
    }
}