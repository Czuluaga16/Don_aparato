package vista;

import controlador.Coordinador;
import modelo.dto.ClienteDTO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * VentanaAdmin — panel exclusivo del administrador.
 *
 * Contiene:
 *   - JTable con todos los clientes registrados
 *   - Formulario para registrar / actualizar clientes
 *   - Botones: Registrar, Actualizar, Eliminar, Cerrar Sesion
 *
 * Al hacer clic en una fila de la tabla, el formulario se autocarga
 * con los datos del cliente seleccionado.
 */
public class VentanaAdmin extends JFrame implements ActionListener {

    private Coordinador coordinador;

    // ── Tabla ─────────────────────────────────────────────────────────────────
    private DefaultTableModel modeloTabla;
    private JTable            tabla;

    // ── Formulario ────────────────────────────────────────────────────────────
    private JTextField     txtNombre, txtApellido, txtEdad, txtTelefono;
    private JTextField     txtUsuario, txtContrasena;
    private JComboBox<String> cmbTipo;

    // ── Botones ───────────────────────────────────────────────────────────────
    private JButton btnRegistrar, btnActualizar, btnEliminar, btnCerrarSesion;

    // ── Estado interno ────────────────────────────────────────────────────────
    private int idSeleccionado = -1;

    public void setCoordinador(Coordinador c) { this.coordinador = c; }

    public VentanaAdmin() {
        setTitle("DON APARATO — Panel Administrador");
        setSize(960, 620);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));
        setLocationRelativeTo(null);
        iniciarComponentes();
    }

    private void iniciarComponentes() {

        // ── PANEL NORTE: titulo ────────────────────────────────────────────────
        JPanel pnlTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        pnlTitulo.setBackground(new Color(30, 80, 160));

        JLabel lblTitulo = new JLabel("Panel Administrador — Gestion de Clientes");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitulo.setForeground(Color.WHITE);
        pnlTitulo.add(lblTitulo);

        btnCerrarSesion = new JButton("Cerrar Sesion");
        btnCerrarSesion.setBackground(new Color(200, 50, 50));
        btnCerrarSesion.setForeground(Color.WHITE);
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.addActionListener(this);
        pnlTitulo.add(btnCerrarSesion);

        add(pnlTitulo, BorderLayout.NORTH);

        // ── CENTRO: tabla de clientes ─────────────────────────────────────────
        String[] columnas = {"ID", "Nombre", "Apellido", "Edad", "Telefono", "Tipo", "Usuario"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        // Al seleccionar una fila, los datos se cargan en el formulario
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarFilaEnFormulario();
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));
        add(scroll, BorderLayout.CENTER);

        // ── SUR: formulario + botones ─────────────────────────────────────────
        JPanel pnlSur = new JPanel(new BorderLayout());
        pnlSur.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));

        // Campos del formulario en grilla
        JPanel pnlCampos = new JPanel(new GridLayout(2, 8, 8, 6));
        pnlCampos.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        // Fila 1: labels
        pnlCampos.add(new JLabel("Nombre:"));
        pnlCampos.add(new JLabel("Apellido:"));
        pnlCampos.add(new JLabel("Edad:"));
        pnlCampos.add(new JLabel("Telefono:"));
        pnlCampos.add(new JLabel("Tipo:"));
        pnlCampos.add(new JLabel("Usuario:"));
        pnlCampos.add(new JLabel("Contrasena:"));
        pnlCampos.add(new JLabel(""));   // celda vacia

        // Fila 2: campos
        txtNombre     = new JTextField(); pnlCampos.add(txtNombre);
        txtApellido   = new JTextField(); pnlCampos.add(txtApellido);
        txtEdad       = new JTextField(); pnlCampos.add(txtEdad);
        txtTelefono   = new JTextField(); pnlCampos.add(txtTelefono);

        cmbTipo = new JComboBox<>(new String[]{"Sin tipo", "A", "B", "C"});
        pnlCampos.add(cmbTipo);

        txtUsuario    = new JTextField(); pnlCampos.add(txtUsuario);
        txtContrasena = new JTextField(); pnlCampos.add(txtContrasena);
        pnlCampos.add(new JLabel(""));

        pnlSur.add(pnlCampos, BorderLayout.CENTER);

        // Panel de botones
        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));

        btnRegistrar  = crearBoton("Registrar",  new Color(34, 139, 34));
        btnActualizar = crearBoton("Actualizar",  new Color(0, 100, 200));
        btnEliminar   = crearBoton("Eliminar",    new Color(200, 50, 50));

        pnlBotones.add(btnRegistrar);
        pnlBotones.add(btnActualizar);
        pnlBotones.add(btnEliminar);
        pnlSur.add(pnlBotones, BorderLayout.SOUTH);

        add(pnlSur, BorderLayout.SOUTH);
    }

    // ── Carga la fila seleccionada en el formulario ───────────────────────────
    private void cargarFilaEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;

        idSeleccionado = (int) modeloTabla.getValueAt(fila, 0);
        txtNombre  .setText(String.valueOf(modeloTabla.getValueAt(fila, 1)));
        txtApellido.setText(String.valueOf(modeloTabla.getValueAt(fila, 2)));
        txtEdad    .setText(String.valueOf(modeloTabla.getValueAt(fila, 3)));
        txtTelefono.setText(String.valueOf(modeloTabla.getValueAt(fila, 4)));

        Object tipo = modeloTabla.getValueAt(fila, 5);
        cmbTipo.setSelectedItem((tipo != null) ? tipo.toString() : "Sin tipo");

        txtUsuario.setText(String.valueOf(modeloTabla.getValueAt(fila, 6)));
        txtContrasena.setText(""); // no mostramos la contrasena por seguridad
    }

    // ── Carga la lista de clientes en la JTable ───────────────────────────────
    /** Llamado por el Coordinador tras cualquier operacion CRUD. */
    public void cargarTabla(List<ClienteDTO> lista) {
        modeloTabla.setRowCount(0); // limpiar filas anteriores
        for (ClienteDTO c : lista) {
            modeloTabla.addRow(new Object[]{
                c.getId(),
                c.getNombre(),
                c.getApellido(),
                c.getEdad(),
                c.getTelefono(),
                c.getTipo(),        // puede ser null → aparece vacio en la tabla
                c.getUsuario()
            });
        }
        limpiarFormulario();
    }

    // ── Construye un ClienteDTO con los datos del formulario ──────────────────
    private ClienteDTO obtenerClienteDelFormulario() throws NumberFormatException {
        ClienteDTO c = new ClienteDTO();
        c.setId         (idSeleccionado);
        c.setNombre     (txtNombre.getText().trim());
        c.setApellido   (txtApellido.getText().trim());
        c.setEdad       (Integer.parseInt(txtEdad.getText().trim()));
        c.setTelefono   (txtTelefono.getText().trim());
        String tipo = cmbTipo.getSelectedItem().toString();
        c.setTipo       ("Sin tipo".equals(tipo) ? null : tipo);
        c.setUsuario    (txtUsuario.getText().trim());
        c.setContrasena (txtContrasena.getText().trim());
        return c;
    }

    // ── Limpia el formulario y resetea la seleccion ───────────────────────────
    private void limpiarFormulario() {
        idSeleccionado = -1;
        txtNombre.setText("");  txtApellido.setText("");
        txtEdad.setText("");    txtTelefono.setText("");
        txtUsuario.setText(""); txtContrasena.setText("");
        cmbTipo.setSelectedIndex(0);
        tabla.clearSelection();
    }

    // ── ActionListener ────────────────────────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCerrarSesion) {
            coordinador.cerrarSesion();
            return;
        }
        try {
            ClienteDTO c = obtenerClienteDelFormulario();
            if      (e.getSource() == btnRegistrar)  coordinador.registrarCliente(c);
            else if (e.getSource() == btnActualizar)  coordinador.actualizarCliente(c);
            else if (e.getSource() == btnEliminar)    coordinador.eliminarCliente(idSeleccionado);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "La edad debe ser un numero entero.",
                "Dato invalido", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ── Helper: crea un boton con color ───────────────────────────────────────
    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 34));
        btn.addActionListener(this);
        return btn;
    }
}
