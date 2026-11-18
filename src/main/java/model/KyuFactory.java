package model;

import java.util.Objects;

public class KyuFactory {

    public KYU createKyu(CoordinadorDespacho coordinador) {
        Objects.requireNonNull(coordinador, "El coordinador no puede ser nulo");
        return new KYU(coordinador);
    }
}
