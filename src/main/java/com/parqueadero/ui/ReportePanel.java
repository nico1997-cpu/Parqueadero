package com.parqueadero.ui;

import com.parqueadero.dao.ParqueoDAO;
import com.parqueadero.model.Parqueo;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReportePanel extends JPanel {

    private final ParqueoDAO parqueoDAO = new ParqueoDAO();

    private JTextField txtFecha;
    private JLabel lblTotalIngresos;
    private JLabel lblTotalSalidas;
    private JLabel lblRecaudo;
    private JTable tablaDetalle;
    private DefaultTableModel modeloDetalle;
    private JTable tablaXTipo;
    private DefaultTableModel modeloXTipo;

    public ReportePanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTitulo = new JLabel("📊  Reporte Diario de Operaciones");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        // ── FILTRO FECHA ──────────────────────────────────────
        JPanel panelFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        panelFiltro.setBackground(Color.WHITE);
        panelFiltro.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));

        panelFiltro.add(new JLabel("📅  Fecha del reporte (yyyy-MM-dd):"));
        txtFecha = UIUtils.crearTextField(14);
        txtFecha.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        txtFecha.setPreferredSize(new Dimension(160, 34));
        panelFiltro.add(txtFecha);

        JButton btnGenerar = UIUtils.crearBoton("📊 Generar Reporte", UIUtils.AZUL_MEDIO);
        panelFiltro.add(btnGenerar);

        add(panelFiltro, BorderLayout.NORTH);

        // ── ÁREA CENTRAL ──────────────────────────────────────
        JPanel panelCentro = new JPanel(new GridBagLayout());
        panelCentro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // Tarjetas de resumen
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 0.15;
        panelCentro.add(crearTarjetaResumen(), gbc);

        // Tabla por tipo
        gbc.gridy = 1; gbc.weighty = 0.3;
        panelCentro.add(crearTablaXTipo(), gbc);

        // Tabla detalle
        gbc.gridy = 2; gbc.weighty = 0.55;
        panelCentro.add(crearTablaDetalle(), gbc);

        add(panelCentro, BorderLayout.CENTER);

        // ── EVENTOS ───────────────────────────────────────────
        btnGenerar.addActionListener(e -> generarReporte());
    }

    private JPanel crearTarjetaResumen() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 12, 0));
        panel.setOpaque(false);

        lblTotalIngresos = crearMetrica("🚗 Total Ingresos", "0", UIUtils.AZUL_MEDIO);
        lblTotalSalidas  = crearMetrica("🚪 Total Salidas",   "0", UIUtils.VERDE);
        lblRecaudo       = crearMetrica("💰 Total Recaudado", "$ 0.00", UIUtils.AMARILLO);

        panel.add(wrapMetrica("Total Ingresos", lblTotalIngresos, UIUtils.AZUL_MEDIO));
        panel.add(wrapMetrica("Total Salidas",  lblTotalSalidas,  UIUtils.VERDE));
        panel.add(wrapMetrica("Total Recaudado",lblRecaudo,       new Color(180, 120, 10)));
        return panel;
    }

    private JLabel crearMetrica(String titulo, String valor, Color color) {
        JLabel lbl = new JLabel(valor, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lbl.setForeground(color);
        return lbl;
    }

    private JPanel wrapMetrica(String titulo, JLabel lblValor, Color color) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, color),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0;
        JLabel lTit = new JLabel(titulo, SwingConstants.CENTER);
        lTit.setFont(UIUtils.FUENTE_LABEL);
        lTit.setForeground(UIUtils.TEXTO_OSCURO);
        p.add(lTit, g);
        g.gridy = 1;
        p.add(lblValor, g);
        return p;
    }

    private JPanel crearTablaXTipo() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel lbl = new JLabel("Resumen por Tipo de Vehículo");
        lbl.setFont(UIUtils.FUENTE_HEADER);
        lbl.setForeground(UIUtils.AZUL_OSCURO);
        panel.add(lbl, BorderLayout.NORTH);

        String[] cols = {"Tipo de Vehículo", "Cantidad", "Recaudo"};
        modeloXTipo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaXTipo = new JTable(modeloXTipo);
        UIUtils.estilizarTabla(tablaXTipo);
        panel.add(new JScrollPane(tablaXTipo), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearTablaDetalle() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        JLabel lbl = new JLabel("Detalle de Operaciones del Día");
        lbl.setFont(UIUtils.FUENTE_HEADER);
        lbl.setForeground(UIUtils.AZUL_OSCURO);
        panel.add(lbl, BorderLayout.NORTH);

        String[] cols = {"Placa", "Tipo", "Hora Entrada", "Hora Salida", "Valor", "Estado"};
        modeloDetalle = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaDetalle = new JTable(modeloDetalle);
        UIUtils.estilizarTabla(tablaDetalle);
        panel.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);
        return panel;
    }

    private void generarReporte() {
        String fecha = txtFecha.getText().trim();
        if (fecha.isEmpty()) {
            UIUtils.msgError(this, "Ingrese una fecha."); return;
        }

        // Buscar historial del día
        List<Parqueo> lista = parqueoDAO.buscarHistorial("", "TODOS", fecha, fecha);

        int totalIngresos = lista.size();
        int totalSalidas  = (int) lista.stream().filter(p -> "FINALIZADO".equals(p.getEstado())).count();
        double recaudo    = lista.stream().mapToDouble(Parqueo::getValorCobrado).sum();

        lblTotalIngresos.setText(String.valueOf(totalIngresos));
        lblTotalSalidas.setText(String.valueOf(totalSalidas));
        lblRecaudo.setText(UIUtils.formatearMoneda(recaudo));

        // Por tipo
        Map<String, double[]> porTipo = new TreeMap<>();
        for (Parqueo p : lista) {
            porTipo.computeIfAbsent(p.getTipoVehiculo(), k -> new double[]{0, 0});
            porTipo.get(p.getTipoVehiculo())[0]++;
            porTipo.get(p.getTipoVehiculo())[1] += p.getValorCobrado();
        }
        modeloXTipo.setRowCount(0);
        for (Map.Entry<String, double[]> e : porTipo.entrySet()) {
            modeloXTipo.addRow(new Object[]{
                e.getKey(),
                (int) e.getValue()[0],
                UIUtils.formatearMoneda(e.getValue()[1])
            });
        }

        // Detalle
        modeloDetalle.setRowCount(0);
        for (Parqueo p : lista) {
            modeloDetalle.addRow(new Object[]{
                p.getPlaca(), p.getTipoVehiculo(),
                UIUtils.formatearFechaHora(p.getHoraEntrada()),
                p.getHoraSalida() != null ? UIUtils.formatearFechaHora(p.getHoraSalida()) : "En parqueadero",
                UIUtils.formatearMoneda(p.getValorCobrado()),
                p.getEstado()
            });
        }
    }
}
