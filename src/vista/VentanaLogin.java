package vista;

import controlador.Coordinador;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * VentanaLogin — pantalla inicial del sistema.
 *
 * El usuario digita su usuario y contrasena.
 * El Coordinador decide si redirige al panel admin o a la pantalla de compra
 * segun el rol almacenado en la base de datos.
 *
 * Credenciales por defecto (creadas por el script SQL):
 *   Admin   → usuario: admin     / contrasena: admin123
 */
public class VentanaLogin extends JFrame implements ActionListener {

    private Coordinador coordinador;

    private JTextField     txtUsuario;
    private JPasswordField txtContrasena;
    private JButton        btnIngresar;
    private JLabel         lblTitulo;

    public void setCoordinador(Coordinador c) { this.coordinador = c; }

    public VentanaLogin() {
        setTitle("DON APARATO — Iniciar Sesion");
        setSize(400, 260);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null);
        setResizable(false);
        iniciarComponentes();
    }

    private void iniciarComponentes() {

        // ── Titulo ────────────────────────────────────────────────────────────
        lblTitulo = new JLabel("DON APARATO", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setBounds(0, 20, 400, 30);
        add(lblTitulo);

        JLabel lblSub = new JLabel("Tienda de Electrodomesticos", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setBounds(0, 52, 400, 20);
        add(lblSub);

        // ── Separador visual ─────────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setBounds(30, 80, 340, 2);
        add(sep);

        // ── Campo Usuario ─────────────────────────────────────────────────────
        JLabel lblUsuario = new JLabel("Usuario:");
        lblUsuario.setBounds(50, 100, 80, 25);
        add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setBounds(140, 100, 200, 28);
        add(txtUsuario);

        // ── Campo Contrasena ──────────────────────────────────────────────────
        JLabel lblContrasena = new JLabel("Contrasena:");
        lblContrasena.setBounds(50, 140, 90, 25);
        add(lblContrasena);

        txtContrasena = new JPasswordField();
        txtContrasena.setBounds(140, 140, 200, 28);
        add(txtContrasena);

        // ── Boton Ingresar ────────────────────────────────────────────────────
        btnIngresar = new JButton("Ingresar");
        btnIngresar.setBounds(130, 185, 130, 35);
        btnIngresar.setBackground(new Color(0, 120, 215));
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFocusPainted(false);
        btnIngresar.addActionListener(this);
        add(btnIngresar);

        // Permite presionar Enter para hacer login
        getRootPane().setDefaultButton(btnIngresar);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnIngresar) {
            String usuario    = txtUsuario.getText();
            String contrasena = new String(txtContrasena.getPassword());
            coordinador.login(usuario, contrasena);
        }
    }

    /** Limpia los campos (llamado por el Coordinador al cerrar sesion). */
    public void limpiar() {
        txtUsuario.setText("");
        txtContrasena.setText("");
    }
}
