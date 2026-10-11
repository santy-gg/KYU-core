import model.CoordinadorDespacho;
import model.Recurso;
import model.Turno;
import model.EstrategiaDirecta;
import model.KYU;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DespachoTurnosTest {

    private KYU kyu;
    private CoordinadorDespacho coordinador;

    @BeforeEach
    void setUp() {
        // Escenario del documento:
        // turnos = {T1, T2, T3}
        // kyu = con la lista de turnos [T1, T2, T3]
        // recursos = {R1, R2} (ambos disponibles y registrados en el coordinador)
        coordinador = new CoordinadorDespacho(new EstrategiaDirecta());
        kyu = new KYU(coordinador);

        kyu.registrarRecurso("R1");
        kyu.registrarRecurso("R2");

        kyu.agregarTurno("T1");
        kyu.agregarTurno("T2");
        kyu.agregarTurno("T3");
    }

    @Test
    void testCA1_DespachoExitosoHaciaRecursoDisponibleConFilaNoVacia() {
        Turno t2 = new Turno("T2");
        Turno t3 = new Turno("T3");

        List<Turno> filaRestante = kyu.despachar();
        assertEquals(List.of(t2, t3), filaRestante);

        Recurso r1 = coordinador.getRecursos().get(0);
        assertFalse(r1.estaDisponible());
    }

    @Test
    void testCA2_IntentoDeDespachoSinRecursosDisponibles() {
        Turno t3 = new Turno("T3");

        kyu.despachar(); // Despacha T1 hacia R1
        kyu.despachar(); // Despacha T2 hacia R2, ocupando el último recurso libre

        List<Turno> filaRestante = kyu.despachar();
        assertEquals(List.of(t3), filaRestante);

        // assertFalse(R2.estaDisponible())
        Recurso r2 = coordinador.getRecursos().get(1);
        assertFalse(r2.estaDisponible());
    }
}