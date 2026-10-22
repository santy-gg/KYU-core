package model;

import model.EstrategiaDespacho;
import java.util.Collection;

public class SelectorEstrategia {

	public EstrategiaDespacho seleccionarEstrategia(String criterio, Collection<EstrategiaDespacho> estrategias) {
      
            for (EstrategiaDespacho estrategia : estrategias) {
                if (estrategia.getNombre().equalsIgnoreCase(criterio)) {
                    return estrategia;
                }
            }
			return null;
    }
}