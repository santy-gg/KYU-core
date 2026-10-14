package model;

import model.KYU;
import model.CoordinadorDespacho;
import model.EstrategiaDespacho;
import model.EstrategiaDirecta;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

public class KyuFactory {
	
	public static final String DEFAULT_CONFIG_PATH = "config.properties";
    public static final String DEFAULT_DISCOVERY_PATH = "plugins";
    
    private final EstrategiaDiscoverer discoverer;
    private final SelectorEstrategia selector;

    public KyuFactory() {
        this.discoverer = new EstrategiaDiscoverer();
        this.selector = new SelectorEstrategia();
    }

    public KYU create() throws FileNotFoundException, IllegalArgumentException {
        return create(null);
    }
    
    public KYU create(String propertiesPath) throws FileNotFoundException, IllegalArgumentException {
        Properties cfg = loadConfig(propertiesPath);

        String pluginsPath = cfg.getProperty("discoveryPath", DEFAULT_DISCOVERY_PATH);
        String criterio = cfg.getProperty("estrategia.criterio", "DIRECTA");

        Set<EstrategiaDespacho> estrategias = new HashSet<>();
        try {
            estrategias.addAll(discoverer.discover(pluginsPath));
        } catch (FileNotFoundException e) {
            estrategias.add(new EstrategiaDirecta());
        }

        EstrategiaDespacho estrategiaElegida = selector.seleccionarEstrategia(criterio, estrategias);
        CoordinadorDespacho coordinador = new CoordinadorDespacho(estrategiaElegida);

        return new KYU(coordinador);
    }

    static Properties loadConfig(String propertiesPath)
            throws FileNotFoundException, IllegalArgumentException {
        Properties result = new Properties();

        if (propertiesPath == null) {
            if (Files.isRegularFile(Paths.get(DEFAULT_CONFIG_PATH))) {
                propertiesPath = DEFAULT_CONFIG_PATH;
            } else {
                result.setProperty("discoveryPath", DEFAULT_DISCOVERY_PATH);
                return result;
            }
        }

        if (Files.isDirectory(Paths.get(propertiesPath))) {
            result.setProperty("discoveryPath", propertiesPath);
            return result;
        }

        if (Files.exists(Paths.get(propertiesPath)) && !propertiesPath.endsWith(".properties")) {
            throw new IllegalArgumentException(propertiesPath);
        }

        try (FileReader reader = new FileReader(propertiesPath)) {
            result.load(reader);
        } catch (FileNotFoundException e) {
            throw e;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return result;
    }
}