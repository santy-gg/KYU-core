package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

public class Inicializador {

    public static final String DEFAULT_CONFIG = "config.properties";
    public static final String DEFAULT_RECURSOS = "recursos.txt";
    public static final String DEFAULT_ESTRATEGIA = "estrategia.txt";

    public static KYU inicializar() throws IOException {
        return inicializar(DEFAULT_CONFIG, DEFAULT_RECURSOS, DEFAULT_ESTRATEGIA);
    }

    public static KYU inicializar(String rutaConfig, String rutaRecursos, String rutaEstrategia) throws IOException {
        CoordinadorDespacho coordinador = new CoordinadorDespacho();

        cargarRecursos(rutaRecursos, coordinador);

        KyuFactory factory = new KyuFactory();
        KYU kyu = factory.createKyu(rutaConfig, coordinador);

        // 1. Validar que se haya cargado al menos un plugin
        if (coordinador.getEstrategiasDisponibles().isEmpty()) {
            throw new IllegalStateException("No se encontraron plugins de despacho en la carpeta plugins.");
        }

        String defaultCriterio = leerCriterioPorDefecto(rutaConfig);
        String criterio = leerCriterio(rutaEstrategia, defaultCriterio);
        
        // Validar que exista al menos un criterio configurado
        if (criterio == null) {
            throw new IllegalStateException("No se especificó ningún criterio de despacho en '" + rutaEstrategia + "' ni 'defaultCriterio' en '" + rutaConfig + "'.");
        }
        
        SelectorEstrategia selector = new SelectorEstrategia();
        EstrategiaDespacho estrategiaElegida = selector.seleccionarEstrategia(criterio, coordinador.getEstrategiasDisponibles());
        if (estrategiaElegida == null && defaultCriterio != null && !Objects.equals(criterio, defaultCriterio)) {
            estrategiaElegida = selector.seleccionarEstrategia(defaultCriterio, coordinador.getEstrategiasDisponibles());
        }
        // 2. Validar que haya quedado una estrategia válida (por si había plugins, pero ninguno coincidió)
        if (estrategiaElegida == null) {
            throw new IllegalStateException("No se encontró una estrategia válida para el criterio '" + criterio + "' ni para '" + defaultCriterio + "'.");
        }

        coordinador.setEstrategia(estrategiaElegida);

        return kyu;
    }

    private static void cargarRecursos(String ruta, CoordinadorDespacho coordinador) throws IOException {
        Path path = Path.of(ruta);
        if (Files.exists(path)) {
            List<String> lineas = Files.readAllLines(path);
            for (String linea : lineas) {
                String idRecurso = linea.trim();
                if (!idRecurso.isEmpty()) {
                    coordinador.registrarRecurso(idRecurso);
                }
            }
        }
    }
    
    private static String leerCriterioPorDefecto(String rutaConfig) throws IOException {
        String ruta = (rutaConfig != null) ? rutaConfig : DEFAULT_CONFIG;
        Path path = Path.of(ruta);
        if (Files.isRegularFile(path) && ruta.endsWith(".properties")) {
            Properties props = new Properties();
            try (var reader = Files.newBufferedReader(path)) {
                props.load(reader);
                String criterio = props.getProperty("defaultCriterio");
                if (criterio != null && !criterio.isBlank()) {
                    return criterio.trim();
                }
            }
        }
        return null;
    }

    private static String leerCriterio(String ruta, String criterioPorDefecto) throws IOException {
        Path path = Path.of(ruta);
        if (Files.exists(path)) {
            String contenido = Files.readString(path).trim();
            if (!contenido.isEmpty()) {
                return contenido;
            }
        }
        return criterioPorDefecto;
    }
}
