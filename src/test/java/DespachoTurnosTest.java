import model.CoordinadorDespacho;

import model.Recurso;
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
        List<String> filaRestante = kyu.despachar();
        assertEquals(List.of("T2", "T3"), filaRestante);

        Recurso r1 = coordinador.getRecursos().get(0);
        assertFalse(r1.estaDisponible());
    }

    @Test
    void testCA2_IntentoDeDespachoSinRecursosDisponibles() {
        kyu.despachar(); // Despacha T1 hacia R1
        kyu.despachar(); // Despacha T2 hacia R2, ocupando el último recurso libre

        List<String> filaRestante = kyu.despachar();
        assertEquals(List.of("T3"), filaRestante);

        // assertFalse(R2.estaDisponible())
        Recurso r2 = coordinador.getRecursos().get(1);
        assertFalse(r2.estaDisponible());
    }
}