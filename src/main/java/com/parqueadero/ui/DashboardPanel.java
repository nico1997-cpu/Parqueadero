package com.parqueadero.ui;

import com.parqueadero.dao.ConfiguracionDAO;
import com.parqueadero.dao.ParqueoDAO;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DashboardPanel extends JPanel {

    private final ParqueoDAO parqueoDAO = new ParqueoDAO();
    private final ConfiguracionDAO configDAO = new ConfiguracionDAO();

    private JLabel lblOcupados;
    private JLabel lblDisponibles;
    private JLabel lblTotal;
    private JLabel lblPorcentaje;
    private JLabel lblRecaudoHoy;
    private JLabel lblMovimientosHoy;
    private JProgressBar barraOcupacion;

    public DashboardPanel() {
        initComponents();
        refrescar();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // ── TÍTULO ────────────────────────────────────────────
        JLabel lblTitulo = new JLabel("📊  Dashboard - Ocupación en Tiempo Real");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        // ── CENTRO: TARJETAS + BARRA ──────────────────────────
        JPanel panelCentro = new JPanel(new GridBagLayout());
        panelCentro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.BOTH;

        // Tarjeta: Ocupados
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1; gbc.weighty = 0.4;
        panelCentro.add(crearTarjetaMetrica("🚗 Vehículos Activos", "0",
                UIUtils.AZUL_MEDIO, true), gbc);

        // Tarjeta: Disponibles
        gbc.gridx = 1;
        panelCentro.add(crearTarjetaMetrica("✅ Cupos Disponibles", "0",
                UIUtils.VERDE, false), gbc);

        // Tarjeta: Total
        gbc.gridx = 2;
        panelCentro.add(crearTarjetaMetrica("🏢 Capacidad Total", "0",
                UIUtils.AZUL_OSCURO, false), gbc);

        // Tarjeta: Recaudo hoy
        gbc.gridx = 0; gbc.gridy = 1;
        panelCentro.add(crearTarjetaMetrica("💰 Recaudo Hoy", "$ 0.00",
                UIUtils.VERDE, false), gbc);

        // Tarjeta: Movimientos hoy
        gbc.gridx = 1;
        panelCentro.add(crearTarjetaMetrica("📋 Salidas Hoy", "0",
                UIUtils.AMARILLO, false), gbc);

        // Tarjeta: Porcentaje
        gbc.gridx = 2;
        panelCentro.add(crearTarjetaMetrica("📈 Ocupación %", "0%",
                UIUtils.AZUL_CLARO, false), gbc);

        // Barra de ocupación
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3; gbc.weighty = 0.2;
        panelCentro.add(crearPanelBarra(), gbc);

        add(panelCentro, BorderLayout.CENTER);

        // ── BOTÓN REFRESCAR ───────────────────────────────────
        JButton btnRefrescar = UIUtils.crearBoton("🔄  Refrescar", UIUtils.AZUL_MEDIO);
        btnRefrescar.addActionListener(e -> refrescar());
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelSur.setOpaque(false);
        panelSur.add(btnRefrescar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private JPanel crearTarjetaMetrica(String titulo, String valor, Color color, boolean guardar) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, color),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTit.setForeground(UIUtils.TEXTO_OSCURO);

        JLabel lblVal = new JLabel(valor, SwingConstants.CENTER);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblVal.setForeground(color);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 0; g.anchor = GridBagConstraints.CENTER;
        panel.add(lblTit, g);
        g.gridy = 1;
        panel.add(lblVal, g);

        // Guardar referencia según tipo
        if (titulo.contains("Activos"))      lblOcupados       = lblVal;
        if (titulo.contains("Disponibles"))  lblDisponibles    = lblVal;
        if (titulo.contains("Capacidad"))    lblTotal          = lblVal;
        if (titulo.contains("Recaudo"))      lblRecaudoHoy     = lblVal;
        if (titulo.contains("Salidas"))      lblMovimientosHoy = lblVal;
        if (titulo.contains("Ocupación %"))  lblPorcentaje     = lblVal;

        return panel;
    }

    private JPanel crearPanelBarra() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));

        JLabel lblBarra = new JLabel("📊  Nivel de Ocupación del Parqueadero");
        lblBarra.setFont(UIUtils.FUENTE_HEADER);
        lblBarra.setForeground(UIUtils.AZUL_OSCURO);

        barraOcupacion = new JProgressBar(0, 100);
        barraOcupacion.setStringPainted(true);
        barraOcupacion.setFont(new Font("Segoe UI", Font.BOLD, 13));
        barraOcupacion.setPreferredSize(new Dimension(0, 30));
        barraOcupacion.setForeground(UIUtils.VERDE);

        panel.add(lblBarra, BorderLayout.NORTH);
        panel.add(barraOcupacion, BorderLayout.CENTER);
        return panel;
    }

    public void refrescar() {
        int capacidad  = configDAO.getCapacidadTotal();
        int ocupados   = parqueoDAO.contarActivos();
        int disponibles = Math.max(0, capacidad - ocupados);
        int porcentaje = capacidad > 0 ? (int)((ocupados * 100.0) / capacidad) : 0;

        String fecha = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Object[] reporte = parqueoDAO.reporteDiario(fecha);
        int salidas  = (int) reporte[0];
        double recaudo = (double) reporte[1];

        lblOcupados.setText(String.valueOf(ocupados));
        lblDisponibles.setText(String.valueOf(disponibles));
        lblTotal.setText(String.valueOf(capacidad));
        lblPorcentaje.setText(porcentaje + "%");
        lblRecaudoHoy.setText(UIUtils.formatearMoneda(recaudo));
        lblMovimientosHoy.setText(String.valueOf(salidas));

        barraOcupacion.setValue(porcentaje);
        barraOcupacion.setString(porcentaje + "% (" + ocupados + " de " + capacidad + " cupos)");

        // Color barra según nivel
        if (porcentaje >= 90)      barraOcupacion.setForeground(UIUtils.ROJO);
        else if (porcentaje >= 70) barraOcupacion.setForeground(UIUtils.AMARILLO);
        else                       barraOcupacion.setForeground(UIUtils.VERDE);
    }
}
