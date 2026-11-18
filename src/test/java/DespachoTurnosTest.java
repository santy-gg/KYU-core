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
        kyu.agregarTurno("T0");
        kyu.despachar();

        kyu.agregarTurno("T1");
        kyu.agregarTurno("T2");
        kyu.agregarTurno("T3");
    }

    @Test
    void CA1_DespachoExitosoHaciaRecursoDisponible() {
    	kyu.despachar();
    	assertEquals(List.of("T2", "T3"), kyu.getTurnosEnEspera());
    	assertEquals(0, kyu.getRecursosLibres().size());
    }

    @Test
    void CA2_IntentoDeDespachoSinRecursosDisponibles() {
        kyu.despachar(); // Despacha T1 hacia R2, ocupando el último recurso libre
        kyu.despachar(); // Intento de despacho sin recursos libres, la fila permanece igual 

        assertEquals(List.of("T2", "T3"), kyu.getTurnosEnEspera());
        assertEquals(0, kyu.getRecursosLibres().size());
    }
}