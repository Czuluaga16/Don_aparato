package vista;

import controlador.Coordinador;
import modelo.dto.ClienteDTO;
import modelo.dto.CompraDTO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * VentanaPrincipal — pantalla de compra del cliente.
 *
 * El cliente llega aqui ya autenticado.
 * Sus datos (nombre, tipo) se cargan automaticamente desde la sesion:
 * no necesita volver a digitarlos — comportamiento estilo Mercado Libre.
 *
 * Contiene:
 *   - Seccion de bienvenida con datos del cliente en sesion
 *   - Formulario: producto, valor unitario, cantidad
 *   - Labels de resultado: total bruto, descuento, total final
 *   - Botones: Realizar Compra, Mi Historial, Limpiar, Cerrar Sesion
 */
public class VentanaPrincipal extends JFrame implements ActionListener {

    private Coordinador coordinador;

    // ── Bienvenida ────────────────────────────────────────────────────────────
    private JLabel lblBienvenido;
    private JLabel lblInfoTipo;

    // ── Formulario del producto ───────────────────────────────────────────────
    private JTextField txtProducto;
    private JTextField txtValor;
    private JTextField txtCantidad;

    // ── Labels de resultado ───────────────────────────────────────────────────
    private JLabel lblTotalBruto;
    private JLabel lblDescuento;
    private JLabel lblTotalFinal;

    // ── Botones ───────────────────────────────────────────────────────────────
    private JButton btnComprar;
    private JButton btnHistorial;
    private JButton btnLimpiar;
    private JButton btnCerrarSesion;

    public void setCoordinador(Coordinador c) { this.coordinador = c; }

    public VentanaPrincipal() {
        setTitle("DON APARATO — Realizar Compra");
        setSize(520, 470);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);
        iniciarComponentes();
    }

    private void iniciarComponentes() {

        // ── Banner superior ───────────────────────────────────────────────────
        JPanel pnlBanner = new JPanel(null);
        pnlBanner.setBounds(0, 0, 520, 70);
        pnlBanner.setBackground(new Color(30, 80, 160));

        lblBienvenido = new JLabel("Bienvenido/a");
        lblBienvenido.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblBienvenido.setForeground(Color.WHITE);
        lblBienvenido.setBounds(15, 10, 400, 24);
        pnlBanner.add(lblBienvenido);

        lblInfoTipo = new JLabel("Cargando tipo de cliente...");
        lblInfoTipo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfoTipo.setForeground(new Color(200, 220, 255));
        lblInfoTipo.setBounds(15, 38, 400, 20);
        pnlBanner.add(lblInfoTipo);

        add(pnlBanner);

        // ── Separador ─────────────────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setBounds(20, 78, 480, 2);
        add(sep);

        // ── Formulario del producto ───────────────────────────────────────────
        JLabel lblSeccion = new JLabel("Detalle del producto");
        lblSeccion.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblSeccion.setBounds(20, 88, 200, 22);
        add(lblSeccion);

        JLabel lblProducto = new JLabel("Producto:");
        lblProducto.setBounds(20, 120, 110, 25);
        add(lblProducto);
        txtProducto = new JTextField();
        txtProducto.setBounds(140, 120, 330, 28);
        add(txtProducto);

        JLabel lblValor = new JLabel("Valor unitario ($):");
        lblValor.setBounds(20, 160, 120, 25);
        add(lblValor);
        txtValor = new JTextField();
        txtValor.setBounds(140, 160, 160, 28);
        add(txtValor);

        JLabel lblCantidad = new JLabel("Cantidad:");
        lblCantidad.setBounds(20, 200, 110, 25);
        add(lblCantidad);
        txtCantidad = new JTextField();
        txtCantidad.setBounds(140, 200, 100, 28);
        add(txtCantidad);

        // ── Separador resultado ───────────────────────────────────────────────
        JSeparator sep2 = new JSeparator();
        sep2.setBounds(20, 242, 480, 2);
        add(sep2);

        JLabel lblResultadoTit = new JLabel("Resumen de la compra");
        lblResultadoTit.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblResultadoTit.setBounds(20, 250, 200, 22);
        add(lblResultadoTit);

        // ── Labels de resultado ───────────────────────────────────────────────
        lblTotalBruto = new JLabel("");
        lblTotalBruto.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblTotalBruto.setBounds(20, 278, 460, 22);
        add(lblTotalBruto);

        lblDescuento = new JLabel("");
        lblDescuento.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblDescuento.setForeground(new Color(180, 50, 50));
        lblDescuento.setBounds(20, 304, 460, 22);
        add(lblDescuento);

        lblTotalFinal = new JLabel("");
        lblTotalFinal.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblTotalFinal.setForeground(new Color(0, 128, 0));
        lblTotalFinal.setBounds(20, 330, 460, 24);
        add(lblTotalFinal);

        // ── Botones ───────────────────────────────────────────────────────────
        btnComprar    = crearBoton("Realizar Compra",   new Color(34, 139, 34));
        btnHistorial  = crearBoton("Mi Historial",       new Color(0, 100, 200));
        btnLimpiar    = crearBoton("Limpiar",             new Color(130, 130, 130));
        btnCerrarSesion = crearBoton("Cerrar Sesion",    new Color(200, 50, 50));

        btnComprar    .setBounds(20,  375, 155, 38);
        btnHistorial  .setBounds(185, 375, 130, 38);
        btnLimpiar    .setBounds(325, 375, 90,  38);
        btnCerrarSesion.setBounds(420, 375, 80, 38);

        add(btnComprar);
        add(btnHistorial);
        add(btnLimpiar);
        add(btnCerrarSesion);
    }

    // ── Precarga datos del cliente de sesion (llamado por Coordinador) ────────
    /**
     * El Coordinador llama este metodo justo antes de mostrar la ventana.
     * El cliente no necesita escribir sus datos — ya estan precargados.
     */
    public void cargarDatosCliente(ClienteDTO c) {
        lblBienvenido.setText("Bienvenido/a, " + c.getNombre() + " " + c.getApellido());

        String tipoTexto;
        String descTexto;
        if (c.getTipo() == null) {
            tipoTexto = "Sin afiliacion";
            descTexto = "No tienes descuento activo.";
        } else {
            int pct = c.getTipo().equals("A") ? 40 : c.getTipo().equals("B") ? 20 : 10;
            tipoTexto = "Afiliacion Tipo " + c.getTipo();
            descTexto = "Tienes " + pct + "% de descuento en cada compra.";
        }
        lblInfoTipo.setText(tipoTexto + " — " + descTexto);
    }

    // ── Muestra el resultado del calculo (llamado por Coordinador) ────────────
    public void mostrarResultado(CompraDTO c, ClienteDTO cliente) {
        lblTotalBruto.setText(String.format("Total bruto:    $ %.2f", c.getTotalBruto()));

        if (c.getDescuento() == 0) {
            lblDescuento.setText("Descuento:       No se le realiza descuento");
        } else {
            lblDescuento.setText(String.format(
                "Descuento (%s - %.0f%%): - $ %.2f",
                cliente.getTipo(),
                c.getDescuento() / c.getTotalBruto() * 100,
                c.getDescuento()));
        }

        lblTotalFinal.setText(String.format("TOTAL A PAGAR:  $ %.2f", c.getTotalFinal()));
    }

    // ── Abre el JDialog de historial (llamado por Coordinador) ───────────────
    public void mostrarHistorial(List<CompraDTO> lista) {
        JDialog dlg = new JDialog(this, "Mi Historial de Compras", true);
        dlg.setSize(780, 420);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        String[] cols = {"#", "Producto", "Unitario", "Cant.", "Total Bruto", "Descuento", "Total Final", "Fecha"};
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (CompraDTO c : lista) {
            m.addRow(new Object[]{
                c.getId(),
                c.getProducto(),
                String.format("$ %.2f", c.getValorUnitario()),
                c.getCantidad(),
                String.format("$ %.2f", c.getTotalBruto()),
                String.format("$ %.2f", c.getDescuento()),
                String.format("$ %.2f", c.getTotalFinal()),
                c.getFecha()
            });
        }

        JTable tbl = new JTable(m);
        tbl.setRowHeight(24);
        tbl.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        dlg.add(new JScrollPane(tbl), BorderLayout.CENTER);

        if (lista.isEmpty()) {
            dlg.add(new JLabel("  Aun no tienes compras registradas.",
                SwingConstants.CENTER), BorderLayout.NORTH);
        }

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(ev -> dlg.dispose());
        JPanel pnlBtn = new JPanel();
        pnlBtn.add(btnCerrar);
        dlg.add(pnlBtn, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    // ── Limpia formulario y resultados ────────────────────────────────────────
    public void limpiar() {
        txtProducto.setText("");
        txtValor.setText("");
        txtCantidad.setText("");
        lblTotalBruto.setText("");
        lblDescuento.setText("");
        lblTotalFinal.setText("");
    }

    // ── ActionListener ────────────────────────────────────────────────────────
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnLimpiar) {
            limpiar();
            return;
        }
        if (e.getSource() == btnHistorial) {
            coordinador.abrirHistorial();
            return;
        }
        if (e.getSource() == btnCerrarSesion) {
            coordinador.cerrarSesion();
            return;
        }
        if (e.getSource() == btnComprar) {
            try {
                CompraDTO compra = new CompraDTO();
                compra.setProducto      (txtProducto.getText().trim());
                compra.setValorUnitario (Double.parseDouble(txtValor.getText().trim()));
                compra.setCantidad      (Integer.parseInt(txtCantidad.getText().trim()));
                coordinador.realizarCompra(compra);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Ingresa valores numericos validos en 'Valor unitario' y 'Cantidad'.",
                    "Dato invalido", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // ── Helper: crea boton con color ──────────────────────────────────────────
    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.addActionListener(this);
        return btn;
    }
}
