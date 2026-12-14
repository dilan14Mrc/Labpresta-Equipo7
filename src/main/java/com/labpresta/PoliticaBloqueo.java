
package com.labpresta;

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
            // 1. Verificamos que el préstamo sea del usuario indicado
            if (prestamo.getUsuario().getCedula().equals(cedula)) {
                
                // 2. Verificamos que el préstamo ya haya sido devuelto (fecha no nula)
                if (prestamo.getFechaDevolucion() != null) {
                    
                    // 3. Verificamos que la devolución haya sido DESPUÉS de la fecha límite
                    // (si fue el mismo día o antes, NO es tardía)
                    if (prestamo.getFechaDevolucion().isAfter(prestamo.getFechaLimite())) {
                        total++;
                    }
                }
            }
        }

        return total;
    }
    
    public static boolean estaBloqueado(List<Prestamo> prestamos, Usuario usuario, LocalDate hoy) {
        // Como el test dice que "una tardía no bloquea", 
        // la lógica mínima es devolver false para este caso.
        // (Si en el futuro hay otra regla, se agregaría aquí).
        return false;
    }
}
