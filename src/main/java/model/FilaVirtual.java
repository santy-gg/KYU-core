package model;

import java.util.ArrayList;
import java.util.List;

import model.Observer;

public class FilaVirtual {
	private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();

    public void attach(Observer o) {
        if (o != null && !observers.contains(o)) {
            observers.add(o);
        }
    }

    public void detach(Observer o) {
        observers.remove(o);
    }

    private void notifyObservers() {
        for (Observer o : observers) {
            o.update();
        }
    }

    public void ingresarUsuario(Usuario usuario) {
        usuarios.add(usuario);
        notifyObservers();
    }

    public List<Usuario> getUsuarios() {
        return new ArrayList<>(usuarios);
    }

}
