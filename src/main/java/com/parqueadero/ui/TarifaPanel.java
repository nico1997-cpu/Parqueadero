package com.parqueadero.ui;

import com.parqueadero.dao.TarifaDAO;
import com.parqueadero.model.Tarifa;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TarifaPanel extends JPanel {

    private final TarifaDAO tarifaDAO = new TarifaDAO();

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> cmbTipo;
    private JTextField txtValorHora;
    private JTextField txtValorFraccion;
    private JCheckBox chkActiva;
    private JButton btnGuardar;
    private JButton btnNuevo;
    private JButton btnEliminar;

    private Tarifa tarifaSeleccionada;

    public TarifaPanel() {
        initComponents();
        cargarTabla();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTitulo = new JLabel("💲  Gestión de Tarifas");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setDividerLocation(500);
        split.setBorder(null);
        split.setBackground(UIUtils.GRIS_FONDO);

        // ── TABLA IZQUIERDA ───────────────────────────────────
        JPanel panelTabla = new JPanel(new BorderLayout(8, 8));
        panelTabla.setOpaque(false);

        String[] cols = {"ID", "Tipo Vehículo", "Valor/Hora", "Fracción Min.", "Activa"};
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
        tabla.getColumnModel().getColumn(2).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(60);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 220, 235)));
        panelTabla.add(scroll, BorderLayout.CENTER);

        JPanel btnTabla = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnTabla.setOpaque(false);
        btnNuevo    = UIUtils.crearBoton("➕ Nueva",   UIUtils.VERDE);
        btnEliminar = UIUtils.crearBoton("🗑 Eliminar", UIUtils.ROJO);
        btnTabla.add(btnNuevo);
        btnTabla.add(btnEliminar);
        panelTabla.add(btnTabla, BorderLayout.SOUTH);
        split.setLeftComponent(panelTabla);

        // ── FORMULARIO DERECHA ────────────────────────────────
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(Color.WHITE);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(24, 28, 24, 28)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.anchor = GridBagConstraints.WEST;
        g.fill   = GridBagConstraints.HORIZONTAL;

        JLabel lblForm = new JLabel("Datos de la Tarifa");
        lblForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblForm.setForeground(UIUtils.AZUL_OSCURO);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        panelForm.add(lblForm, g);

        g.gridwidth = 1;

        // Tipo
        g.gridy = 1; g.gridx = 0;
        panelForm.add(new JLabel("Tipo de Vehículo *:"), g);
        cmbTipo = new JComboBox<>(new String[]{"CARRO", "MOTO", "BICICLETA"});
        cmbTipo.setFont(UIUtils.FUENTE_LABEL);
        cmbTipo.setPreferredSize(new Dimension(200, 34));
        g.gridx = 1;
        panelForm.add(cmbTipo, g);

        // Valor hora
        g.gridy = 2; g.gridx = 0;
        panelForm.add(new JLabel("Valor por Hora ($) *:"), g);
        txtValorHora = UIUtils.crearTextField(15);
        txtValorHora.setPreferredSize(new Dimension(200, 34));
        g.gridx = 1;
        panelForm.add(txtValorHora, g);

        // Fracción mínima
        g.gridy = 3; g.gridx = 0;
        panelForm.add(new JLabel("Fracción mínima (min):"), g);
        txtValorFraccion = UIUtils.crearTextField(15);
        txtValorFraccion.setText("15");
        txtValorFraccion.setPreferredSize(new Dimension(200, 34));
        g.gridx = 1;
        panelForm.add(txtValorFraccion, g);

        // Activa
        g.gridy = 4; g.gridx = 0;
        panelForm.add(new JLabel("¿Activa?:"), g);
        chkActiva = new JCheckBox();
        chkActiva.setSelected(true);
        chkActiva.setBackground(Color.WHITE);
        g.gridx = 1;
        panelForm.add(chkActiva, g);

        // Botón guardar
        btnGuardar = UIUtils.crearBoton("💾 Guardar", UIUtils.AZUL_MEDIO);
        btnGuardar.setPreferredSize(new Dimension(200, 40));
        g.gridy = 5; g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(20, 8, 8, 8);
        panelForm.add(btnGuardar, g);

        split.setRightComponent(panelForm);
        add(split, BorderLayout.CENTER);

        // ── EVENTOS ───────────────────────────────────────────
        btnNuevo.addActionListener(e -> nuevo());
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarEnFormulario();
        });
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Tarifa> lista = tarifaDAO.listarTodas();
        for (Tarifa t : lista) {
            modeloTabla.addRow(new Object[]{
                t.getId(), t.getTipoVehiculo(),
                UIUtils.formatearMoneda(t.getValorHora()),
                t.getValorFraccion() + " min",
                t.isActiva()
            });
        }
    }

    private void cargarEnFormulario() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        int id = (int) modeloTabla.getValueAt(fila, 0);
        List<Tarifa> lista = tarifaDAO.listarTodas();
        tarifaSeleccionada = lista.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
        if (tarifaSeleccionada == null) return;

        cmbTipo.setSelectedItem(tarifaSeleccionada.getTipoVehiculo());
        txtValorHora.setText(String.valueOf(tarifaSeleccionada.getValorHora()));
        txtValorFraccion.setText(String.valueOf(tarifaSeleccionada.getValorFraccion()));
        chkActiva.setSelected(tarifaSeleccionada.isActiva());
    }

    private void nuevo() {
        tarifaSeleccionada = null;
        tabla.clearSelection();
        cmbTipo.setSelectedIndex(0);
        txtValorHora.setText("");
        txtValorFraccion.setText("15");
        chkActiva.setSelected(true);
        txtValorHora.requestFocus();
    }

    private void guardar() {
        String tipo = (String) cmbTipo.getSelectedItem();
        String valorHoraStr = txtValorHora.getText().trim();
        String fraccionStr  = txtValorFraccion.getText().trim();

        if (valorHoraStr.isEmpty()) {
            UIUtils.msgError(this, "El valor por hora es obligatorio.");
            return;
        }

        double valorHora, fraccion;
        try {
            valorHora = Double.parseDouble(valorHoraStr.replace(",", "."));
            fraccion  = Double.parseDouble(fraccionStr.isEmpty() ? "15" : fraccionStr.replace(",", "."));
        } catch (NumberFormatException ex) {
            UIUtils.msgError(this, "Ingrese valores numéricos válidos.");
            return;
        }

        Tarifa t = tarifaSeleccionada != null ? tarifaSeleccionada : new Tarifa();
        t.setTipoVehiculo(tipo);
        t.setValorHora(valorHora);
        t.setValorFraccion(fraccion);
        t.setActiva(chkActiva.isSelected());

        boolean ok = (tarifaSeleccionada != null) ? tarifaDAO.actualizar(t) : tarifaDAO.insertar(t);

        if (ok) {
            UIUtils.msgInfo(this, "✅ Tarifa guardada correctamente.");
            cargarTabla();
            nuevo();
        } else {
            UIUtils.msgError(this, "❌ Error al guardar la tarifa.");
        }
    }

    private void eliminar() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            UIUtils.msgError(this, "Seleccione una tarifa para eliminar.");
            return;
        }
        if (!UIUtils.msgConfirmar(this, "¿Eliminar la tarifa seleccionada?")) return;
        int id = (int) modeloTabla.getValueAt(fila, 0);
        if (tarifaDAO.eliminar(id)) {
            UIUtils.msgInfo(this, "Tarifa eliminada.");
            cargarTabla();
            nuevo();
        } else {
            UIUtils.msgError(this, "Error al eliminar la tarifa.");
        }
    }
}
