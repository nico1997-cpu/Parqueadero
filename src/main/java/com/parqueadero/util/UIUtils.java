package com.parqueadero.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UIUtils {

    // ── PALETA DE COLORES ─────────────────────────────────────
    public static final Color AZUL_OSCURO   = new Color(26,  54, 93);
    public static final Color AZUL_MEDIO    = new Color(44, 103, 168);
    public static final Color AZUL_CLARO    = new Color(91, 155, 213);
    public static final Color VERDE         = new Color(70, 168, 100);
    public static final Color ROJO          = new Color(192, 57, 43);
    public static final Color AMARILLO      = new Color(241, 196, 15);
    public static final Color GRIS_FONDO    = new Color(245, 247, 250);
    public static final Color GRIS_TABLA    = new Color(236, 240, 245);
    public static final Color BLANCO        = Color.WHITE;
    public static final Color TEXTO_OSCURO  = new Color(44, 62, 80);

    // ── FUENTES ───────────────────────────────────────────────
    public static final Font FUENTE_TITULO  = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FUENTE_LABEL   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_BOTON   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_TABLE   = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_HEADER  = new Font("Segoe UI", Font.BOLD, 12);

    // ── FORMATOS ──────────────────────────────────────────────
    public static final DateTimeFormatter FMT_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    public static final DateTimeFormatter FMT_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DecimalFormat FMT_MONEDA =
            (DecimalFormat) NumberFormat.getNumberInstance();

    static {
        FMT_MONEDA.applyPattern("$ #,##0.00");
    }

    // ── BOTÓN ESTILIZADO ──────────────────────────────────────
    public static JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_BOTON);
        btn.setBackground(fondo);
        btn.setForeground(BLANCO);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 38));
        return btn;
    }

    // ── CAMPO DE TEXTO ESTILIZADO ─────────────────────────────
    public static JTextField crearTextField(int columnas) {
        JTextField tf = new JTextField(columnas);
        tf.setFont(FUENTE_LABEL);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 200, 220), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    // ── PANEL TARJETA ─────────────────────────────────────────
    public static JPanel crearTarjeta(String titulo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BLANCO);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 220, 235), 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        if (titulo != null && !titulo.isBlank()) {
            JLabel lbl = new JLabel(titulo);
            lbl.setFont(FUENTE_HEADER);
            lbl.setForeground(AZUL_OSCURO);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
            panel.add(lbl, BorderLayout.NORTH);
        }
        return panel;
    }

    // ── TABLA ESTILIZADA ──────────────────────────────────────
    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_TABLE);
        tabla.setRowHeight(26);
        tabla.setGridColor(new Color(220, 230, 240));
        tabla.setSelectionBackground(AZUL_CLARO);
        tabla.setSelectionForeground(BLANCO);
        tabla.getTableHeader().setFont(FUENTE_HEADER);
        tabla.getTableHeader().setBackground(AZUL_OSCURO);
        tabla.getTableHeader().setForeground(BLANCO);
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) setBackground(row % 2 == 0 ? BLANCO : GRIS_TABLA);
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });
    }

    // ── MENSAJE HELPERS ───────────────────────────────────────
    public static void msgInfo(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void msgError(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean msgConfirmar(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Confirmación",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ── FORMATO TIEMPO ────────────────────────────────────────
    public static String formatearTiempo(long minutos) {
        long horas = minutos / 60;
        long mins  = minutos % 60;
        return horas + "h " + mins + "min";
    }

    public static String formatearFechaHora(LocalDateTime ldt) {
        return ldt != null ? FMT_FECHA_HORA.format(ldt) : "-";
    }

    public static String formatearMoneda(double valor) {
        return FMT_MONEDA.format(valor);
    }
}
