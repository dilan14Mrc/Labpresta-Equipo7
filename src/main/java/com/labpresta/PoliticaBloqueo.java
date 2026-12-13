
package com.labpresta;

import com.labpresta.modelo.Prestamo;
import java.util.List;

public class PoliticaBloqueo {

    public static final int MAX_TARDIAS = 2;
    public static final int DIAS_BLOQUEO = 7;

    public int contarTardias(List<Prestamo> prestamos, String cedula) {
        int total = 0;

        for (Prestamo prestamo : prestamos) {
            if (prestamo.getFechaDevolucion() != null) {
                total++;
            }
        }

        return total;
    }
}
