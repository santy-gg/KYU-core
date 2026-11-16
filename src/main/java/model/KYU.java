package model;

import model.CoordinadorDespacho;
import model.Observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class KYU {
    private final List<String> turnos;
    private final CoordinadorDespacho coordinador;

    private final List<Observer> observers;

    public KYU(CoordinadorDespacho coordinador) {
        this.coordinador = Objects.requireNonNull(coordinador, "El coordinador no puede ser nulo");
        this.turnos = new ArrayList<>();
        this.observers = new ArrayList<>();
    }

    public void attach(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void detach(Observer observer) {
        observers.remove(observer);
    }

    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update();
        }
    }

    public void agregarTurno(String idTurno) {
        Objects.requireNonNull(idTurno, "El id del turno no puede ser nulo");
        this.turnos.add(idTurno);
        notifyObservers();
    }

    public List<String> despachar() {
        if (turnos.isEmpty()) {
            return Collections.unmodifiableList(turnos);
        }

        String turnoActual = turnos.get(0);
        try {
            boolean asignado = coordinador.asignar(turnoActual);
            if (asignado) {
                turnos.remove(0);
                notifyObservers();
            }
        } catch (TurnoRechazadoException e) {
            turnos.remove(0);
            notifyObservers();
        }

        return Collections.unmodifiableList(turnos);
    }
    
    public void registrarRecurso(String idRecurso) {
        coordinador.registrarRecurso(idRecurso);
        notifyObservers();
    }
    
    public List<String> getRecursosLibres() {
        return coordinador.getRecursosLibres().stream()
                          .map(Recurso::getId)
                          .toList();
    }
    
    public List<String> getTurnosEnEspera() {
        return Collections.unmodifiableList(turnos);
    }

    public CoordinadorDespacho getCoordinador() {
        return coordinador;
    }
}
