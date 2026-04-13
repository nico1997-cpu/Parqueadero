package com.parqueadero.ui;

import com.parqueadero.dao.ParqueoDAO;
import com.parqueadero.dao.TarifaDAO;
import com.parqueadero.model.Parqueo;
import com.parqueadero.model.Tarifa;
import com.parqueadero.util.CalculadoraTarifa;
import com.parqueadero.util.Session;
import com.parqueadero.util.UIUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.List;

public class VehiculosActivosPanel extends JPanel {

    private final ParqueoDAO parqueoDAO = new ParqueoDAO();
    private final TarifaDAO tarifaDAO = new TarifaDAO();

    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JTextField txtBuscar;
    private JLabel lblConteo;

    public VehiculosActivosPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UIUtils.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // ── CABECERA ─────────────────────────────────────────
        JPanel cabecera = new JPanel(new BorderLayout(12, 0));
        cabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("📋  Vehículos Actualmente Parqueados");
        lblTitulo.setFont(UIUtils.FUENTE_TITULO);
        lblTitulo.setForeground(UIUtils.AZUL_OSCURO);
        cabecera.add(lblTitulo, BorderLayout.WEST);

        // Búsqueda en tiempo real
        JPanel panelBuscar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelBuscar.setOpaque(false);
        panelBuscar.add(new JLabel("🔍 Filtrar:"));
        txtBuscar = UIUtils.crearTextField(16);
        txtBuscar.setPreferredSize(new Dimension(200, 34));
        panelBuscar.add(txtBuscar);
        JButton btnRefrescar = UIUtils.crearBoton("🔄 Refrescar", UIUtils.AZUL_MEDIO);
        btnRefrescar.setPreferredSize(new Dimension(130, 34));
        panelBuscar.add(btnRefrescar);
        cabecera.add(panelBuscar, BorderLayout.EAST);

        add(cabecera, BorderLayout.NORTH);

        // ── TABLA ─────────────────────────────────────────────
        String[] columnas = {"ID", "Placa", "Tipo", "Hora Entrada", "Tiempo", "Zona", "Operador", "Observaciones"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabla = new JTable(modeloTabla);
        UIUtils.estilizarTabla(tabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Anchos de columna
        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(7).setPreferredWidth(180);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(210, 220, 235)));
        scroll.setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);

        // ── PIE ───────────────────────────────────────────────
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        pie.setOpaque(false);

        lblConteo = new JLabel("Total activos: 0");
        lblConteo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblConteo.setForeground(UIUtils.AZUL_OSCURO);
        pie.add(lblConteo);

        JButton btnSalida = UIUtils.crearBoton("✔ Dar Salida", UIUtils.VERDE);
        btnSalida.setEnabled(false);
        pie.add(btnSalida);

        if (Session.esAdmin()) {
            JButton btnAnular = UIUtils.crearBoton("⛔ Anular Registro", UIUtils.ROJO);
            btnAnular.setEnabled(false);
            pie.add(btnAnular);

            tabla.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    boolean sel = tabla.getSelectedRow() != -1;
                    btnAnular.setEnabled(sel);
                    btnSalida.setEnabled(sel);
                }
            });

            btnAnular.addActionListener(e -> anularRegistroSeleccionado());
        } else {
            tabla.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting()) {
                    btnSalida.setEnabled(tabla.getSelectedRow() != -1);
                }
            });
        }
        btnSalida.addActionListener(e -> procesarSalidaSeleccionada());

        add(pie, BorderLayout.SOUTH);

        // ── EVENTOS ───────────────────────────────────────────
        btnRefrescar.addActionListener(e -> cargarDatos());

        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filtrar(); }
        });

        cargarDatos();
    }

    public void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Parqueo> activos = parqueoDAO.listarActivos();

        for (Parqueo p : activos) {
            long mins = CalculadoraTarifa.minutosTranscurridos(p.getHoraEntrada());
            modeloTabla.addRow(new Object[]{
                p.getId(),
                p.getPlaca(),
                p.getTipoVehiculo(),
                UIUtils.formatearFechaHora(p.getHoraEntrada()),
                UIUtils.formatearTiempo(mins),
                p.getZona() != null ? p.getZona() : "-",
                "ID: " + p.getIdUsuarioEntrada(),
                p.getObservaciones() != null && !p.getObservaciones().isBlank() ? p.getObservaciones() : "-"
            });
        }

        lblConteo.setText("Total activos: " + activos.size());
        txtBuscar.setText("");
    }

    private void filtrar() {
        String filtro = txtBuscar.getText().trim().toUpperCase();
        if (filtro.isEmpty()) {
            cargarDatos();
            return;
        }

        List<Parqueo> todos = parqueoDAO.listarActivos();
        modeloTabla.setRowCount(0);
        int count = 0;
        for (Parqueo p : todos) {
            if (p.getPlaca().contains(filtro) || p.getTipoVehiculo().contains(filtro)
                    || (p.getZona() != null && p.getZona().toUpperCase().contains(filtro))) {
                long mins = CalculadoraTarifa.minutosTranscurridos(p.getHoraEntrada());
                modeloTabla.addRow(new Object[]{
                    p.getId(), p.getPlaca(), p.getTipoVehiculo(),
                    UIUtils.formatearFechaHora(p.getHoraEntrada()),
                    UIUtils.formatearTiempo(mins),
                    p.getZona() != null ? p.getZona() : "-",
                    "ID: " + p.getIdUsuarioEntrada(),
                    p.getObservaciones() != null && !p.getObservaciones().isBlank() ? p.getObservaciones() : "-"
                });
                count++;
            }
        }
        lblConteo.setText("Mostrando: " + count + " resultados");
    }

    private void anularRegistroSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row == -1) return;

        int id = (int) tabla.getValueAt(row, 0);
        String placa = (String) tabla.getValueAt(row, 1);

        String motivo = JOptionPane.showInputDialog(this, 
            "¿Motivo para anular el registro de la placa " + placa + "?", 
            "Anular Registro", JOptionPane.WARNING_MESSAGE);
        
        if (motivo != null && !motivo.trim().isEmpty()) {
            if (parqueoDAO.anular(id, motivo.trim(), Session.getUsuario().getId())) {
                UIUtils.msgInfo(this, "Registro anulado correctamente.");
                cargarDatos();
            } else {
                UIUtils.msgError(this, "Error al anular el registro.");
            }
        } else if (motivo != null) {
            UIUtils.msgError(this, "Debe especificar un motivo válido.");
        }
    }

    private void procesarSalidaSeleccionada() {
        int row = tabla.getSelectedRow();
        if (row == -1) return;

        int id = (int) tabla.getValueAt(row, 0);
        String placa = (String) tabla.getValueAt(row, 1);

        Parqueo parqueoActual = parqueoDAO.obtenerActivoPorPlaca(placa);
        if (parqueoActual == null) {
            UIUtils.msgError(this, "No se encontró el ingreso activo para la placa: " + placa);
            return;
        }

        LocalDateTime ahora = LocalDateTime.now();
        Tarifa tarifa = tarifaDAO.obtenerPorTipo(parqueoActual.getTipoVehiculo());
        double valor = CalculadoraTarifa.calcular(parqueoActual.getHoraEntrada(), ahora, tarifa);
        long minutos = CalculadoraTarifa.minutosTranscurridos(parqueoActual.getHoraEntrada());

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

            mostrarComprobante(parqueoActual, minutos, valor);
            cargarDatos(); // Refresh table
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

        JOptionPane.showMessageDialog(this, scroll, "🧾 Comprobante de Servicio", JOptionPane.PLAIN_MESSAGE);
    }
}
