package com.parqueadero.ui;

import com.parqueadero.dao.UsuarioDAO;
import com.parqueadero.model.Usuario;
import com.parqueadero.util.Session;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JButton btnSalir;

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistema de Parqueadero - Inicio de Sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setSize(440, 540);
        setLocationRelativeTo(null);

        // Panel principal
        JPanel panelPrincipal = new JPanel(new BorderLayout());
        panelPrincipal.setBackground(UIUtils.AZUL_OSCURO);

        // ── HEADER ───────────────────────────────────────────
        JPanel panelHeader = new JPanel(new GridBagLayout());
        panelHeader.setBackground(UIUtils.AZUL_OSCURO);
        panelHeader.setPreferredSize(new Dimension(440, 180));

        JLabel lblIcono = new JLabel("🅿", SwingConstants.CENTER);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        lblIcono.setForeground(UIUtils.AMARILLO);

        JLabel lblTitulo = new JLabel("PARQUEADERO", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Sistema de Gestión", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(UIUtils.AZUL_CLARO);

        JPanel colHeader = new JPanel();
        colHeader.setLayout(new BoxLayout(colHeader, BoxLayout.Y_AXIS));
        colHeader.setOpaque(false);
        colHeader.add(lblIcono);
        colHeader.add(Box.createVerticalStrut(4));
        colHeader.add(lblTitulo);
        colHeader.add(lblSub);
        panelHeader.add(colHeader);

        // ── FORMULARIO ────────────────────────────────────────
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(UIUtils.GRIS_FONDO);
        panelForm.setBorder(BorderFactory.createEmptyBorder(32, 48, 32, 48));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel lblLoginTitulo = new JLabel("Iniciar Sesión");
        lblLoginTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLoginTitulo.setForeground(UIUtils.AZUL_OSCURO);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 24, 0);
        panelForm.add(lblLoginTitulo, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 0, 6, 0);

        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setFont(UIUtils.FUENTE_LABEL);
        lblUser.setForeground(UIUtils.TEXTO_OSCURO);
        gbc.gridx = 0; gbc.gridy = 1;
        panelForm.add(lblUser, gbc);

        txtUsuario = UIUtils.crearTextField(20);
        txtUsuario.setPreferredSize(new Dimension(280, 36));
        gbc.gridy = 2;
        panelForm.add(txtUsuario, gbc);

        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(UIUtils.FUENTE_LABEL);
        lblPass.setForeground(UIUtils.TEXTO_OSCURO);
        gbc.gridy = 3;
        panelForm.add(lblPass, gbc);

        txtPassword = new JPasswordField(20);
        txtPassword.setFont(UIUtils.FUENTE_LABEL);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        gbc.gridy = 4;
        panelForm.add(txtPassword, gbc);

        // Botones
        btnIngresar = UIUtils.crearBoton("Ingresar", UIUtils.AZUL_MEDIO);
        btnIngresar.setPreferredSize(new Dimension(280, 40));
        gbc.gridy = 5;
        gbc.insets = new Insets(20, 0, 6, 0);
        panelForm.add(btnIngresar, gbc);

        btnSalir = UIUtils.crearBoton("Salir", UIUtils.GRIS_FONDO);
        btnSalir.setForeground(UIUtils.TEXTO_OSCURO);
        btnSalir.setPreferredSize(new Dimension(280, 36));
        gbc.gridy = 6;
        gbc.insets = new Insets(4, 0, 0, 0);
        panelForm.add(btnSalir, gbc);

        panelPrincipal.add(panelHeader, BorderLayout.NORTH);
        panelPrincipal.add(panelForm, BorderLayout.CENTER);
        setContentPane(panelPrincipal);

        // ── EVENTOS ───────────────────────────────────────────
        btnIngresar.addActionListener(e -> login());
        btnSalir.addActionListener(e -> System.exit(0));

        // Enter en campos
        KeyAdapter enterKey = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) login();
            }
        };
        txtUsuario.addKeyListener(enterKey);
        txtPassword.addKeyListener(enterKey);
    }

    private void login() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            UIUtils.msgError(this, "Por favor ingrese usuario y contraseña.");
            return;
        }

        UsuarioDAO dao = new UsuarioDAO();
        Usuario u = dao.login(user, pass);

        if (u != null) {
            Session.iniciar(u);
            new MainFrame().setVisible(true);
            dispose();
        } else {
            UIUtils.msgError(this, "Credenciales incorrectas o usuario inactivo.");
            txtPassword.setText("");
            txtUsuario.requestFocus();
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
