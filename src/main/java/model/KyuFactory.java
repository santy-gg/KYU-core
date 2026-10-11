package model;

import model.KYU;
import model.CoordinadorDespacho;
import model.EstrategiaDespacho;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

public class KyuFactory {
    private final EstrategiaDiscoverer discoverer;
    private final SelectorEstrategia selector;

    public KyuFactory() {
        this.discoverer = new EstrategiaDiscoverer();
        this.selector = new SelectorEstrategia();
    }

    public KYU create(String rutaConfig) {
        Properties config = loadConfig(rutaConfig);
        String rutaPlugins = config.getProperty("plugins.path", "");
        String criterio = config.getProperty("estrategia.criterio", "DIRECTA");

        List<EstrategiaDespacho> estrategias = discoverer.discover(rutaPlugins);
        EstrategiaDespacho estrategiaElegida = selector.seleccionarEstrategia(criterio, estrategias);

        CoordinadorDespacho coordinador = new CoordinadorDespacho(estrategiaElegida);
        return new KYU(coordinador);
    }

    private Properties loadConfig(String rutaConfig) {
        Properties properties = new Properties();
        if (rutaConfig != null && !rutaConfig.isBlank()) {
            try (InputStream input = new FileInputStream(rutaConfig)) {
                properties.load(input);
            } catch (IOException e) {
                // Si no existe el archivo físico en esta corrida, se utilizan valores por defecto
                properties.setProperty("estrategia.criterio", "DIRECTA");
            }
        }
        return properties;
    }
}