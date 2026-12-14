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
    public void cp3_devueltoTardeNoAparece() {
        Equipo equipo = DatosPrueba.equipo("LAP-01");
        Usuario usuario = DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567");
        Prestamo devueltoTarde = DatosPrueba.prestamo(
                equipo, usuario, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 11));

        List<Prestamo> resultado = ConsultaVencidos.listarVencidos(List.of(devueltoTarde), HOY);

        assertTrue(resultado.isEmpty());
    }
}
