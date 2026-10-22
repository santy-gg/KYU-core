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

        String criterio = leerCriterio(rutaEstrategia);
        SelectorEstrategia selector = new SelectorEstrategia();
        EstrategiaDespacho estrategiaElegida = selector.seleccionarEstrategia(criterio, coordinador.getEstrategiasDisponibles());
        if (estrategiaElegida == null) {
            estrategiaElegida = selector.seleccionarEstrategia(DEFAULT_CRITERIO, coordinador.getEstrategiasDisponibles());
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
