package model;

import model.CoordinadorDespacho;
import model.Turno;
import model.Observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class KYU {
    private final List<Turno> turnos;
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
        Turno turno = new Turno(idTurno);
        this.turnos.add(turno);
        notifyObservers();
    }

    public List<Turno> despachar() {
        if (!turnos.isEmpty()) {
            Turno primerTurno = turnos.get(0);
            boolean asignado = coordinador.asignar(primerTurno);
            if (asignado) {
                turnos.remove(primerTurno);
            }
        }
        notifyObservers();
        return Collections.unmodifiableList(new ArrayList<>(turnos));
    }
    
    public void registrarRecurso(String idRecurso) {
        coordinador.registrarRecurso(idRecurso);
        notifyObservers();
    }
    
    public List<Turno> getTurnosEnEspera() {
        return Collections.unmodifiableList(turnos);
    }

    public CoordinadorDespacho getCoordinador() {
        return coordinador;
    }
}
