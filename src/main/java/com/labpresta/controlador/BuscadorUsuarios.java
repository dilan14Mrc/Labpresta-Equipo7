package com.labpresta.controlador;

import com.labpresta.modelo.Usuario;
import java.text.Normalizer;

public class BuscadorUsuarios {

    public static boolean coincide(Usuario usuario, String texto) {
        String filtro = normalizar(texto);
        for (String palabra : normalizar(usuario.getNombreCompleto()).split("\\s+")) {
            if (palabra.startsWith(filtro)) {
                return true;
            }
        }
        return false;
    }
    private static String normalizar(String texto) {
    if (texto == null) {
        return "";
    }
    String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "");
    return sinTildes.toLowerCase();
    }
}