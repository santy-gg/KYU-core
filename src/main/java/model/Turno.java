package model;

import java.util.Objects;

public class Turno {
    private final String id;
    private boolean enEspera;

    public Turno(String id) {
        this.id = Objects.requireNonNull(id, "El id del turno no puede ser nulo");
        this.enEspera = true;
    }

    public String getId() {
        return id;
    }

    public boolean isEnEspera() {
        return enEspera;
    }

    public void cambiarEstado() {
        this.enEspera = !this.enEspera;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Turno turno)) return false;
        return Objects.equals(id, turno.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Turno{" + "id='" + id + '\'' + ", enEspera=" + enEspera + '}';
    }
}