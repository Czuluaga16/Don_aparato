package modelo.DAO;

import modelo.conexion.ConexionBD;
import modelo.dto.ClienteDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ClienteDAO — unico punto de acceso a la tabla "clientes" en MySQL.
 *
 * Metodos disponibles:
 *   login()      → valida credenciales, retorna ClienteDTO o null
 *   listar()     → todos los clientes con rol='cliente'
 *   insertar()   → INSERT nuevo cliente
 *   actualizar() → UPDATE cliente existente por id
 *   eliminar()   → DELETE por id
 *
 * REGLA: Este DAO nunca habla con la Vista. Solo recibe/devuelve DTOs.
 */
public class ClienteDAO {

    // ── LOGIN ──────────────────────────────────────────────────────────────────

    /**
     * Busca un cliente por usuario + contrasena.
     * @return ClienteDTO si las credenciales son correctas, null si no existe.
     */
    public ClienteDTO login(String usuario, String contrasena) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE usuario = ? AND contrasena = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, contrasena);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapear(rs);
            }
        }
        return null; // credenciales incorrectas
    }

    // ── LISTAR TODOS ───────────────────────────────────────────────────────────

    /**
     * Retorna todos los clientes (rol = 'cliente'), ordenados por nombre.
     */
    public List<ClienteDTO> listar() throws SQLException {
        List<ClienteDTO> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE rol = 'cliente' ORDER BY nombre ASC";
        try (Connection con = ConexionBD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── INSERTAR ───────────────────────────────────────────────────────────────

    /**
     * Inserta un nuevo cliente con rol = 'cliente'.
     */
    public void insertar(ClienteDTO c) throws SQLException {
        String sql = "INSERT INTO clientes "
                   + "(nombre, apellido, edad, telefono, tipo, usuario, contrasena, rol) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, 'cliente')";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setInt   (3, c.getEdad());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getTipo());       // puede ser null
            ps.setString(6, c.getUsuario());
            ps.setString(7, c.getContrasena());
            ps.executeUpdate();
        }
    }

    // ── ACTUALIZAR ─────────────────────────────────────────────────────────────

    /**
     * Actualiza nombre, apellido, edad, telefono, tipo, usuario y contrasena
     * del cliente identificado por su id.
     */
    public void actualizar(ClienteDTO c) throws SQLException {
        String sql = "UPDATE clientes "
                   + "SET nombre=?, apellido=?, edad=?, telefono=?, tipo=?, "
                   + "    usuario=?, contrasena=? "
                   + "WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setInt   (3, c.getEdad());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getTipo());
            ps.setString(6, c.getUsuario());
            ps.setString(7, c.getContrasena());
            ps.setInt   (8, c.getId());
            ps.executeUpdate();
        }
    }

    // ── ELIMINAR ───────────────────────────────────────────────────────────────

    /**
     * Elimina el cliente con el id dado.
     * NOTA: eliminar tambien borrara las compras asociadas
     *       si la tabla compras tiene ON DELETE CASCADE.
     */
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id = ?";
        try (Connection con = ConexionBD.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // ── MAPPER PRIVADO ─────────────────────────────────────────────────────────

    /**
     * Convierte una fila de ResultSet en un ClienteDTO.
     * Metodo privado — solo lo usan los metodos de este DAO.
     */
    private ClienteDTO mapear(ResultSet rs) throws SQLException {
        ClienteDTO c = new ClienteDTO();
        c.setId         (rs.getInt   ("id"));
        c.setNombre     (rs.getString("nombre"));
        c.setApellido   (rs.getString("apellido"));
        c.setEdad       (rs.getInt   ("edad"));
        c.setTelefono   (rs.getString("telefono"));
        c.setTipo       (rs.getString("tipo"));       // puede ser null
        c.setUsuario    (rs.getString("usuario"));
        c.setContrasena (rs.getString("contrasena"));
        c.setRol        (rs.getString("rol"));
        return c;
    }
}
