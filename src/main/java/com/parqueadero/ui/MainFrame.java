package com.parqueadero.ui;

import com.parqueadero.util.Session;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JPanel panelMenu;
    private JPanel panelContenido;
    private CardLayout cardLayout;

    private DashboardPanel dashboardPanel;
    private IngresoPanel ingresoPanel;
    private SalidaPanel salidaPanel;
    private VehiculosActivosPanel activosPanel;
    private HistorialPanel historialPanel;
    private TarifaPanel tarifaPanel;
    private UsuarioPanel usuarioPanel;
    private ReportePanel reportePanel;
    private ConfiguracionPanel configuracionPanel;

    public MainFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistema de Parqueadero - " + Session.getUsuario().getNombre()
                 + " [" + Session.getUsuario().getRol() + "]");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── MENÚ LATERAL ──────────────────────────────────────
        panelMenu = new JPanel();
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setBackground(UIUtils.AZUL_OSCURO);
        panelMenu.setPreferredSize(new Dimension(210, 0));

        // Logo/cabecera menú
        JPanel logoPanel = new JPanel(new GridBagLayout());
        logoPanel.setBackground(new Color(15, 35, 65));
        logoPanel.setMaximumSize(new Dimension(210, 100));
        logoPanel.setPreferredSize(new Dimension(210, 100));

        JLabel lblP = new JLabel("P");
        lblP.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblP.setForeground(UIUtils.AMARILLO);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        JLabel lblSistema = new JLabel("PARQUEADERO");
        lblSistema.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSistema.setForeground(Color.WHITE);
        JLabel lblUsuario = new JLabel(Session.getUsuario().getNombre());
        lblUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUsuario.setForeground(UIUtils.AZUL_CLARO);
        infoPanel.add(lblSistema);
        infoPanel.add(lblUsuario);

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(0, 8, 0, 8);
        logoPanel.add(lblP, gc);
        logoPanel.add(infoPanel, gc);

        panelMenu.add(logoPanel);
        panelMenu.add(Box.createVerticalStrut(10));

        agregarBotonMenu("Dashboard",         "DASHBOARD");
        agregarBotonMenu("Registrar Ingreso",  "INGRESO");
        agregarBotonMenu("Registrar Salida",   "SALIDA");
        agregarBotonMenu("Vehiculos Activos",  "ACTIVOS");
        agregarBotonMenu("Historial",          "HISTORIAL");

        if (Session.esAdmin()) {
            JSeparator sep = new JSeparator();
            sep.setForeground(new Color(60, 90, 130));
            sep.setMaximumSize(new Dimension(210, 1));
            panelMenu.add(sep);
            panelMenu.add(Box.createVerticalStrut(4));
            agregarBotonMenu("Tarifas",        "TARIFAS");
            agregarBotonMenu("Usuarios",        "USUARIOS");
            agregarBotonMenu("Reportes",        "REPORTES");
            agregarBotonMenu("Configuracion",   "CONFIG");
        }

        panelMenu.add(Box.createVerticalGlue());
        agregarBotonMenu("Cerrar Sesion",      "LOGOUT", UIUtils.ROJO);

        // ── ÁREA DE CONTENIDO ─────────────────────────────────
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(UIUtils.GRIS_FONDO);

        dashboardPanel     = new DashboardPanel();
        ingresoPanel       = new IngresoPanel();
        salidaPanel        = new SalidaPanel();
        activosPanel       = new VehiculosActivosPanel();
        historialPanel     = new HistorialPanel();
        tarifaPanel        = new TarifaPanel();
        usuarioPanel       = new UsuarioPanel();
        reportePanel       = new ReportePanel();
        configuracionPanel = new ConfiguracionPanel();

        panelContenido.add(dashboardPanel,     "DASHBOARD");
        panelContenido.add(ingresoPanel,       "INGRESO");
        panelContenido.add(salidaPanel,        "SALIDA");
        panelContenido.add(activosPanel,       "ACTIVOS");
        panelContenido.add(historialPanel,     "HISTORIAL");
        panelContenido.add(tarifaPanel,        "TARIFAS");
        panelContenido.add(usuarioPanel,       "USUARIOS");
        panelContenido.add(reportePanel,       "REPORTES");
        panelContenido.add(configuracionPanel, "CONFIG");

        add(panelMenu,      BorderLayout.WEST);
        add(panelContenido, BorderLayout.CENTER);

        cardLayout.show(panelContenido, "DASHBOARD");
    }

    private void agregarBotonMenu(String texto, String card) {
        agregarBotonMenu(texto, card, null);
    }

    private void agregarBotonMenu(final String texto, final String card, Color colorEspecial) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(Color.WHITE);
        final Color colorBase = (colorEspecial != null) ? colorEspecial : UIUtils.AZUL_OSCURO;
        btn.setBackground(colorBase);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(210, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(colorBase.darker());
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(colorBase);
            }
        });

        btn.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if ("LOGOUT".equals(card)) {
                    if (UIUtils.msgConfirmar(MainFrame.this, "Desea cerrar la sesion?")) {
                        Session.cerrar();
                        new LoginFrame().setVisible(true);
                        dispose();
                    }
                } else {
                    // Refrescar panel antes de mostrarlo - compatible Java 11
                    if ("DASHBOARD".equals(card)) {
                        dashboardPanel.refrescar();
                    } else if ("ACTIVOS".equals(card)) {
                        activosPanel.cargarDatos();
                    } else if ("HISTORIAL".equals(card)) {
                        historialPanel.limpiar();
                    }
                    cardLayout.show(panelContenido, card);
                }
            }
        });

        panelMenu.add(btn);
    }
}
