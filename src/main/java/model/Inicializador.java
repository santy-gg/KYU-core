package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Inicializador {

    public static final String DEFAULT_CONFIG = "config.properties";
    public static final String DEFAULT_RECURSOS = "recursos.txt";
    public static final String DEFAULT_ESTRATEGIA = "estrategia.txt";
    public static final String DEFAULT_CRITERIO = "DIRECTA";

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

        String criterio = leerCriterio(rutaEstrategia);
        SelectorEstrategia selector = new SelectorEstrategia();
        EstrategiaDespacho estrategiaElegida = selector.seleccionarEstrategia(criterio, coordinador.getEstrategiasDisponibles());
        if (estrategiaElegida == null) {
            estrategiaElegida = selector.seleccionarEstrategia(DEFAULT_CRITERIO, coordinador.getEstrategiasDisponibles());
        }
        // 2. Validar que haya quedado una estrategia válida (por si había plugins, pero ninguno coincidió)
        if (estrategiaElegida == null) {
            throw new IllegalStateException("No se encontró una estrategia válida para el criterio '" + criterio + "' ni para '" + DEFAULT_CRITERIO + "'.");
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

    private static String leerCriterio(String ruta) throws IOException {
        Path path = Path.of(ruta);
        if (Files.exists(path)) {
            String contenido = Files.readString(path).trim();
            if (!contenido.isEmpty()) {
                return contenido;
            }
        }
        return DEFAULT_CRITERIO;
    }
}
