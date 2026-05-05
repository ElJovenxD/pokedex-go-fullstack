package com.eljovenxd.raidsapi.service;

import com.eljovenxd.raidsapi.model.JefeIncursion;
import com.eljovenxd.raidsapi.repository.JefeIncursionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Scheduled; // ¡NUEVO! Importación del Cron Job
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DataEnrichmentService implements CommandLineRunner {

    private final JefeIncursionRepository repository;
    private final RestTemplate restTemplate;

    public DataEnrichmentService(JefeIncursionRepository repository) {
        this.repository = repository;
        this.restTemplate = new RestTemplate();
    }

    // El método RUN ahora es cortito. Solo decide si arranca o no.
    @Override
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            System.out.println("✅ La BD ya tiene datos. Saltando descarga...");
            return;
        }

        System.out.println("🚀 Iniciando Motor de Datos Pokémon GO por primera vez...");
        descargarDatos(); // Llama a la función pesada de abajo
    }

    // --- LA MAGIA DE LA AUTOMATIZACIÓN (CRON JOB) ---
    // Esto se ejecutará todos los días a las 3:00 AM (0 segundos, 0 minutos, 3 horas)
    @Scheduled(cron = "0 0 3 * * ?")
    public void actualizacionDiariaAutomatica() {
        System.out.println("⏰ [CRON JOB] Iniciando actualización automática de la Pokédex...");
        
        repository.deleteAll(); // Borramos los registros viejos
        descargarDatos();       // Volvemos a descargar lo más nuevo
        
        System.out.println("✅ [CRON JOB] Actualización nocturna completada con éxito.");
    }
    // ------------------------------------------------

    // METIMOS TODA TU LÓGICA PESADA EN ESTE NUEVO MÉTODO
    private void descargarDatos() {
        ObjectMapper mapper = new ObjectMapper();

        try {
            // 1. Stats y Moves de GO
            JsonNode statsArray = mapper.readTree(restTemplate.getForObject("https://pogoapi.net/api/v1/pokemon_stats.json", String.class));
            Map<String, JsonNode> statsMap = new HashMap<>();
            statsArray.forEach(node -> { if (node.path("form").asText().equals("Normal")) statsMap.put(node.path("pokemon_name").asText().toLowerCase(), node); });

            JsonNode movesArray = mapper.readTree(restTemplate.getForObject("https://pogoapi.net/api/v1/current_pokemon_moves.json", String.class));
            Map<String, JsonNode> movesMap = new HashMap<>();
            movesArray.forEach(node -> { if (node.path("form").asText().equals("Normal")) movesMap.put(node.path("pokemon_name").asText().toLowerCase(), node); });

            // 2. CORRECCIÓN SHINY
            JsonNode shinyData = mapper.readTree(restTemplate.getForObject("https://pogoapi.net/api/v1/shiny_pokemon.json", String.class));
            Set<String> shiniesDisponibles = new HashSet<>();
            shinyData.elements().forEachRemaining(node -> shiniesDisponibles.add(node.path("name").asText().toLowerCase()));

            System.out.println("📡 Sincronizando con PokéAPI en Paralelo...");
            JsonNode resultados = mapper.readTree(restTemplate.getForObject("https://pokeapi.co/api/v2/pokemon?limit=1000", String.class)).path("results");

            List<String> nombresPokemon = new ArrayList<>();
            resultados.forEach(p -> nombresPokemon.add(p.path("name").asText("")));

            nombresPokemon.parallelStream().forEach(nombre -> {
                try {
                    JsonNode pokeNode = mapper.readTree(restTemplate.getForObject("https://pokeapi.co/api/v2/pokemon/" + nombre, String.class));
                    
                    String tipo1 = pokeNode.at("/types/0/type/name").asText().toLowerCase();
                    String tipo2 = "";
                    JsonNode tipo2Nodo = pokeNode.at("/types/1/type/name");
                    if (!tipo2Nodo.isMissingNode() && !tipo2Nodo.asText().isEmpty()) {
                        tipo2 = tipo2Nodo.asText().toLowerCase();
                    }
                    
                    String tipoFinal = tipo2.isEmpty() ? tipo1 : tipo1 + ", " + tipo2;

                    JefeIncursion j = new JefeIncursion();
                    j.setPokedexNumero(pokeNode.path("id").asInt());
                    j.setNombre(nombre.toUpperCase());
                    j.setNivelEstrellas(3);
                    j.setTipo(tipoFinal);
                    j.setImagenUrl(pokeNode.at("/sprites/front_default").asText());
                    j.setImagenShinyUrl(pokeNode.at("/sprites/front_shiny").asText());
                    
                    j.setDebilidadPrincipal(calcularDebilidadesDobles(tipo1, tipo2));
                    j.setClimaPotenciador(calcularClima(tipo1));

                    if (statsMap.containsKey(nombre)) {
                        JsonNode pogoStats = statsMap.get(nombre);
                        int atk = pogoStats.path("base_attack").asInt();
                        int def = pogoStats.path("base_defense").asInt();
                        int sta = pogoStats.path("base_stamina").asInt();
                        j.setAtaqueBase(atk); j.setDefensaBase(def); j.setHpBase(sta);
                        j.setCpMax(calcularCpPerfecto(atk, def, sta, 0.5974000)); 
                        j.setCpMaxClima(calcularCpPerfecto(atk, def, sta, 0.6679340)); 
                    }

                    if (movesMap.containsKey(nombre)) {
                        JsonNode pogoMoves = movesMap.get(nombre);
                        j.setAtaquesRapidos(pogoMoves.at("/fast_moves/0").asText("Desconocido"));
                        j.setAtaquesCargados(pogoMoves.at("/charged_moves/0").asText("Desconocido"));
                    }

                    j.setShinyDisponible(shiniesDisponibles.contains(nombre));

                    repository.save(j);
                    System.out.println("✅ OK: #" + j.getPokedexNumero() + " " + nombre.toUpperCase());

                } catch (Exception e) { }
            });

        } catch (Exception e) { System.out.println("❌ Error: " + e.getMessage()); }
    }

    // --- TUS FÓRMULAS MATEMÁTICAS INTACTAS ---

    private int calcularCpPerfecto(int atk, int def, int sta, double cpm) {
        double cp = ((atk + 15) * Math.sqrt(def + 15) * Math.sqrt(sta + 15) * Math.pow(cpm, 2)) / 10.0;
        return (int) Math.max(10, Math.floor(cp));
    }

    private String calcularClima(String tipo) {
        return switch (tipo.toLowerCase()) {
            case "grass", "fire", "ground" -> "Soleado";
            case "water", "electric", "bug" -> "Lluvia";
            case "normal", "rock" -> "Parcialmente Nublado";
            case "fairy", "fighting", "poison" -> "Nublado";
            case "flying", "dragon", "psychic" -> "Viento";
            case "ice", "steel" -> "Nieve";
            case "dark", "ghost" -> "Niebla";
            default -> "Ninguno";
        };
    }

    private String calcularDebilidadesDobles(String tipo1, String tipo2) {
        Map<String, List<String>> debilidades = Map.ofEntries(
            Map.entry("normal", List.of("fighting")),
            Map.entry("fire", List.of("water", "ground", "rock")),
            Map.entry("water", List.of("grass", "electric")),
            Map.entry("grass", List.of("fire", "ice", "poison", "flying", "bug")),
            Map.entry("electric", List.of("ground")),
            Map.entry("ice", List.of("fire", "fighting", "rock", "steel")),
            Map.entry("fighting", List.of("flying", "psychic", "fairy")),
            Map.entry("poison", List.of("ground", "psychic")),
            Map.entry("ground", List.of("water", "grass", "ice")),
            Map.entry("flying", List.of("electric", "ice", "rock")),
            Map.entry("psychic", List.of("bug", "ghost", "dark")),
            Map.entry("bug", List.of("fire", "flying", "rock")),
            Map.entry("rock", List.of("water", "grass", "fighting", "ground", "steel")),
            Map.entry("ghost", List.of("ghost", "dark")),
            Map.entry("dragon", List.of("ice", "dragon", "fairy")),
            Map.entry("dark", List.of("fighting", "bug", "fairy")),
            Map.entry("steel", List.of("fire", "fighting", "ground")),
            Map.entry("fairy", List.of("poison", "steel"))
        );

        Map<String, List<String>> resistencias = Map.ofEntries(
            Map.entry("normal", List.of("ghost")),
            Map.entry("fire", List.of("fire", "grass", "ice", "bug", "steel", "fairy")),
            Map.entry("water", List.of("fire", "water", "ice", "steel")),
            Map.entry("grass", List.of("water", "electric", "grass", "ground")),
            Map.entry("electric", List.of("electric", "flying", "steel")),
            Map.entry("ice", List.of("ice")),
            Map.entry("fighting", List.of("bug", "rock", "dark")),
            Map.entry("poison", List.of("grass", "fighting", "poison", "bug", "fairy")),
            Map.entry("ground", List.of("poison", "rock", "electric")),
            Map.entry("flying", List.of("grass", "fighting", "bug", "ground")),
            Map.entry("psychic", List.of("fighting", "psychic")),
            Map.entry("bug", List.of("grass", "fighting", "ground")),
            Map.entry("rock", List.of("normal", "fire", "poison", "flying")),
            Map.entry("ghost", List.of("poison", "bug", "normal", "fighting")),
            Map.entry("dragon", List.of("fire", "water", "grass", "electric")),
            Map.entry("dark", List.of("ghost", "dark", "psychic")),
            Map.entry("steel", List.of("normal", "grass", "ice", "flying", "psychic", "bug", "rock", "dragon", "steel", "fairy", "poison")),
            Map.entry("fairy", List.of("fighting", "bug", "dark", "dragon"))
        );

        Set<String> totalDebil = new HashSet<>(debilidades.getOrDefault(tipo1, List.of()));
        Set<String> totalResist = new HashSet<>(resistencias.getOrDefault(tipo1, List.of()));

        if (tipo2 != null && !tipo2.isEmpty()) {
            totalDebil.addAll(debilidades.getOrDefault(tipo2, List.of()));
            totalResist.addAll(resistencias.getOrDefault(tipo2, List.of()));
        }

        totalDebil.removeAll(totalResist);

        if (totalDebil.isEmpty()) return "Ninguna";

        Map<String, String> traductor = Map.ofEntries(
            Map.entry("normal", "Normal"), Map.entry("fire", "Fuego"), Map.entry("water", "Agua"),
            Map.entry("grass", "Planta"), Map.entry("electric", "Eléctrico"), Map.entry("ice", "Hielo"),
            Map.entry("fighting", "Lucha"), Map.entry("poison", "Veneno"), Map.entry("ground", "Tierra"),
            Map.entry("flying", "Volador"), Map.entry("psychic", "Psíquico"), Map.entry("bug", "Bicho"),
            Map.entry("rock", "Roca"), Map.entry("ghost", "Fantasma"), Map.entry("dragon", "Dragón"),
            Map.entry("dark", "Siniestro"), Map.entry("steel", "Acero"), Map.entry("fairy", "Hada")
        );

        return totalDebil.stream().map(t -> traductor.getOrDefault(t, t)).collect(Collectors.joining(", "));
    }
}