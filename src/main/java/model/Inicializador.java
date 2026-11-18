package model;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

public class Inicializador {

    public static final String DEFAULT_CONFIG = "config.properties";
    public static final String DEFAULT_RECURSOS = "recursos.txt";
    public static final String DEFAULT_ESTRATEGIA = "estrategia.txt";
    public static final String DEFAULT_DISCOVERY_PATH = "plugins";

    public static KYU inicializar() throws IOException {
        return inicializar(DEFAULT_CONFIG, DEFAULT_RECURSOS, DEFAULT_ESTRATEGIA);
    }

    public static KYU inicializar(String rutaConfig, String rutaRecursos, String rutaEstrategia) throws IOException {
        Properties cfg = loadConfig(rutaConfig);

        // 1. Descubrir plugins
        String discoveryPath = cfg.getProperty("discoveryPath", DEFAULT_DISCOVERY_PATH);
        Set<EstrategiaDespacho> estrategias = new EstrategiaDiscoverer().discover(discoveryPath);
        if (estrategias.isEmpty()) {
            throw new IllegalStateException("No se encontraron plugins de despacho en la carpeta plugins.");
        }

        // 2. Seleccionar la estrategia
        String defaultCriterio = leerCriterioPorDefecto(cfg);
        String criterio = leerCriterio(rutaEstrategia, defaultCriterio);

        if (criterio == null) {
            throw new IllegalStateException("No se especificó ninguna estrategia de despacho en '" + rutaEstrategia + "' ni 'defaultCriterio' en '" + rutaConfig + "'.");
        }

        SelectorEstrategia selector = new SelectorEstrategia();
        EstrategiaDespacho estrategiaElegida = selector.seleccionarEstrategia(criterio, estrategias);
        if (estrategiaElegida == null && defaultCriterio != null && !Objects.equals(criterio, defaultCriterio)) {
            estrategiaElegida = selector.seleccionarEstrategia(defaultCriterio, estrategias);
        }
        if (estrategiaElegida == null) {
            throw new IllegalStateException("No se encontró una estrategia válida para el criterio '" + criterio + "' ni para '" + defaultCriterio + "'.");
        }

        // 3. Crear el coordinador ya con la estrategia seleccionada
        CoordinadorDespacho coordinador = new CoordinadorDespacho(estrategiaElegida);
        cargarRecursos(rutaRecursos, coordinador);

        // 4. Crear KYU
        return new KyuFactory().createKyu(coordinador);
    }

    private static Properties loadConfig(String rutaConfig)
            throws FileNotFoundException, IllegalArgumentException {
        Properties result = new Properties();

        if (rutaConfig == null) {
            if (Files.isRegularFile(Paths.get(DEFAULT_CONFIG))) {
                rutaConfig = DEFAULT_CONFIG;
            } else {
                result.setProperty("discoveryPath", DEFAULT_DISCOVERY_PATH);
                return result;
            }
        }

        if (Files.isDirectory(Paths.get(rutaConfig))) {
            result.setProperty("discoveryPath", rutaConfig);
            return result;
        }

        if (Files.exists(Paths.get(rutaConfig)) && !rutaConfig.endsWith(".properties")) {
            throw new IllegalArgumentException(rutaConfig);
        }

        try (FileReader reader = new FileReader(rutaConfig)) {
            result.load(reader);
        } catch (FileNotFoundException e) {
            throw e;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return result;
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

    private static String leerCriterioPorDefecto(Properties cfg) {
        String criterio = cfg.getProperty("defaultCriterio");
        if (criterio != null && !criterio.isBlank()) {
            return criterio.trim();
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
