package com.parqueadero.ui;

import com.parqueadero.dao.ConfiguracionDAO;
import com.parqueadero.dao.ParqueoDAO;
import com.parqueadero.model.Parqueo;
import com.parqueadero.util.Session;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

public class IngresoPanel extends JPanel {

    private final ParqueoDAO parqueoDAO         = new ParqueoDAO();
    private final ConfiguracionDAO configDAO    = new ConfiguracionDAO();

    private JTextField txtPlaca;
    private JComboBox<String> cmbTipo;
    private JTextField txtZona;
    private JTextArea txtObservaciones;
    private JLabel lblCuposDisponibles;
    private JLabel lblFechaHora;

    public IngresoPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Título
        JLabel lblTitulo = new JLabel("🚗  Registrar Ingreso de Vehículo");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        // Panel central
        JPanel panelCentro = new JPanel(new GridBagLayout());
        panelCentro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 8, 8, 8);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.anchor  = GridBagConstraints.WEST;

        // ── FORMULARIO ────────────────────────────────────────
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(24, 32, 24, 32)
        ));

        GridBagConstraints fb = new GridBagConstraints();
        fb.insets  = new Insets(8, 8, 8, 8);
        fb.anchor  = GridBagConstraints.WEST;
        fb.fill    = GridBagConstraints.HORIZONTAL;

        // Cupos disponibles (info)
        lblCuposDisponibles = new JLabel("Cupos disponibles: calculando...");
        lblCuposDisponibles.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCuposDisponibles.setForeground(UIUtils.VERDE);
        fb.gridx = 0; fb.gridy = 0; fb.gridwidth = 2;
        formPanel.add(lblCuposDisponibles, fb);

        lblFechaHora = new JLabel("Fecha/Hora: " + UIUtils.formatearFechaHora(LocalDateTime.now()));
        lblFechaHora.setFont(UIUtils.FUENTE_LABEL);
        lblFechaHora.setForeground(UIUtils.TEXTO_OSCURO);
        fb.gridy = 1;
        formPanel.add(lblFechaHora, fb);

        JSeparator sep = new JSeparator();
        fb.gridy = 2;
        formPanel.add(sep, fb);

        // Placa
        fb.gridwidth = 1;
        fb.gridy = 3; fb.gridx = 0;
        formPanel.add(crearLabel("🔖  Placa *:"), fb);

        txtPlaca = UIUtils.crearTextField(20);
        txtPlaca.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtPlaca.setPreferredSize(new Dimension(220, 42));
        fb.gridx = 1;
        formPanel.add(txtPlaca, fb);

        // Tipo vehículo
        fb.gridy = 4; fb.gridx = 0;
        formPanel.add(crearLabel("🚘  Tipo de Vehículo *:"), fb);

        cmbTipo = new JComboBox<>(new String[]{"CARRO", "MOTO", "BICICLETA"});
        cmbTipo.setFont(UIUtils.FUENTE_LABEL);
        cmbTipo.setPreferredSize(new Dimension(220, 36));
        fb.gridx = 1;
        formPanel.add(cmbTipo, fb);

        // Zona
        fb.gridy = 5; fb.gridx = 0;
        formPanel.add(crearLabel("📍  Zona/Espacio *:"), fb);

        txtZona = UIUtils.crearTextField(20);
        txtZona.setPreferredSize(new Dimension(220, 36));
        fb.gridx = 1;
        formPanel.add(txtZona, fb);

        // Observaciones
        fb.gridy = 6; fb.gridx = 0;
        formPanel.add(crearLabel("📝  Observaciones:"), fb);

        txtObservaciones = new JTextArea(3, 20);
        txtObservaciones.setFont(UIUtils.FUENTE_LABEL);
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setWrapStyleWord(true);
        txtObservaciones.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220)),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        JScrollPane scrollObs = new JScrollPane(txtObservaciones);
        scrollObs.setPreferredSize(new Dimension(220, 70));
        fb.gridx = 1;
        formPanel.add(scrollObs, fb);

        // ── BOTONES ───────────────────────────────────────────
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panelBotones.setOpaque(false);

        JButton btnRegistrar = UIUtils.crearBoton("✔  Registrar Ingreso", UIUtils.VERDE);
        JButton btnLimpiar   = UIUtils.crearBoton("🗑  Limpiar", UIUtils.AZUL_MEDIO);
        btnRegistrar.setPreferredSize(new Dimension(200, 42));
        btnLimpiar.setPreferredSize(new Dimension(140, 42));

        panelBotones.add(btnRegistrar);
        panelBotones.add(btnLimpiar);

        fb.gridy = 7; fb.gridx = 0; fb.gridwidth = 2;
        fb.insets = new Insets(20, 8, 8, 8);
        formPanel.add(panelBotones, fb);

        // Agregar formulario al centro
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.NORTH;
        panelCentro.add(formPanel, gbc);

        add(panelCentro, BorderLayout.CENTER);

        // ── EVENTOS ───────────────────────────────────────────
        btnRegistrar.addActionListener(e -> registrarIngreso());
        btnLimpiar.addActionListener(e -> limpiar());

        // Formatear placa en mayúsculas automáticamente
        txtPlaca.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e) {
                int pos = txtPlaca.getCaretPosition();
                String upper = txtPlaca.getText().toUpperCase();
                txtPlaca.setText(upper);
                txtPlaca.setCaretPosition(Math.min(pos, upper.length()));
            }
        });

        // Refrescar cupos al mostrarse
        addHierarchyListener(e -> {
            if (isShowing()) actualizarCupos();
        });
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(UIUtils.FUENTE_LABEL);
        lbl.setForeground(UIUtils.TEXTO_OSCURO);
        return lbl;
    }

    private void actualizarCupos() {
        int capacidad   = configDAO.getCapacidadTotal();
        int ocupados    = parqueoDAO.contarActivos();
        int disponibles = Math.max(0, capacidad - ocupados);

        lblFechaHora.setText("Fecha/Hora: " + UIUtils.formatearFechaHora(LocalDateTime.now()));

        if (disponibles <= 0) {
            lblCuposDisponibles.setText("⛔ No hay cupos disponibles");
            lblCuposDisponibles.setForeground(UIUtils.ROJO);
        } else {
            lblCuposDisponibles.setText("✅ Cupos disponibles: " + disponibles + " de " + capacidad);
            lblCuposDisponibles.setForeground(UIUtils.VERDE);
        }
    }

    private void registrarIngreso() {
        String placa = txtPlaca.getText().trim().toUpperCase();
        String tipo  = (String) cmbTipo.getSelectedItem();

        // Validaciones
        if (placa.isEmpty()) {
            UIUtils.msgError(this, "La placa es obligatoria.");
            txtPlaca.requestFocus();
            return;
        }

        if (tipo.equals("CARRO")) {
            if (!placa.matches("^[A-Z]{3}[0-9]{3}$")) {
                UIUtils.msgError(this, "La placa de CARRO debe tener 3 letras y 3 números (ej. ABC123).");
                txtPlaca.requestFocus();
                return;
            }
        } else if (tipo.equals("MOTO")) {
            if (!placa.matches("^[A-Z]{3}[0-9]{2}[A-Z]$")) {
                UIUtils.msgError(this, "La placa de MOTO debe tener 3 letras, 2 números y terminar en una letra (ej. ABC12D).");
                txtPlaca.requestFocus();
                return;
            }
        } else {
            if (placa.length() < 4) {
                UIUtils.msgError(this, "La placa debe tener al menos 4 caracteres.");
                txtPlaca.requestFocus();
                return;
            }
        }

        // ¿Hay cupos?
        int capacidad = configDAO.getCapacidadTotal();
        int ocupados  = parqueoDAO.contarActivos();
        if (ocupados >= capacidad) {
            UIUtils.msgError(this, "No hay cupos disponibles en el parqueadero.");
            return;
        }

        // Validar Zona
        String zonaStr = txtZona.getText().trim();
        if (zonaStr.isEmpty()) {
            UIUtils.msgError(this, "La Zona/Espacio es obligatoria.");
            txtZona.requestFocus();
            return;
        }
        
        int zonaNum;
        try {
            zonaNum = Integer.parseInt(zonaStr);
        } catch (NumberFormatException e) {
            UIUtils.msgError(this, "La Zona/Espacio debe ser un número válido.");
            txtZona.requestFocus();
            return;
        }

        if (zonaNum < 1 || zonaNum > capacidad) {
            UIUtils.msgError(this, "La Zona/Espacio debe estar entre 1 y " + capacidad + ".");
            txtZona.requestFocus();
            return;
        }

        // ¿Ya está activo placa?
        if (parqueoDAO.obtenerActivoPorPlaca(placa) != null) {
            UIUtils.msgError(this, "⚠ La placa " + placa + " ya tiene un ingreso activo.");
            return;
        }

        // ¿Ya está activo zona?
        if (parqueoDAO.obtenerActivoPorZona(zonaStr) != null) {
            UIUtils.msgError(this, "⚠ El espacio " + zonaStr + " ya se encuentra ocupado.");
            txtZona.requestFocus();
            return;
        }

        // Crear parqueo
        Parqueo p = new Parqueo();
        p.setPlaca(placa);
        p.setTipoVehiculo(tipo);
        p.setHoraEntrada(LocalDateTime.now());
        p.setEstado("ACTIVO");
        p.setZona(txtZona.getText().trim());
        p.setObservaciones(txtObservaciones.getText().trim());
        p.setIdUsuarioEntrada(Session.getUsuario().getId());

        if (parqueoDAO.registrarIngreso(p)) {
            UIUtils.msgInfo(this, "✅ Ingreso registrado exitosamente.\n\nPlaca: " + placa
                + "\nTipo: " + tipo + "\nHora: " + UIUtils.formatearFechaHora(p.getHoraEntrada()));
            limpiar();
            actualizarCupos();
        } else {
            UIUtils.msgError(this, "❌ Error al registrar el ingreso. Verifique la conexión.");
        }
    }

    private void limpiar() {
        txtPlaca.setText("");
        cmbTipo.setSelectedIndex(0);
        txtZona.setText("");
        txtObservaciones.setText("");
        lblFechaHora.setText("Fecha/Hora: " + UIUtils.formatearFechaHora(LocalDateTime.now()));
        txtPlaca.requestFocus();
        actualizarCupos();
    }
}
