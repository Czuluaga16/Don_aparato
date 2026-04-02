package modelo.DAO;

import modelo.conexion.ConexionBD;
import modelo.dto.CompraDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CompraDAO — acceso a la tabla "compras" en MySQL.
 *
 * Metodos:
 *   registrar()         → INSERT nueva compra
 *   listarPorCliente()  → SELECT historial de un cliente
 */
public class CompraDAO {

    // ── REGISTRAR COMPRA ───────────────────────────────────────────────────────

    /**
     * Guarda una compra nueva en la base de datos.
     * La fecha la asigna automaticamente MySQL con DEFAULT CURRENT_TIMESTAMP.
     */
    public void registrar(CompraDTO c) throws SQLException {
        String sql = "INSERT INTO compras "
                   + "(cliente_id, producto, valor_unitario, cantidad, "
                   + " total_bruto, descuento, total_final) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt   (1, c.getClienteId());
            ps.setString(2, c.getProducto());
            ps.setDouble(3, c.getValorUnitario());
            ps.setInt   (4, c.getCantidad());
            ps.setDouble(5, c.getTotalBruto());
            ps.setDouble(6, c.getDescuento());
            ps.setDouble(7, c.getTotalFinal());
            ps.executeUpdate();
        }
    }

    // ── HISTORIAL POR CLIENTE ──────────────────────────────────────────────────

    /**
     * Retorna todas las compras de un cliente, de la mas reciente a la mas antigua.
     */
    public List<CompraDTO> listarPorCliente(int clienteId) throws SQLException {
        List<CompraDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM compras WHERE cliente_id = ? ORDER BY fecha DESC";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                CompraDTO c = new CompraDTO();
                c.setId            (rs.getInt   ("id"));
                c.setClienteId     (rs.getInt   ("cliente_id"));
                c.setProducto      (rs.getString("producto"));
                c.setValorUnitario (rs.getDouble("valor_unitario"));
                c.setCantidad      (rs.getInt   ("cantidad"));
                c.setTotalBruto    (rs.getDouble("total_bruto"));
                c.setDescuento     (rs.getDouble("descuento"));
                c.setTotalFinal    (rs.getDouble("total_final"));
                c.setFecha         (rs.getString("fecha"));
                lista.add(c);
            }
        }
        return lista;
    }
}
