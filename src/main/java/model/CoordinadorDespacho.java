package model;

import model.EstrategiaDespacho;
import java.util.*;

public class CoordinadorDespacho {
    private final List<Recurso> recursos;
    private final Map<Recurso, String> asignaciones;
    private final Set<EstrategiaDespacho> estrategiasDisponibles;
    private EstrategiaDespacho estrategia;
    private final List<Observer> observers;
    

    public CoordinadorDespacho(EstrategiaDespacho estrategia) {
        this.estrategia = estrategia;
        this.recursos = new ArrayList<>();
        this.asignaciones = new HashMap<>();
        this.observers = new ArrayList<>();
        this.estrategiasDisponibles = new HashSet<>();
    }
    
    public CoordinadorDespacho() {
    	this.recursos = new ArrayList<>();
        this.asignaciones = new HashMap<>();
        this.observers = new ArrayList<>();
        this.estrategiasDisponibles = new HashSet<>();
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
    
    public void registrarEstrategiasDisponibles(Set<EstrategiaDespacho> estrategias) {
        if (estrategias != null) {
            this.estrategiasDisponibles.addAll(estrategias);
        }
    }
    
    public Set<EstrategiaDespacho> getEstrategiasDisponibles() {
        return Collections.unmodifiableSet(estrategiasDisponibles);
    }

    public boolean asignar(String idTurno) throws TurnoRechazadoException {
        if (idTurno == null) {
            return false;
        }

        Recurso recursoElegido = estrategia.despacharTurno(this.recursos, idTurno);
        if (recursoElegido != null) {
            recursoElegido.ocupar();
            asignaciones.put(recursoElegido, idTurno);
            notifyObservers();
            return true;
        }
        return false;
    }

    public String liberar(Recurso recurso) {
        if (recurso != null && asignaciones.containsKey(recurso)) {
            recurso.liberar();
            notifyObservers();
            return asignaciones.remove(recurso);
        }
        return null;
    }
    
    public List<Recurso> getRecursosLibres() {
        return recursos.stream()
                       .filter(recurso -> !asignaciones.containsKey(recurso))
                       .toList();
    }

    // Métodos de consulta (solo lectura para la UI)
    public List<Recurso> getRecursos() {
        return Collections.unmodifiableList(recursos);
    }

    public Map<Recurso, String> getAsignaciones() {
        return Collections.unmodifiableMap(asignaciones);
    }

    public EstrategiaDespacho getEstrategia() {
        return estrategia;
    }
    
    public void setEstrategia(EstrategiaDespacho estrategia) {
        this.estrategia = estrategia;
    }
}