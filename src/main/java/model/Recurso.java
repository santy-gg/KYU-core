package model;

import java.util.Objects;

public class Recurso {
    private final String id;
    private boolean disponible;

    public Recurso(String id) {
        this.id = Objects.requireNonNull(id, "El id del recurso no puede ser nulo");
        this.disponible = true;
    }

    public String getId() {
        return id;
    }

    public boolean estaDisponible() {
        return disponible;
    }

    public void ocupar() {
        this.disponible = false;
    }

    public void liberar() {
        this.disponible = true;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Recurso recurso)) return false;
        return Objects.equals(id, recurso.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Recurso{" + "id='" + id + '\'' + ", disponible=" + disponible + '}';
    }
}