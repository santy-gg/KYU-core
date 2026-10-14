package model;

import model.EstrategiaDespacho;
import java.util.Collection;

public class SelectorEstrategia {

	public EstrategiaDespacho seleccionarEstrategia(String criterio, Collection<EstrategiaDespacho> estrategias) {
        if (estrategias != null) {
            for (EstrategiaDespacho estrategia : estrategias) {
                if (estrategia.getNombre().equalsIgnoreCase(criterio)) {
                    return estrategia;
                }
            }
            if (!estrategias.isEmpty()) {
                return estrategias.iterator().next();
            }
        }
        // Fallback en caso de que no haya plugins cargados todavía
        return new EstrategiaDirecta();
    }
}