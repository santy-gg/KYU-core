package model;

import model.EstrategiaDespacho;
import model.EstrategiaDirecta;
import java.util.ArrayList;
import java.util.List;

public class EstrategiaDiscoverer {

    public List<EstrategiaDespacho> discover(String ruta) {
        List<EstrategiaDespacho> estrategias = new ArrayList<>();
        // Estrategia por defecto del Core
        estrategias.add(new EstrategiaDirecta());

        // Falta cargar las estrategias del proyecto de extensibilidad
        return estrategias;
    }
}
