package com.labpresta.controlador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.labpresta.DatosPrueba;
import com.labpresta.RepositorioMemoria;
import com.labpresta.modelo.Usuario;
import org.junit.jupiter.api.Test;

public class ControladorUsuariosBusquedaTest {

    @Test
    public void cp8_cedulaPorElMedioNoApareceEnLaLista() {
        RepositorioMemoria<Usuario> repositorio = new RepositorioMemoria<>(Usuario::getCedula);
        repositorio.guardar(DatosPrueba.usuario("1700000004", "Pedro Cevallos", "0991234567"));
        repositorio.guardar(DatosPrueba.usuario("1700000005", "Ana Salazar", "0991234567"));
        ControladorUsuarios controlador = new ControladorUsuarios(repositorio, new ValidadorUsuario());

        assertTrue(controlador.buscar("0004").isEmpty());
        assertEquals(1, controlador.buscar("1700000004").size());
        assertEquals(2, controlador.buscar("").size());
    }
}