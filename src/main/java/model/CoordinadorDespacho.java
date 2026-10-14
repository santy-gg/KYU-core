package model;

import model.EstrategiaDespacho;
import java.util.*;

public class CoordinadorDespacho {
    private final List<Recurso> recursos;
    private final Map<Recurso, Turno> asignaciones;
    private final EstrategiaDespacho estrategia;
    private final List<Observer> observers;
    

    public CoordinadorDespacho(EstrategiaDespacho estrategia) {
        this.estrategia = Objects.requireNonNull(estrategia, "La estrategia no puede ser nula");
        this.recursos = new ArrayList<>();
        this.asignaciones = new HashMap<>();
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
    
    public void registrarRecurso(String idRecurso) {
        Recurso nuevoRecurso = new Recurso(idRecurso);
        this.recursos.add(nuevoRecurso);
        notifyObservers();
    }

    public boolean asignar(Turno turno) {
        if (turno == null) {
            return false;
        }

        Recurso recursoElegido = estrategia.despacharTurno(this.recursos, turno);
        if (recursoElegido != null) {
            recursoElegido.ocupar();
            turno.cambiarEstado();
            asignaciones.put(recursoElegido, turno);
            notifyObservers();
            return true;
        }
        return false;
    }

    public Turno liberar(Recurso recurso) {
        if (recurso != null && asignaciones.containsKey(recurso)) {
            recurso.liberar();
            notifyObservers();
            return asignaciones.remove(recurso);
        }
        return null;
    }

    // Métodos de consulta (solo lectura para la UI)
    public List<Recurso> getRecursos() {
        return Collections.unmodifiableList(recursos);
    }

    public Map<Recurso, Turno> getAsignaciones() {
        return Collections.unmodifiableMap(asignaciones);
    }

    public EstrategiaDespacho getEstrategia() {
        return estrategia;
    }
}