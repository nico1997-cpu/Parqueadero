package com.parqueadero.ui;

import com.parqueadero.dao.ParqueoDAO;
import com.parqueadero.model.Parqueo;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class HistorialPanel extends JPanel {

    private final ParqueoDAO parqueoDAO = new ParqueoDAO();

    private JTextField txtPlaca;
    private JComboBox<String> cmbTipo;
    private JTextField txtFechaDesde;
    private JTextField txtFechaHasta;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel lblResultados;

    public HistorialPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTitulo = new JLabel("📜  Historial de Parqueos");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        // ── FILTROS ───────────────────────────────────────────
        JPanel panelFiltros = new JPanel(new GridBagLayout());
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(6, 8, 6, 8);
        g.anchor  = GridBagConstraints.WEST;
        g.fill    = GridBagConstraints.HORIZONTAL;

        g.gridx = 0; g.gridy = 0;
        panelFiltros.add(new JLabel("Placa:"), g);
        txtPlaca = UIUtils.crearTextField(12);
        txtPlaca.setPreferredSize(new Dimension(140, 32));
        g.gridx = 1;
        panelFiltros.add(txtPlaca, g);

        g.gridx = 2;
        panelFiltros.add(new JLabel("Tipo:"), g);
        cmbTipo = new JComboBox<>(new String[]{"TODOS", "CARRO", "MOTO", "BICICLETA"});
        cmbTipo.setFont(UIUtils.FUENTE_LABEL);
        cmbTipo.setPreferredSize(new Dimension(130, 32));
        g.gridx = 3;
        panelFiltros.add(cmbTipo, g);

        g.gridx = 4;
        panelFiltros.add(new JLabel("Desde (yyyy-mm-dd):"), g);
        txtFechaDesde = UIUtils.crearTextField(12);
        txtFechaDesde.setPreferredSize(new Dimension(130, 32));
        g.gridx = 5;
        panelFiltros.add(txtFechaDesde, g);

        g.gridx = 6;
        panelFiltros.add(new JLabel("Hasta:"), g);
        txtFechaHasta = UIUtils.crearTextField(12);
        txtFechaHasta.setPreferredSize(new Dimension(130, 32));
        g.gridx = 7;
        panelFiltros.add(txtFechaHasta, g);

        JButton btnBuscar  = UIUtils.crearBoton("🔍 Buscar",  UIUtils.AZUL_MEDIO);
        JButton btnLimpiar = UIUtils.crearBoton("🗑 Limpiar", UIUtils.GRIS_FONDO);
        btnBuscar.setPreferredSize(new Dimension(120, 32));
        btnLimpiar.setPreferredSize(new Dimension(110, 32));
        btnLimpiar.setForeground(UIUtils.TEXTO_OSCURO);

        g.gridx = 8; g.gridy = 0;
        panelFiltros.add(btnBuscar, g);
        g.gridx = 9;
        panelFiltros.add(btnLimpiar, g);

        add(panelFiltros, BorderLayout.NORTH);

        // ── TABLA ─────────────────────────────────────────────
        String[] cols = {"ID","Placa","Tipo","Hora Entrada","Hora Salida","Tiempo","Valor","Estado"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabla = new JTable(modeloTabla);
        UIUtils.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(145);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(145);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(7).setPreferredWidth(90);

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        lblResultados = new JLabel("Use los filtros para buscar registros.");
        lblResultados.setFont(UIUtils.FUENTE_LABEL);
        lblResultados.setForeground(UIUtils.TEXTO_OSCURO);
        add(lblResultados, BorderLayout.SOUTH);

        // ── EVENTOS ───────────────────────────────────────────
        btnBuscar.addActionListener(e -> buscar());
        btnLimpiar.addActionListener(e -> limpiar());

        // Buscar con Enter en placa
        txtPlaca.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) buscar();
            }
        });
    }

    private void buscar() {
        String placa     = txtPlaca.getText().trim();
        String tipo      = (String) cmbTipo.getSelectedItem();
        String fechaDesde = txtFechaDesde.getText().trim();
        String fechaHasta = txtFechaHasta.getText().trim();

        List<Parqueo> lista = parqueoDAO.buscarHistorial(placa, tipo, fechaDesde, fechaHasta);
        modeloTabla.setRowCount(0);

        for (Parqueo p : lista) {
            long mins = p.getHoraSalida() != null
                ? java.time.temporal.ChronoUnit.MINUTES.between(p.getHoraEntrada(), p.getHoraSalida())
                : calcularMinutos(p);

            modeloTabla.addRow(new Object[]{
                p.getId(),
                p.getPlaca(),
                p.getTipoVehiculo(),
                UIUtils.formatearFechaHora(p.getHoraEntrada()),
                p.getHoraSalida() != null ? UIUtils.formatearFechaHora(p.getHoraSalida()) : "-",
                UIUtils.formatearTiempo(calcularMinutos(p)),
                UIUtils.formatearMoneda(p.getValorCobrado()),
                p.getEstado()
            });
        }

        lblResultados.setText("Resultados encontrados: " + lista.size());
    }

    // Helper para calcular minutos cuando no hay salida
    private long calcularMinutos(Parqueo p) {
        return com.parqueadero.util.CalculadoraTarifa.minutosTranscurridos(p.getHoraEntrada());
    }

    public void limpiar() {
        txtPlaca.setText("");
        cmbTipo.setSelectedIndex(0);
        txtFechaDesde.setText("");
        txtFechaHasta.setText("");
        modeloTabla.setRowCount(0);
        lblResultados.setText("Use los filtros para buscar registros.");
    }
}
