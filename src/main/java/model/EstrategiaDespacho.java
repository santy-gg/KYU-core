package model;

import model.Recurso;
import java.util.List;

public interface EstrategiaDespacho {

    Recurso despacharTurno(List<Recurso> recursos, String idTurno) throws TurnoRechazadoException;

    String getNombre();
}