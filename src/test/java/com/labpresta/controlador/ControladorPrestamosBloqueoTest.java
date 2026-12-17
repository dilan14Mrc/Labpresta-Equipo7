
package com.labpresta.controlador;

import com.labpresta.RepositorioMemoria;
import com.labpresta.modelo.*;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ControladorPrestamosBloqueoTest {

    @Test
    void cp8_prestamoRechazadoAUsuarioBloqueado() {

        LocalDate hoy = LocalDate.of(2026, 12, 12);

        Usuario usuario = new Usuario(
            "1700000001",
            "Ana Perez",
            TipoUsuario.ESTUDIANTE,
            "0991234567"
        );

        Equipo equipoDisponible = new Equipo(
            "LAP-01",
            TipoEquipo.LAPTOP,
            "Laptop disponible",
            new Disponible()
        );

        Equipo eq1 = new Equipo(
            "LAP-02",
            TipoEquipo.LAPTOP,
            "Laptop 2",
            new Prestado()
        );

        Equipo eq2 = new Equipo(
            "LAP-03",
            TipoEquipo.LAPTOP,
            "Laptop 3",
            new Prestado()
        );

        // Dos devoluciones tardias del usuario
        Prestamo p1 = new Prestamo(
            eq1, usuario,
            LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 4),
            LocalDate.of(2026, 12, 5)
        );

        Prestamo p2 = new Prestamo(
            eq2, usuario,
            LocalDate.of(2026, 12, 5),
            LocalDate.of(2026, 12, 8),
            LocalDate.of(2026, 12, 10)
        );

        // Repositorios en memoria
        RepositorioMemoria<Equipo> repositorioEquipos =
            new RepositorioMemoria<>(Equipo::getCodigo);

        RepositorioMemoria<Usuario> repositorioUsuarios =
            new RepositorioMemoria<>(Usuario::getCedula);

        RepositorioMemoria<Prestamo> repositorioPrestamos =
            new RepositorioMemoria<>(
                p -> p.getEquipo().getCodigo()
            );

        repositorioEquipos.guardar(equipoDisponible);
        repositorioUsuarios.guardar(usuario);

        repositorioPrestamos.guardar(p1);
        repositorioPrestamos.guardar(p2);

        int prestamosAntes = repositorioPrestamos.listar().size();

        // Controlador sin vista
        ControladorPrestamos controlador =
            new ControladorPrestamos(
                null,
                repositorioEquipos,
                repositorioUsuarios,
                repositorioPrestamos
            );

        // Intentar prestar a un usuario bloqueado
        IllegalArgumentException excepcion = assertThrows(
            IllegalArgumentException.class,
            () -> controlador.prestar(
                usuario.getCedula(),
                equipoDisponible.getCodigo(),
                hoy,
                hoy
            )
        );

        // Comprobar el motivo y la fecha de desbloqueo
        assertTrue(
            excepcion.getMessage().contains("17/12/2026")
        );

        // El equipo debe continuar Disponible
        assertTrue(
            repositorioEquipos.buscar("LAP-01")
                .getEstado() instanceof Disponible
        );

        // No debe registrarse un nuevo prestamo
        assertEquals(
            prestamosAntes,
            repositorioPrestamos.listar().size()
        );
    }
}
