
package com.labpresta.controlador;

import com.labpresta.modelo.Prestamo;
import com.labpresta.modelo.Usuario;
import java.time.LocalDate;
import java.util.List;

public class PoliticaBloqueo {

    public static final int MAX_TARDIAS = 2;
    public static final int DIAS_BLOQUEO = 7;

    public int contarTardias(List<Prestamo> prestamos, String cedula) {
        int total = 0;

        for (Prestamo prestamo : prestamos) {
            if (prestamo.getUsuario().getCedula().trim().equals(cedula.trim())) {

                if (prestamo.getFechaDevolucion() != null) {

                    if (prestamo.getFechaDevolucion().isAfter(prestamo.getFechaLimite())) {
                        total++;
                    }
                }
            }
        }

        return total;
    }

    public static LocalDate fechaDesbloqueo(List<Prestamo> prestamos, Usuario usuario) {
        int total = 0;
        LocalDate ultimaTardia = null;

        for (Prestamo prestamo : prestamos) {
            if (prestamo.getUsuario().getCedula().trim().equals(usuario.getCedula().trim())
                    && prestamo.getFechaDevolucion() != null
                    && prestamo.getFechaDevolucion().isAfter(prestamo.getFechaLimite())) {

                total++;

                if (ultimaTardia == null
                        || prestamo.getFechaDevolucion().isAfter(ultimaTardia)) {
                    ultimaTardia = prestamo.getFechaDevolucion();
                }
            }
        }

        if (total < MAX_TARDIAS) {
            return null;
        }

        return ultimaTardia.plusDays(DIAS_BLOQUEO);
    }

    public static boolean estaBloqueado(List<Prestamo> prestamos, Usuario usuario, LocalDate hoy) {
        LocalDate desbloqueo = fechaDesbloqueo(prestamos, usuario);

        return desbloqueo != null && hoy.isBefore(desbloqueo);
    }
}
