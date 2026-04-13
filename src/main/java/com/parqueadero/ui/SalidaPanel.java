package com.parqueadero.ui;

import com.parqueadero.dao.ParqueoDAO;
import com.parqueadero.dao.TarifaDAO;
import com.parqueadero.model.Parqueo;
import com.parqueadero.model.Tarifa;
import com.parqueadero.util.CalculadoraTarifa;
import com.parqueadero.util.Session;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;

public class SalidaPanel extends JPanel {

    private final ParqueoDAO parqueoDAO = new ParqueoDAO();
    private final TarifaDAO  tarifaDAO  = new TarifaDAO();

    private JTextField txtPlaca;
    private JLabel lblEntrada, lblTipo, lblZona;
    private JLabel lblTiempo, lblValor;
    private JPanel panelDetalle;
    private JButton btnRegistrarSalida;

    private Parqueo parqueoActual;

    public SalidaPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 16));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel lblTitulo = new JLabel("🚪  Registrar Salida de Vehículo");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        add(lblTitulo, BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new GridBagLayout());
        panelCentro.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;

        // ── BÚSQUEDA ──────────────────────────────────────────
        JPanel panelBusqueda = new JPanel(new GridBagLayout());
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235)),
            BorderFactory.createEmptyBorder(20, 28, 20, 28)
        ));

        GridBagConstraints fb = new GridBagConstraints();
        fb.insets = new Insets(6, 6, 6, 6);
        fb.fill = GridBagConstraints.HORIZONTAL;
        fb.anchor = GridBagConstraints.WEST;

        JLabel lblBuscarTitulo = new JLabel("🔍  Buscar Vehículo por Placa");
        lblBuscarTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBuscarTitulo.setForeground(UIUtils.AZUL_OSCURO);
        fb.gridx = 0; fb.gridy = 0; fb.gridwidth = 3;
        panelBusqueda.add(lblBuscarTitulo, fb);

        fb.gridwidth = 1; fb.gridy = 1;
        panelBusqueda.add(new JLabel("Placa:"), fb);

        txtPlaca = UIUtils.crearTextField(15);
        txtPlaca.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtPlaca.setPreferredSize(new Dimension(200, 40));
        fb.gridx = 1;
        panelBusqueda.add(txtPlaca, fb);

        JButton btnBuscar = UIUtils.crearBoton("🔍  Buscar", UIUtils.AZUL_MEDIO);
        fb.gridx = 2;
        panelBusqueda.add(btnBuscar, fb);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1;
        panelCentro.add(panelBusqueda, gbc);

        // ── DETALLE DEL VEHÍCULO ──────────────────────────────
        panelDetalle = new JPanel(new GridBagLayout());
        panelDetalle.setBackground(Color.WHITE);
        panelDetalle.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 5, 0, 0, UIUtils.AZUL_MEDIO),
            BorderFactory.createEmptyBorder(20, 28, 20, 28)
        ));
        panelDetalle.setVisible(false);

        GridBagConstraints db = new GridBagConstraints();
        db.insets  = new Insets(6, 6, 6, 6);
        db.anchor  = GridBagConstraints.WEST;
        db.fill    = GridBagConstraints.HORIZONTAL;

        JLabel lblDetTitulo = new JLabel("📄  Detalle del Vehículo");
        lblDetTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDetTitulo.setForeground(UIUtils.AZUL_OSCURO);
        db.gridx = 0; db.gridy = 0; db.gridwidth = 4;
        panelDetalle.add(lblDetTitulo, db);

        db.gridwidth = 1;

        // Fila: Tipo vehículo
        db.gridy = 1; db.gridx = 0;
        panelDetalle.add(crearLabelCampo("Tipo de Vehículo:"), db);
        lblTipo = crearLabelValor("-");
        db.gridx = 1;
        panelDetalle.add(lblTipo, db);

        // Fila: Hora entrada
        db.gridx = 2;
        panelDetalle.add(crearLabelCampo("Hora de Entrada:"), db);
        lblEntrada = crearLabelValor("-");
        db.gridx = 3;
        panelDetalle.add(lblEntrada, db);

        // Fila: Zona
        db.gridy = 2; db.gridx = 0;
        panelDetalle.add(crearLabelCampo("Zona/Espacio:"), db);
        lblZona = crearLabelValor("-");
        db.gridx = 1;
        panelDetalle.add(lblZona, db);

        // Fila: Tiempo
        db.gridx = 2;
        panelDetalle.add(crearLabelCampo("Tiempo Total:"), db);
        lblTiempo = crearLabelValor("-");
        lblTiempo.setForeground(UIUtils.AZUL_MEDIO);
        db.gridx = 3;
        panelDetalle.add(lblTiempo, db);

        // Valor a pagar (destacado)
        JPanel panelValor = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelValor.setBackground(new Color(230, 245, 235));
        panelValor.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UIUtils.VERDE),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel lblValorLabel = new JLabel("💰  Valor a Pagar:");
        lblValorLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblValorLabel.setForeground(UIUtils.TEXTO_OSCURO);
        lblValor = new JLabel("$ 0.00");
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValor.setForeground(UIUtils.VERDE);
        panelValor.add(lblValorLabel);
        panelValor.add(lblValor);

        db.gridy = 3; db.gridx = 0; db.gridwidth = 4;
        db.insets = new Insets(12, 6, 12, 6);
        panelDetalle.add(panelValor, db);

        // Botón registrar salida
        btnRegistrarSalida = UIUtils.crearBoton("✔  Confirmar Salida y Pago", UIUtils.VERDE);
        btnRegistrarSalida.setPreferredSize(new Dimension(260, 44));
        db.gridy = 4;
        db.insets = new Insets(8, 6, 6, 6);
        panelDetalle.add(btnRegistrarSalida, db);

        gbc.gridy = 1;
        panelCentro.add(panelDetalle, gbc);

        add(panelCentro, BorderLayout.CENTER);

        // ── EVENTOS ───────────────────────────────────────────
        btnBuscar.addActionListener(e -> buscarVehiculo());
        btnRegistrarSalida.addActionListener(e -> registrarSalida());

        txtPlaca.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_ENTER) buscarVehiculo();
            }
            @Override public void keyReleased(java.awt.event.KeyEvent e) {
                String upper = txtPlaca.getText().toUpperCase();
                int pos = txtPlaca.getCaretPosition();
                txtPlaca.setText(upper);
                txtPlaca.setCaretPosition(Math.min(pos, upper.length()));
            }
        });
    }

    private JLabel crearLabelCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(UIUtils.TEXTO_OSCURO);
        return lbl;
    }

    private JLabel crearLabelValor(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(UIUtils.AZUL_OSCURO);
        return lbl;
    }

    private void buscarVehiculo() {
        String placa = txtPlaca.getText().trim().toUpperCase();
        if (placa.isEmpty()) {
            UIUtils.msgError(this, "Ingrese una placa para buscar.");
            return;
        }

        parqueoActual = parqueoDAO.obtenerActivoPorPlaca(placa);

        if (parqueoActual == null) {
            panelDetalle.setVisible(false);
            UIUtils.msgError(this, "No se encontró un ingreso activo para la placa: " + placa
                + "\n\nVerifique que el vehículo haya registrado su ingreso.");
            return;
        }

        // Calcular tarifa
        LocalDateTime ahora = LocalDateTime.now();
        Tarifa tarifa = tarifaDAO.obtenerPorTipo(parqueoActual.getTipoVehiculo());
        double valor  = CalculadoraTarifa.calcular(parqueoActual.getHoraEntrada(), ahora, tarifa);
        long minutos  = CalculadoraTarifa.minutosTranscurridos(parqueoActual.getHoraEntrada());

        // Mostrar detalle
        lblTipo.setText(parqueoActual.getTipoVehiculo());
        lblEntrada.setText(UIUtils.formatearFechaHora(parqueoActual.getHoraEntrada()));
        lblZona.setText(parqueoActual.getZona() != null && !parqueoActual.getZona().isBlank()
                ? parqueoActual.getZona() : "No asignada");
        lblTiempo.setText(UIUtils.formatearTiempo(minutos));
        lblValor.setText(UIUtils.formatearMoneda(valor));

        panelDetalle.setVisible(true);
        panelDetalle.revalidate();
    }

    private void registrarSalida() {
        if (parqueoActual == null) {
            UIUtils.msgError(this, "Primero busque un vehículo activo.");
            return;
        }

        LocalDateTime ahora  = LocalDateTime.now();
        Tarifa tarifa = tarifaDAO.obtenerPorTipo(parqueoActual.getTipoVehiculo());
        double valor  = CalculadoraTarifa.calcular(parqueoActual.getHoraEntrada(), ahora, tarifa);
        long minutos  = CalculadoraTarifa.minutosTranscurridos(parqueoActual.getHoraEntrada());

        String msg = String.format(
            "¿Confirmar salida y cobro?\n\n" +
            "Placa: %s\nTipo: %s\nEntrada: %s\nSalida: %s\n" +
            "Tiempo: %s\n\n💰 Valor a cobrar: %s",
            parqueoActual.getPlaca(), parqueoActual.getTipoVehiculo(),
            UIUtils.formatearFechaHora(parqueoActual.getHoraEntrada()),
            UIUtils.formatearFechaHora(ahora),
            UIUtils.formatearTiempo(minutos),
            UIUtils.formatearMoneda(valor)
        );

        if (!UIUtils.msgConfirmar(this, msg)) return;

        parqueoActual.setHoraSalida(ahora);
        parqueoActual.setValorCobrado(valor);
        parqueoActual.setIdUsuarioSalida(Session.getUsuario().getId());

        if (parqueoDAO.registrarSalida(parqueoActual)) {
            UIUtils.msgInfo(this, "✅ Salida registrada correctamente.\n\nPlaca: "
                + parqueoActual.getPlaca() + "\nValor cobrado: " + UIUtils.formatearMoneda(valor));

            // Mostrar comprobante
            mostrarComprobante(parqueoActual, minutos, valor);

            // Limpiar
            txtPlaca.setText("");
            panelDetalle.setVisible(false);
            parqueoActual = null;
        } else {
            UIUtils.msgError(this, "❌ Error al registrar la salida.");
        }
    }

    private void mostrarComprobante(Parqueo p, long minutos, double valor) {
        String comprobante = String.format(
            "═══════════════════════════════════\n" +
            "          COMPROBANTE DE SERVICIO\n" +
            "═══════════════════════════════════\n\n" +
            "  Placa        : %s\n" +
            "  Tipo         : %s\n" +
            "  Zona         : %s\n\n" +
            "  Hora entrada : %s\n" +
            "  Hora salida  : %s\n" +
            "  Tiempo total : %s\n\n" +
            "  TOTAL COBRADO: %s\n\n" +
            "  Atendido por : %s\n" +
            "═══════════════════════════════════\n" +
            "        ¡Gracias por su visita!\n" +
            "═══════════════════════════════════",
            p.getPlaca(),
            p.getTipoVehiculo(),
            p.getZona() != null && !p.getZona().isBlank() ? p.getZona() : "N/A",
            UIUtils.formatearFechaHora(p.getHoraEntrada()),
            UIUtils.formatearFechaHora(p.getHoraSalida()),
            UIUtils.formatearTiempo(minutos),
            UIUtils.formatearMoneda(valor),
            Session.getUsuario().getNombre()
        );

        JTextArea ta = new JTextArea(comprobante);
        ta.setFont(new Font("Courier New", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(new Color(250, 255, 250));

        JScrollPane scroll = new JScrollPane(ta);
        scroll.setPreferredSize(new Dimension(400, 320));

        JOptionPane.showMessageDialog(this, scroll, "🧾 Comprobante de Servicio",
                JOptionPane.PLAIN_MESSAGE);
    }
}
