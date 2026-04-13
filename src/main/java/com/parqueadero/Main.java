package com.parqueadero;

import com.parqueadero.ui.LoginFrame;
import javax.swing.*;
import java.awt.*;

/**
 * Clase principal / Iniciador del sistema.
 * Muestra una pantalla de carga y luego abre la ventana de Iniciar Sesión.
 */
public class Main {
    public static void main(String[] args) {
        // 1. Configurar aspecto visual (Look and Feel del sistema operativo)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // 2. Crear una ventana de Iniciador (Splash Screen)
        JWindow iniciador = new JWindow();
        JPanel panelCarga = new JPanel(new BorderLayout());
        panelCarga.setBackground(new Color(25, 35, 55)); // Azul oscuro
        panelCarga.setBorder(BorderFactory.createLineBorder(new Color(10, 150, 255), 3)); // Borde azul claro

        JLabel lblTitulo = new JLabel("Iniciando Sistema Parqueadero...", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(Color.WHITE);
        
        JProgressBar barraCarga = new JProgressBar();
        barraCarga.setStringPainted(true);
        barraCarga.setForeground(new Color(10, 150, 255));
        barraCarga.setBackground(Color.DARK_GRAY);

        panelCarga.add(lblTitulo, BorderLayout.CENTER);
        panelCarga.add(barraCarga, BorderLayout.SOUTH);

        iniciador.getContentPane().add(panelCarga);
        iniciador.setSize(400, 120);
        iniciador.setLocationRelativeTo(null); // Centrar en pantalla
        iniciador.setVisible(true);

        // 3. Tarea en segundo plano para simular o realizar la carga real
        new Thread(() -> {
            try {
                // Simulación de los pasos de inicio del programa
                for (int i = 0; i <= 100; i += 5) {
                    Thread.sleep(60); 
                    barraCarga.setValue(i);
                    if (i == 30) lblTitulo.setText("Cargando base de datos...");
                    if (i == 60) lblTitulo.setText("Configurando interfaz gráfica...");
                    if (i == 90) lblTitulo.setText("Listo para iniciar...");
                }
                
                // 4. Una vez completado, abrir la aplicación
                SwingUtilities.invokeLater(() -> {
                    iniciador.dispose(); // Cerrar iniciador
                    new LoginFrame().setVisible(true); // Mostrar el Login
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}
