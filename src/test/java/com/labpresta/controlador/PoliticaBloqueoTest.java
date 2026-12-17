package com.labpresta.controlador;

import com.labpresta.controlador.PoliticaBloqueo;
import com.labpresta.modelo.*;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import com.labpresta.RepositorioMemoria;

public class PoliticaBloqueoTest {

    @Test
    void cp1_devolucionDespuesDelLimiteEsTardia() {
        // 1. Datos del CP1 (Hoy 12/12/2026, Límite 10/12, Devuelto 11/12)
        LocalDate fechaPrestamo = LocalDate.of(2026, 12, 9);
        LocalDate fechaLimite = LocalDate.of(2026, 12, 10);
        LocalDate fechaDevolucion = LocalDate.of(2026, 12, 11);
        
        Equipo equipo = new Equipo("LAP-01", TipoEquipo.LAPTOP, "Laptop", new Prestado());
        Usuario usuario = new Usuario("1700000001", "Ana Pérez", TipoUsuario.ESTUDIANTE, "0991234567");
        
        // Creamos un préstamo que ya fue devuelto (fechaDevolucion no es null)
        Prestamo prestamo = new Prestamo(equipo, usuario, fechaPrestamo, fechaLimite, fechaDevolucion);
        List<Prestamo> prestamos = List.of(prestamo);
        
        // 2. Llamamos a la clase NUEVA (que aún no existe)
        PoliticaBloqueo politica = new PoliticaBloqueo();
        
        // 3. Esperamos que cuente 1 devolución tardía
        int tardias = politica.contarTardias(prestamos, usuario.getCedula());
        
        assertEquals(1, tardias);
    }
    
    @Test
void cp2_devolverElMismoDiaNoEsTardia() {

    LocalDate fechaPrestamo = LocalDate.of(2026, 12, 9);
    LocalDate fechaLimite = LocalDate.of(2026, 12, 10);
    LocalDate fechaDevolucion = LocalDate.of(2026, 12, 10);

    Equipo equipo = new Equipo(
        "LAP-02", TipoEquipo.LAPTOP, "Laptop", new Prestado()
    );

    Usuario usuario = new Usuario(
        "1700000001", "Ana Pérez",
        TipoUsuario.ESTUDIANTE, "0991234567"
    );

    Prestamo prestamo = new Prestamo(
        equipo, usuario, fechaPrestamo,
        fechaLimite, fechaDevolucion
    );

    List<Prestamo> prestamos = List.of(prestamo);

    PoliticaBloqueo politica = new PoliticaBloqueo();

    int tardias = politica.contarTardias(
        prestamos, usuario.getCedula()
    );

    assertEquals(0, tardias);
}
    @Test
    void cp10_sinDevolverNoCuentaComoTardia() {
        // 1. Datos: Límite 10/12, sin devolver (fechaDevolucion = null)
        LocalDate fechaPrestamo = LocalDate.of(2026, 12, 9);
        LocalDate fechaLimite = LocalDate.of(2026, 12, 10);
        
        Equipo equipo = new Equipo("LAP-01", TipoEquipo.LAPTOP, "Laptop", new Prestado());
        Usuario usuario = new Usuario("1700000001", "Usuario de prueba", TipoUsuario.ESTUDIANTE, "0991234567");
        
        // 5to parámetro null = sin devolver
        Prestamo prestamo = new Prestamo(equipo, usuario, fechaPrestamo, fechaLimite, null);
        List<Prestamo> prestamos = List.of(prestamo);
        
        // 2. Ejecutar
        PoliticaBloqueo politica = new PoliticaBloqueo();
        int tardias = politica.contarTardias(prestamos, usuario.getCedula());
        
        // 3. Comprobar que es 0 (no cuenta como tardía)
        assertEquals(0, tardias);
    }
    
    @Test
    void cp3_unaTardiaNoBloquea() {

        LocalDate fechaPrestamo = LocalDate.of(2026, 12, 7);
        LocalDate fechaLimite = LocalDate.of(2026, 12, 8);
        LocalDate fechaDevolucion = LocalDate.of(2026, 12, 10);

        LocalDate hoy = LocalDate.of(2026, 12, 11);

        Equipo equipo = new Equipo(
            "LAP-03", TipoEquipo.LAPTOP, "Laptop", new Prestado()
        );

        Usuario usuario = new Usuario(
            "1700000001", "Ana Pérez",
            TipoUsuario.ESTUDIANTE, "0991234567"
        );

        Prestamo prestamo = new Prestamo(
            equipo, usuario, fechaPrestamo,
            fechaLimite, fechaDevolucion
        );

        List<Prestamo> prestamos = List.of(prestamo);

        assertFalse(
            PoliticaBloqueo.estaBloqueado(prestamos, usuario, hoy)
        );
    }
    
         @Test
    void cp4_dosTardiasBloqueanSieteDias() {
        // 1. Datos: Hoy es 12/12/2026
        LocalDate hoy = LocalDate.of(2026, 12, 12);
        
        Equipo eq1 = new Equipo("LAP-01", TipoEquipo.LAPTOP, "Laptop 1", new Prestado());
        Equipo eq2 = new Equipo("LAP-02", TipoEquipo.LAPTOP, "Laptop 2", new Prestado());
        Usuario usuario = new Usuario("1700000001", "Usuario Prueba", TipoUsuario.ESTUDIANTE, "0991234567");

        // Primer atraso: Límite 04/12, devuelto el 05/12
        Prestamo p1 = new Prestamo(eq1, usuario, LocalDate.of(2026, 12, 1), 
                LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 5));

        // Segundo atraso (el más reciente): Límite 08/12, devuelto el 10/12
        Prestamo p2 = new Prestamo(eq2, usuario, LocalDate.of(2026, 12, 5), 
                LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 10));

        List<Prestamo> prestamos = List.of(p1, p2);

        // 2. Ejecutar la política
        PoliticaBloqueo politica = new PoliticaBloqueo();
        
        // Pasamos el objeto 'usuario', no la cédula
        boolean bloqueado = politica.estaBloqueado(prestamos, usuario, hoy);
        
        // Y la fecha de desbloqueo también recibe el objeto 'usuario'
        LocalDate fechaDesbloqueo = politica.fechaDesbloqueo(prestamos, usuario);

        // 3. Comprobar resultados
        assertTrue(bloqueado, "El usuario deberia estar bloqueado por tener 2 tardias");
        assertEquals(LocalDate.of(2026, 12, 17), fechaDesbloqueo, "La fecha de desbloqueo debe ser 17/12");
    }
    
@Test
void cp5_diaDieciseisSigueBloqueado() {

    LocalDate hoy = LocalDate.of(2026, 12, 16);

    Equipo eq1 = new Equipo(
        "LAP-01", TipoEquipo.LAPTOP, "Laptop 1", new Prestado()
    );

    Equipo eq2 = new Equipo(
        "LAP-02", TipoEquipo.LAPTOP, "Laptop 2", new Prestado()
    );

    Usuario usuario = new Usuario(
        "1700000001", "Usuario Prueba",
        TipoUsuario.ESTUDIANTE, "0991234567"
    );

    // Primera devolución tardía
    Prestamo p1 = new Prestamo(
        eq1, usuario,
        LocalDate.of(2026, 12, 1),
        LocalDate.of(2026, 12, 4),
        LocalDate.of(2026, 12, 5)
    );

    // Segunda devolución tardía
    Prestamo p2 = new Prestamo(
        eq2, usuario,
        LocalDate.of(2026, 12, 5),
        LocalDate.of(2026, 12, 8),
        LocalDate.of(2026, 12, 10)
    );

    List<Prestamo> prestamos = List.of(p1, p2);

    // El día 16 todavía debe estar bloqueado
    assertTrue(
        PoliticaBloqueo.estaBloqueado(prestamos, usuario, hoy),
        "El usuario debe seguir bloqueado el 16/12/2026"
    );
}
     @Test
    void cp6_diaDiecisieteYaNoEstaBloqueado() {
        // Datos: Mismos datos de CP4, pero hoy es 17/12/2026
        LocalDate hoy = LocalDate.of(2026, 12, 17);
        
        Equipo eq1 = new Equipo("LAP-01", TipoEquipo.LAPTOP, "Laptop 1", new Prestado());
        Equipo eq2 = new Equipo("LAP-02", TipoEquipo.LAPTOP, "Laptop 2", new Prestado());
        Usuario usuario = new Usuario("1700000001", "Usuario Prueba", TipoUsuario.ESTUDIANTE, "0991234567");

        // Primer atraso: Límite 04/12, devuelto el 05/12
        Prestamo p1 = new Prestamo(eq1, usuario, LocalDate.of(2026, 12, 1), 
                LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 5));

        // Segundo atraso (el más reciente): Límite 08/12, devuelto el 10/12
        Prestamo p2 = new Prestamo(eq2, usuario, LocalDate.of(2026, 12, 5), 
                LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 10));

        List<Prestamo> prestamos = List.of(p1, p2);

        PoliticaBloqueo politica = new PoliticaBloqueo();
        
        // HOY ES 17/12 -> Ya NO debe estar bloqueado (el desbloqueo era el 17/12)
        boolean bloqueado = politica.estaBloqueado(prestamos, usuario, hoy);

        assertFalse(bloqueado, "El usuario ya no deberia estar bloqueado el dia 17");
    }
    
    

@Test
void cp7_tresTardiasCuentaDesdeLaUltima() {

    LocalDate hoy = LocalDate.of(2026, 12, 15);

    Equipo eq1 = new Equipo(
        "LAP-01", TipoEquipo.LAPTOP, "Laptop 1", new Prestado()
    );

    Equipo eq2 = new Equipo(
        "LAP-02", TipoEquipo.LAPTOP, "Laptop 2", new Prestado()
    );

    Equipo eq3 = new Equipo(
        "LAP-03", TipoEquipo.LAPTOP, "Laptop 3", new Prestado()
    );

    Usuario usuario = new Usuario(
        "1700000001", "Usuario Prueba",
        TipoUsuario.ESTUDIANTE, "0991234567"
    );

    // Primera devolución tardía: 05/12
    Prestamo p1 = new Prestamo(
        eq1, usuario,
        LocalDate.of(2026, 12, 1),
        LocalDate.of(2026, 12, 4),
        LocalDate.of(2026, 12, 5)
    );

    // Segunda devolución tardía: 10/12
    Prestamo p2 = new Prestamo(
        eq2, usuario,
        LocalDate.of(2026, 12, 5),
        LocalDate.of(2026, 12, 8),
        LocalDate.of(2026, 12, 10)
    );

    // Tercera devolución tardía: 12/12
    Prestamo p3 = new Prestamo(
        eq3, usuario,
        LocalDate.of(2026, 12, 10),
        LocalDate.of(2026, 12, 11),
        LocalDate.of(2026, 12, 12)
    );

    List<Prestamo> prestamos = List.of(p1, p2, p3);

    LocalDate fechaDesbloqueo =
        PoliticaBloqueo.fechaDesbloqueo(prestamos, usuario);

    assertEquals(
        LocalDate.of(2026, 12, 19),
        fechaDesbloqueo,
        "El desbloqueo debe calcularse desde la ultima devolucion tardia"
    );

    assertTrue(
        PoliticaBloqueo.estaBloqueado(prestamos, usuario, hoy),
        "El usuario debe seguir bloqueado el 15/12/2026"
    );
}

@Test
void cp11_soloCuentanLasDevolucionesPropias() {
    // Datos: Hoy es 12/12/2026
    LocalDate hoy = LocalDate.of(2026, 12, 12);

    // Usuario evaluado, sin devoluciones tardias
    Usuario usuarioEvaluado = new Usuario("1700000001", "Ana Perez", TipoUsuario.ESTUDIANTE, "0991234567");

    // Otro usuario con 2 devoluciones tardias
    Usuario otroUsuario = new Usuario("1700000002", "Joana Mora", TipoUsuario.ESTUDIANTE, "0987654321");

    Equipo eq1 = new Equipo("LAP-01", TipoEquipo.LAPTOP, "Laptop 1", new Prestado());
    Equipo eq2 = new Equipo("LAP-02", TipoEquipo.LAPTOP, "Laptop 2", new Prestado());

    // Prestamos del otro usuario
    Prestamo p1 = new Prestamo(eq1, otroUsuario, LocalDate.of(2026, 12, 1),
            LocalDate.of(2026, 12, 4), LocalDate.of(2026, 12, 5));

    Prestamo p2 = new Prestamo(eq2, otroUsuario, LocalDate.of(2026, 12, 5),
            LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 10));

    List<Prestamo> prestamos = List.of(p1, p2);

    // Ejecutar la politica para el usuario evaluado
    PoliticaBloqueo politica = new PoliticaBloqueo();
    int tardias = politica.contarTardias(prestamos, usuarioEvaluado.getCedula());

    // El usuario evaluado no tiene tardias
    assertEquals(0, tardias, "No debe contar las devoluciones tardias de otro usuario");

    // El usuario evaluado no debe estar bloqueado
    assertFalse(politica.estaBloqueado(prestamos, usuarioEvaluado, hoy),
            "Este usuario no esta bloqueado");
}

        @Test
    void cp9_usuarioSinAtrasosPrestaYDevuelve() {
        LocalDate hoy = LocalDate.of(2026, 12, 12);
        String cedula = "1700000001";

        Usuario usuario = new Usuario(cedula, "Ana Pérez", TipoUsuario.ESTUDIANTE, "0991234567");
        Equipo equipo = new Equipo("LAP-01", TipoEquipo.LAPTOP, "Laptop", new Disponible());

        RepositorioMemoria<Equipo> repoEquipos = new RepositorioMemoria<>(Equipo::getCodigo);
        RepositorioMemoria<Usuario> repoUsuarios = new RepositorioMemoria<>(Usuario::getCedula);
        RepositorioMemoria<Prestamo> repoPrestamos = new RepositorioMemoria<>(p -> p.getEquipo().getCodigo());

        repoEquipos.guardar(equipo);
        repoUsuarios.guardar(usuario);

        ControladorPrestamos controlador = new ControladorPrestamos(null, repoEquipos, repoUsuarios, repoPrestamos);

        // Debe poder prestar sin problemas (usuario sin atrasos)
        Prestamo prestamo = controlador.prestar(cedula, "LAP-01", hoy, hoy);
        assertNotNull(prestamo, "El préstamo debe registrarse");

        // El equipo debe quedar en estado Prestado
        assertTrue(repoEquipos.buscar("LAP-01").getEstado() instanceof Prestado);

        // No debe estar bloqueado (no tiene atrasos)
        PoliticaBloqueo politica = new PoliticaBloqueo();
        assertFalse(politica.estaBloqueado(repoPrestamos.listar(), usuario, hoy));
    }
}