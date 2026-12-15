package com.labpresta.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.labpresta.DatosPrueba;
import com.labpresta.modelo.Equipo;
import com.labpresta.modelo.Prestamo;
import com.labpresta.modelo.Usuario;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

public class ConsultaVencidosTest {
    private static final LocalDate HOY = LocalDate.of(2026, 12, 12);

    @Test
    public void cp1_vencidoConDosDiasDeAtraso() {
        Equipo equipo = DatosPrueba.equipo("LAP-01");
        Usuario usuario = DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567");
        Prestamo prestamo = DatosPrueba.prestamo(equipo, usuario, LocalDate.of(2026, 12, 10), null);

        List<Prestamo> resultado = ConsultaVencidos.listarVencidos(List.of(prestamo), HOY);

        assertEquals(1, resultado.size());
        assertEquals(2, resultado.get(0).diasDeAtraso(HOY));
    }
    
    @Test
    public void cp2_limiteHoyNoEstaVencido() {
        Prestamo p = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-01"),
        DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567"),
        LocalDate.of(2026, 12, 12), null);
        assertTrue(ConsultaVencidos.listarVencidos(List.of(p), HOY).isEmpty());
    }

    @Test
    public void cp3_devueltoTardeNoAparece() {
        Equipo equipo = DatosPrueba.equipo("LAP-01");
        Usuario usuario = DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567");
        Prestamo devueltoTarde = DatosPrueba.prestamo(
                equipo, usuario, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11));

        List<Prestamo> resultado = ConsultaVencidos.listarVencidos(List.of(devueltoTarde), HOY);

        assertTrue(resultado.isEmpty());
    }
    
    @Test
    public void cp4_ordenDeMasAMenosAtrasado() {
        Usuario usuario = DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567");
        Prestamo a = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-01"), usuario, LocalDate.of(2026, 12, 11), null);
        Prestamo b = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-02"), usuario, LocalDate.of(2026, 12, 7), null);
        Prestamo c = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-03"), usuario, LocalDate.of(2026, 12, 9), null);

        List<Prestamo> resultado = ConsultaVencidos.listarVencidos(List.of(a, b, c), HOY);

        assertEquals(3, resultado.size());
        assertEquals(5, resultado.get(0).diasDeAtraso(HOY));
        assertEquals(3, resultado.get(1).diasDeAtraso(HOY));
        assertEquals(1, resultado.get(2).diasDeAtraso(HOY));
    }
    
    @Test
    public void cp5_filaConEquipoUsuarioTelefonoYDias() {
    Prestamo p = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-01"),
            DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567"),
            LocalDate.of(2026, 12, 10), null);
    ConsultaVencidos.FilaVencido fila = ConsultaVencidos.filaDe(p, HOY);
    assertEquals("LAP-01", fila.codigoEquipo());
    assertEquals("Ana Pérez", fila.nombreUsuario());
    assertEquals("0991234567", fila.telefono());
    assertEquals(2, fila.diasAtraso());
    }
    
    @Test
    public void cp6_listaVaciaMuestraMensaje() {
        Usuario u = DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567");
        Prestamo devuelto = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-01"), u,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11));
        Prestamo futuro = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-02"), u,
                LocalDate.of(2026, 12, 15), null);
        Prestamo vencido = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-03"), u,
                LocalDate.of(2026, 12, 10), null);

        for (List<Prestamo> caso : List.of(List.<Prestamo>of(), List.of(devuelto), List.of(futuro))) {
            List<Prestamo> r = ConsultaVencidos.listarVencidos(caso, HOY);
            assertTrue(r.isEmpty());
            assertEquals("No hay préstamos vencidos", ConsultaVencidos.mensajeLista(r));
        }
        assertEquals("", ConsultaVencidos.mensajeLista(
                ConsultaVencidos.listarVencidos(List.of(vencido), HOY)));
    }
    
    @Test
    public void cp7_limiteFuturoNoAparece() {
        Prestamo p = DatosPrueba.prestamo(DatosPrueba.equipo("LAP-01"),
                DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567"),
                LocalDate.of(2026, 12, 15), null);
        assertTrue(ConsultaVencidos.listarVencidos(List.of(p), HOY).isEmpty());
    }
}
