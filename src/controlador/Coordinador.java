package controlador;

import modelo.Procesos;
import modelo.DAO.ClienteDAO;
import modelo.DAO.CompraDAO;
import modelo.dto.ClienteDTO;
import modelo.dto.CompraDTO;
import vista.VentanaAdmin;
import vista.VentanaLogin;
import vista.VentanaPrincipal;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 * Coordinador — cerebro del sistema. Orquesta el flujo completo.
 *
 * Responsabilidades:
 *   - Validar datos antes de llamar al modelo
 *   - Llamar a Procesos para calculos
 *   - Llamar a los DAOs para persistencia
 *   - Decidir que ventana mostrar segun el rol
 *   - Mantener la sesion del cliente activo
 *
 * REGLA: El Coordinador es el UNICO que llama a setVisible().
 *        Las vistas no se muestran solas.
 */
public class Coordinador {

    // ── CAPA MODELO ───────────────────────────────────────────────────────────
    private Procesos   procesos;
    private ClienteDAO clienteDAO;
    private CompraDAO  compraDAO;

    // ── VISTAS ────────────────────────────────────────────────────────────────
    private VentanaLogin      ventanaLogin;
    private VentanaAdmin      ventanaAdmin;
    private VentanaPrincipal  ventanaPrincipal;

    // ── SESION ────────────────────────────────────────────────────────────────
    /** Cliente activo tras el login. Permite precargar datos sin re-digitar. */
    private ClienteDTO clienteEnSesion;

    // ── SETTERS DE INYECCION (llamados desde Relaciones) ──────────────────────

    public void setProcesos          (Procesos p)           { this.procesos          = p; }
    public void setClienteDAO        (ClienteDAO d)         { this.clienteDAO        = d; }
    public void setCompraDAO         (CompraDAO d)          { this.compraDAO         = d; }
    public void setVentanaLogin      (VentanaLogin v)       { this.ventanaLogin      = v; }
    public void setVentanaAdmin      (VentanaAdmin v)       { this.ventanaAdmin      = v; }
    public void setVentanaPrincipal  (VentanaPrincipal v)   { this.ventanaPrincipal  = v; }

    // ── LOGIN ─────────────────────────────────────────────────────────────────

    /**
     * Valida credenciales contra BD y redirige segun rol:
     *   admin   → VentanaAdmin  (con tabla de clientes cargada)
     *   cliente → VentanaPrincipal (con datos precargados de sesion)
     */
    public void login(String usuario, String contrasena) {
        if (usuario.trim().isEmpty() || contrasena.trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Usuario y contrasena son obligatorios.",
                "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ClienteDTO c = clienteDAO.login(usuario.trim(), contrasena.trim());
            if (c == null) {
                JOptionPane.showMessageDialog(null,
                    "Usuario o contrasena incorrectos.",
                    "Acceso denegado", JOptionPane.ERROR_MESSAGE);
                return;
            }
            clienteEnSesion = c;
            ventanaLogin.setVisible(false);

            if ("admin".equals(c.getRol())) {
                refrescarTablaClientes();
                ventanaAdmin.setVisible(true);
            } else {
                ventanaPrincipal.cargarDatosCliente(c);
                ventanaPrincipal.setVisible(true);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error de conexion con la BD:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── COMPRA ────────────────────────────────────────────────────────────────

    /**
     * Calcula la compra, la persiste en BD y muestra el resultado en la Vista.
     */
    public void realizarCompra(CompraDTO compra) {
        if (compra.getProducto() == null || compra.getProducto().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "El nombre del producto no puede estar vacio.",
                "Campo obligatorio", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (compra.getValorUnitario() <= 0) {
            JOptionPane.showMessageDialog(null,
                "El valor unitario debe ser mayor a 0.",
                "Valor invalido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (compra.getCantidad() <= 0) {
            JOptionPane.showMessageDialog(null,
                "La cantidad debe ser mayor a 0.",
                "Valor invalido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        compra.setClienteId(clienteEnSesion.getId());
        procesos.calcularCompra(compra, clienteEnSesion);

        try {
            compraDAO.registrar(compra);
            ventanaPrincipal.mostrarResultado(compra, clienteEnSesion);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al guardar la compra:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── HISTORIAL ─────────────────────────────────────────────────────────────

    /**
     * Carga el historial de compras del cliente en sesion y lo muestra.
     */
    public void abrirHistorial() {
        try {
            List<CompraDTO> lista = compraDAO.listarPorCliente(clienteEnSesion.getId());
            ventanaPrincipal.mostrarHistorial(lista);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al cargar el historial:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── CRUD ADMIN ────────────────────────────────────────────────────────────

    /** Registra un nuevo cliente y refresca la tabla del admin. */
    public void registrarCliente(ClienteDTO c) {
        if (!validarCamposCliente(c)) return;
        try {
            clienteDAO.insertar(c);
            refrescarTablaClientes();
            JOptionPane.showMessageDialog(null,
                "Cliente registrado correctamente.",
                "Exito", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al registrar cliente:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Actualiza los datos del cliente seleccionado y refresca la tabla. */
    public void actualizarCliente(ClienteDTO c) {
        if (c.getId() <= 0) {
            JOptionPane.showMessageDialog(null,
                "Selecciona un cliente de la tabla para actualizar.",
                "Sin seleccion", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarCamposCliente(c)) return;
        try {
            clienteDAO.actualizar(c);
            refrescarTablaClientes();
            JOptionPane.showMessageDialog(null,
                "Cliente actualizado correctamente.",
                "Exito", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al actualizar:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Elimina el cliente con el id dado y refresca la tabla. */
    public void eliminarCliente(int id) {
        if (id <= 0) {
            JOptionPane.showMessageDialog(null,
                "Selecciona un cliente de la tabla para eliminar.",
                "Sin seleccion", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(null,
            "Estas seguro de que deseas eliminar este cliente?\n"
          + "Se eliminara tambien su historial de compras.",
            "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            clienteDAO.eliminar(id);
            refrescarTablaClientes();
            JOptionPane.showMessageDialog(null,
                "Cliente eliminado.",
                "Exito", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Error al eliminar:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── CERRAR SESION ─────────────────────────────────────────────────────────

    /** Cierra la sesion activa y vuelve al login. */
    public void cerrarSesion() {
        clienteEnSesion = null;
        ventanaAdmin.setVisible(false);
        ventanaPrincipal.setVisible(false);
        ventanaLogin.limpiar();
        ventanaLogin.setVisible(true);
    }

    // ── HELPERS PRIVADOS ──────────────────────────────────────────────────────

    private void refrescarTablaClientes() throws SQLException {
        ventanaAdmin.cargarTabla(clienteDAO.listar());
    }

    private boolean validarCamposCliente(ClienteDTO c) {
        if (c.getNombre().trim().isEmpty() || c.getApellido().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Nombre y apellido son obligatorios.",
                "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (c.getUsuario().trim().isEmpty() || c.getContrasena().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Usuario y contrasena son obligatorios.",
                "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }
}
