package com.labpresta.controlador;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.labpresta.DatosPrueba;
import com.labpresta.modelo.Usuario;
import java.util.List;
import org.junit.jupiter.api.Test;

public class BuscadorUsuariosTest {

    private final Usuario ana = DatosPrueba.usuario("1700000001", "Ana Pérez", "0991234567");
    private final Usuario joana = DatosPrueba.usuario("1700000002", "Joana Mora", "0991234567");
    private final Usuario mariana = DatosPrueba.usuario("1700000003", "Mariana Torres", "0991234567");
    private final Usuario luis = DatosPrueba.usuario("1700000004", "Luis Andrade", "0991234567");
    private final Usuario pedro = DatosPrueba.usuario("1700000005", "Pedro Cevallos", "0991234567");

    @Test
    public void cp1_anSoloPalabrasQueEmpiezanConAn() {
        assertTrue(BuscadorUsuarios.coincide(ana, "an"));
        assertTrue(BuscadorUsuarios.coincide(luis, "an"));
        assertFalse(BuscadorUsuarios.coincide(joana, "an"));
        assertFalse(BuscadorUsuarios.coincide(mariana, "an"));
        assertFalse(BuscadorUsuarios.coincide(pedro, "an"));
    }
    
    @Test
    public void cp2_moApellidoYPeNombre() {
        assertTrue(BuscadorUsuarios.coincide(joana, "mo"));
        assertTrue(BuscadorUsuarios.coincide(pedro, "pe"));
        assertFalse(BuscadorUsuarios.coincide(luis, "pe"));
        assertFalse(BuscadorUsuarios.coincide(mariana, "mo"));
    }
    
    @Test
    public void cp3_naEnMedioOAlFinalNoCoincide() {
        for (Usuario u : List.of(ana, joana, mariana, luis, pedro)) {
            assertFalse(BuscadorUsuarios.coincide(u, "na"));
        }
    }
    
    @Test
    public void cp4_mayusculasYTildesNoImportan() {
        assertTrue(BuscadorUsuarios.coincide(ana, "PÉR"));
        assertTrue(BuscadorUsuarios.coincide(ana, "per"));
}
    @Test
    public void cp5_cadaPalabraEmpiezaUnaPalabraDelNombre() {
        assertTrue(BuscadorUsuarios.coincide(ana, "ana pe"));
        assertFalse(BuscadorUsuarios.coincide(ana, "ana mo"));
        assertFalse(BuscadorUsuarios.coincide(joana, "ana mo"));
    }
    @Test
    public void cp6_cedulaCoincidePorElInicio() {
        assertTrue(BuscadorUsuarios.coincide(luis, "1700000004"));
        assertFalse(BuscadorUsuarios.coincide(luis, "0004"));
    }
    
    @Test
    public void cp7_textoVacioMuestraTodos() {
        assertTrue(BuscadorUsuarios.coincide(ana, ""));
        assertTrue(BuscadorUsuarios.coincide(joana, ""));
        assertTrue(BuscadorUsuarios.coincide(mariana, ""));
        assertTrue(BuscadorUsuarios.coincide(luis, ""));
        assertTrue(BuscadorUsuarios.coincide(pedro, ""));
    }
}