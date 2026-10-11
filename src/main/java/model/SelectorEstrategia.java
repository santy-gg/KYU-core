package model;

import model.EstrategiaDespacho;
import java.util.List;

public class SelectorEstrategia {

    public EstrategiaDespacho seleccionarEstrategia(String criterio, List<EstrategiaDespacho> estrategias) {
        if (estrategias == null || estrategias.isEmpty()) {
            throw new IllegalStateException("No hay estrategias de despacho disponibles");
        }

        for (EstrategiaDespacho estrategia : estrategias) {
            if (estrategia.getNombre().equalsIgnoreCase(criterio)) {
                return estrategia;
            }
        }

        // Si no coincide o no se especificó criterio, toma la primera disponible
        return estrategias.get(0);
    }
}