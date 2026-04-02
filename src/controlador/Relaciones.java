package controlador;

import modelo.Procesos;
import modelo.DAO.ClienteDAO;
import modelo.DAO.CompraDAO;
import vista.VentanaAdmin;
import vista.VentanaLogin;
import vista.VentanaPrincipal;

/**
 * Relaciones — ensamblador del sistema.
 *
 * ES EL UNICO LUGAR donde se usa "new" para crear instancias.
 * Conecta todas las capas mediante inyeccion de dependencias (setters).
 *
 * Orden obligatorio:
 *   1. Crear instancias de Modelo
 *   2. Crear instancias de Vista
 *   3. Crear el Coordinador
 *   4. Inyectar modelo en coordinador
 *   5. Inyectar vistas en coordinador
 *   6. Inyectar coordinador en vistas
 *   7. setVisible(true) al final — SIEMPRE el ultimo paso
 */
public class Relaciones {

    public Relaciones() {

        // ── 1. MODELO ─────────────────────────────────────────────────────────
        Procesos   procesos   = new Procesos();
        ClienteDAO clienteDAO = new ClienteDAO();
        CompraDAO  compraDAO  = new CompraDAO();

        // ── 2. VISTAS ─────────────────────────────────────────────────────────
        VentanaLogin      ventanaLogin      = new VentanaLogin();
        VentanaAdmin      ventanaAdmin      = new VentanaAdmin();
        VentanaPrincipal  ventanaPrincipal  = new VentanaPrincipal();

        // ── 3. COORDINADOR ────────────────────────────────────────────────────
        Coordinador coordinador = new Coordinador();

        // ── 4. INYECTAR MODELO EN COORDINADOR ────────────────────────────────
        coordinador.setProcesos  (procesos);
        coordinador.setClienteDAO(clienteDAO);
        coordinador.setCompraDAO (compraDAO);

        // ── 5. INYECTAR VISTAS EN COORDINADOR ────────────────────────────────
        coordinador.setVentanaLogin     (ventanaLogin);
        coordinador.setVentanaAdmin     (ventanaAdmin);
        coordinador.setVentanaPrincipal (ventanaPrincipal);

        // ── 6. INYECTAR COORDINADOR EN VISTAS ────────────────────────────────
        ventanaLogin    .setCoordinador(coordinador);
        ventanaAdmin    .setCoordinador(coordinador);
        ventanaPrincipal.setCoordinador(coordinador);

        // ── 7. MOSTRAR SOLO LA VENTANA DE LOGIN AL INICIO ─────────────────────
        ventanaLogin.setVisible(true);  // setVisible SIEMPRE al final de Relaciones
    }
}
