package com.parqueadero.ui;

import com.parqueadero.dao.ConfiguracionDAO;
import com.parqueadero.dao.ParqueoDAO;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import java.awt.*;

public class ConfiguracionPanel extends JPanel {

    private final ConfiguracionDAO configDAO = new ConfiguracionDAO();
    private final ParqueoDAO parqueoDAO = new ParqueoDAO();

    private JTextField txtNombre;
    private JTextField txtCapacidad;

    public ConfiguracionPanel() {
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTitulo = new JLabel("⚙   Configuración del Parqueadero");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(32, 40, 32, 40)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(10, 10, 10, 10);
        g.anchor  = GridBagConstraints.WEST;
        g.fill    = GridBagConstraints.HORIZONTAL;

        JLabel lblSec = new JLabel("Parámetros Generales");
        lblSec.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblSec.setForeground(UIUtils.AZUL_OSCURO);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        formPanel.add(lblSec, g);

        g.gridwidth = 1;

        g.gridy = 1; g.gridx = 0;
        formPanel.add(new JLabel("Nombre del Parqueadero:"), g);
        txtNombre = UIUtils.crearTextField(25);
        txtNombre.setPreferredSize(new Dimension(280, 36));
        g.gridx = 1;
        formPanel.add(txtNombre, g);

        g.gridy = 2; g.gridx = 0;
        formPanel.add(new JLabel("Capacidad Total de Cupos:"), g);
        txtCapacidad = UIUtils.crearTextField(10);
        txtCapacidad.setPreferredSize(new Dimension(120, 36));
        g.gridx = 1;
        formPanel.add(txtCapacidad, g);

        JLabel lblAviso = new JLabel("⚠ La capacidad no puede ser menor al número de vehículos activos.");
        lblAviso.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblAviso.setForeground(new Color(160, 90, 10));
        g.gridy = 3; g.gridx = 0; g.gridwidth = 2;
        formPanel.add(lblAviso, g);

        JButton btnGuardar = UIUtils.crearBoton("💾 Guardar Configuración", UIUtils.AZUL_MEDIO);
        btnGuardar.setPreferredSize(new Dimension(240, 42));
        g.gridy = 4;
        g.insets = new Insets(24, 10, 10, 10);
        formPanel.add(btnGuardar, g);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.setOpaque(false);
        wrapper.add(formPanel);
        add(wrapper, BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> guardar());
    }

    private void cargarDatos() {
        txtNombre.setText(configDAO.getNombreParqueadero());
        txtCapacidad.setText(String.valueOf(configDAO.getCapacidadTotal()));
    }

    private void guardar() {
        String nombre    = txtNombre.getText().trim();
        String capStr    = txtCapacidad.getText().trim();

        if (nombre.isEmpty() || capStr.isEmpty()) {
            UIUtils.msgError(this, "Todos los campos son obligatorios."); return;
        }

        int capacidad;
        try {
            capacidad = Integer.parseInt(capStr);
            if (capacidad <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            UIUtils.msgError(this, "La capacidad debe ser un número entero positivo."); return;
        }

        int activos = parqueoDAO.contarActivos();
        if (capacidad < activos) {
            UIUtils.msgError(this, "La capacidad no puede ser menor al número actual de vehículos activos (" + activos + ")."); return;
        }

        configDAO.actualizarValor("NOMBRE_PARQUEADERO", nombre);
        configDAO.actualizarValor("CAPACIDAD_TOTAL", String.valueOf(capacidad));

        UIUtils.msgInfo(this, "✅ Configuración guardada correctamente.");
    }
}
