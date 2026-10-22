package model;

import model.Recurso;
import model.Turno;
import java.util.List;

public interface EstrategiaDespacho {

    Recurso despacharTurno(List<Recurso> recursos, Turno turno) throws TurnoRechazadoException;

    String getNombre();
}