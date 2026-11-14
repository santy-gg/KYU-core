import model.EstrategiaDespacho;
import model.Recurso;
import java.util.List;


public class EstrategiaDirecta implements EstrategiaDespacho {

    public static final String NOMBRE = "DIRECTA";

    @Override
    public Recurso despacharTurno(List<Recurso> recursos, String idTurno) {
        if (recursos == null || idTurno == null) {
            return null;
        }
        for (Recurso recurso : recursos) {
            if (recurso.estaDisponible()) {
                return recurso;
            }
        }
        return null;
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }
}