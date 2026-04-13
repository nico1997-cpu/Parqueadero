package com.parqueadero.ui;

import com.parqueadero.dao.UsuarioDAO;
import com.parqueadero.model.Usuario;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsuarioPanel extends JPanel {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtNombre;
    private JComboBox<String> cmbRol;
    private JCheckBox chkActivo;
    private JButton btnGuardar;
    private JButton btnNuevo;
    private JButton btnDesactivar;

    private Usuario usuarioSeleccionado;

    public UsuarioPanel() {
        initComponents();
        cargarTabla();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTitulo = new JLabel("👥  Gestión de Usuarios del Sistema");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(520);
        split.setBorder(null);

        // ── TABLA ─────────────────────────────────────────────
        JPanel panelTabla = new JPanel(new BorderLayout(8, 8));
        panelTabla.setOpaque(false);

        String[] cols = {"ID", "Username", "Nombre", "Rol", "Activo"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 4 ? Boolean.class : Object.class;
            }
        };

        tabla = new JTable(modeloTabla);
        UIUtils.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(60);

        panelTabla.add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnBar.setOpaque(false);
        btnNuevo     = UIUtils.crearBoton("➕ Nuevo",      UIUtils.VERDE);
        btnDesactivar = UIUtils.crearBoton("🚫 Desactivar", UIUtils.ROJO);
        btnBar.add(btnNuevo);
        btnBar.add(btnDesactivar);
        panelTabla.add(btnBar, BorderLayout.SOUTH);

        split.setLeftComponent(panelTabla);

        // ── FORMULARIO ────────────────────────────────────────
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(8, 8, 8, 8);
        g.anchor  = GridBagConstraints.WEST;
        g.fill    = GridBagConstraints.HORIZONTAL;

        JLabel lblForm = new JLabel("Datos del Usuario");
        lblForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblForm.setForeground(UIUtils.AZUL_OSCURO);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        panelForm.add(lblForm, g);

        g.gridwidth = 1;

        g.gridy = 1; g.gridx = 0;
        panelForm.add(new JLabel("Nombre completo *:"), g);
        txtNombre = UIUtils.crearTextField(20);
        txtNombre.setPreferredSize(new Dimension(210, 34));
        g.gridx = 1;
        panelForm.add(txtNombre, g);

        g.gridy = 2; g.gridx = 0;
        panelForm.add(new JLabel("Username *:"), g);
        txtUsername = UIUtils.crearTextField(20);
        txtUsername.setPreferredSize(new Dimension(210, 34));
        g.gridx = 1;
        panelForm.add(txtUsername, g);

        g.gridy = 3; g.gridx = 0;
        panelForm.add(new JLabel("Contraseña *:"), g);
        txtPassword = new JPasswordField(20);
        txtPassword.setFont(UIUtils.FUENTE_LABEL);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        txtPassword.setPreferredSize(new Dimension(210, 34));
        g.gridx = 1;
        panelForm.add(txtPassword, g);

        g.gridy = 4; g.gridx = 0;
        panelForm.add(new JLabel("Rol *:"), g);
        cmbRol = new JComboBox<>(new String[]{"CAJERO", "ADMINISTRADOR"});
        cmbRol.setFont(UIUtils.FUENTE_LABEL);
        cmbRol.setPreferredSize(new Dimension(210, 34));
        g.gridx = 1;
        panelForm.add(cmbRol, g);

        g.gridy = 5; g.gridx = 0;
        panelForm.add(new JLabel("¿Activo?:"), g);
        chkActivo = new JCheckBox();
        chkActivo.setSelected(true);
        chkActivo.setBackground(Color.WHITE);
        g.gridx = 1;
        panelForm.add(chkActivo, g);

        btnGuardar = UIUtils.crearBoton("💾 Guardar Usuario", UIUtils.AZUL_MEDIO);
        btnGuardar.setPreferredSize(new Dimension(210, 40));
        g.gridy = 6; g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(20, 8, 8, 8);
        panelForm.add(btnGuardar, g);

        split.setRightComponent(panelForm);
        add(split, BorderLayout.CENTER);

        // ── EVENTOS ───────────────────────────────────────────
        btnNuevo.addActionListener(e -> nuevo());
        btnGuardar.addActionListener(e -> guardar());
        btnDesactivar.addActionListener(e -> desactivar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarEnFormulario();
        });
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        for (Usuario u : usuarioDAO.listarTodos()) {
            modeloTabla.addRow(new Object[]{
                u.getId(), u.getUsername(), u.getNombre(), u.getRol(), u.isActivo()
            });
        }
    }

    private void cargarEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        int id = (int) modeloTabla.getValueAt(fila, 0);
        usuarioSeleccionado = usuarioDAO.listarTodos().stream()
            .filter(u -> u.getId() == id).findFirst().orElse(null);
        if (usuarioSeleccionado == null) return;

        txtNombre.setText(usuarioSeleccionado.getNombre());
        txtUsername.setText(usuarioSeleccionado.getUsername());
        txtPassword.setText(usuarioSeleccionado.getPassword());
        cmbRol.setSelectedItem(usuarioSeleccionado.getRol());
        chkActivo.setSelected(usuarioSeleccionado.isActivo());
    }

    private void nuevo() {
        usuarioSeleccionado = null;
        tabla.clearSelection();
        txtNombre.setText(""); txtUsername.setText("");
        txtPassword.setText(""); cmbRol.setSelectedIndex(0);
        chkActivo.setSelected(true);
        txtNombre.requestFocus();
    }

    private void guardar() {
        String nombre   = txtNombre.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String rol      = (String) cmbRol.getSelectedItem();

        if (nombre.isEmpty() || username.isEmpty() || password.isEmpty()) {
            UIUtils.msgError(this, "Nombre, username y contraseña son obligatorios.");
            return;
        }
        int idExcluir = usuarioSeleccionado != null ? usuarioSeleccionado.getId() : 0;
        if (usuarioDAO.existeUsername(username, idExcluir)) {
            UIUtils.msgError(this, "El username '" + username + "' ya está en uso.");
            return;
        }

        Usuario u = usuarioSeleccionado != null ? usuarioSeleccionado : new Usuario();
        u.setNombre(nombre);
        u.setUsername(username);
        u.setPassword(password);
        u.setRol(rol);
        u.setActivo(chkActivo.isSelected());

        boolean ok = usuarioSeleccionado != null ? usuarioDAO.actualizar(u) : usuarioDAO.insertar(u);
        if (ok) {
            UIUtils.msgInfo(this, "✅ Usuario guardado correctamente.");
            cargarTabla();
            nuevo();
        } else {
            UIUtils.msgError(this, "❌ Error al guardar el usuario.");
        }
    }

    private void desactivar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            UIUtils.msgError(this, "Seleccione un usuario."); return;
        }
        if (!UIUtils.msgConfirmar(this, "¿Desactivar el usuario seleccionado?")) return;
        int id = (int) modeloTabla.getValueAt(fila, 0);
        if (usuarioDAO.desactivar(id)) {
            UIUtils.msgInfo(this, "Usuario desactivado.");
            cargarTabla(); nuevo();
        } else {
            UIUtils.msgError(this, "Error al desactivar.");
        }
    }
}
