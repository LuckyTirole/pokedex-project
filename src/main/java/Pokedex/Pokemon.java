package Pokedex;


public class Pokemon {
    private String name;
    private int id;
    private int height;      // in decimetres
    private int weight;      // in hectograms
    private String types;    // comma-separated, e.g. "grass, poison"
    private String spriteUrl;
    private String abilities; // comma-separated
    private int baseExperience;

    // Constructors
    public Pokemon() {}

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    public int getWeight() { return weight; }
    public void setWeight(int weight) { this.weight = weight; }
    public String getTypes() { return types; }
    public void setTypes(String types) { this.types = types; }
    public String getSpriteUrl() { return spriteUrl; }
    public void setSpriteUrl(String spriteUrl) { this.spriteUrl = spriteUrl; }
    public String getAbilities() { return abilities; }
    public void setAbilities(String abilities) { this.abilities = abilities; }
    public int getBaseExperience() { return baseExperience; }
    public void setBaseExperience(int baseExperience) { this.baseExperience = baseExperience; }
}

