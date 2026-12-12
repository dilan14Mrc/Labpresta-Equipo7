package com.labpresta;

import com.labpresta.modelo.*;
import java.time.LocalDate;

public class DatosPrueba {
    public static Usuario usuario(String cedula, String nombre, String telefono) {
        return new Usuario(cedula, nombre, TipoUsuario.ESTUDIANTE, telefono);
    }

    public static Equipo equipo(String codigo) {
        return new Equipo(codigo, TipoEquipo.LAPTOP, "Equipo " + codigo, new Disponible());
    }

    // devolucion = null significa "sin devolver"
    public static Prestamo prestamo(Equipo e, Usuario u, LocalDate limite, LocalDate devolucion) {
        return new Prestamo(e, u, limite.minusDays(3), limite, devolucion);
    }
}