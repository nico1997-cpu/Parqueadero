package com.parqueadero.util;

import com.parqueadero.model.Tarifa;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Motor de cálculo de tarifas.
 * Regla: se cobra por hora completa o fracción.
 * Los primeros 15 minutos son gratuitos.
 */
public class CalculadoraTarifa {

    private static final int MINUTOS_GRACIA = 15;

    /**
     * Calcula el valor a cobrar.
     * @param entrada  Hora de entrada
     * @param salida   Hora de salida
     * @param tarifa   Tarifa vigente para el tipo de vehículo
     * @return         Valor a cobrar en pesos
     */
    public static double calcular(LocalDateTime entrada, LocalDateTime salida, Tarifa tarifa) {
        // Corrección: validar que los valores no vengan nulos para evitar NullPointerException
        if (entrada == null || salida == null || tarifa == null) return 0;

        long minutos = ChronoUnit.MINUTES.between(entrada, salida);

        // Corrección: evitar cálculos con minutos negativos (salida antes de la entrada)
        if (minutos < 0) return 0;

        // Período de gracia
        if (minutos <= MINUTOS_GRACIA) return 0;

        // Fracción de hora: cada hora o fracción se cobra completa
        double horas = Math.ceil((double) minutos / 60.0);
        return horas * tarifa.getValorHora();
    }

    /**
     * Retorna los minutos transcurridos entre entrada y ahora.
     */
    public static long minutosTranscurridos(LocalDateTime entrada) {
        if (entrada == null) return 0; // Corrección
        long minutos = ChronoUnit.MINUTES.between(entrada, LocalDateTime.now());
        return Math.max(minutos, 0); // Corrección para no dar minutos negativos
    }

    // --- MAIN DE PRUEBAS ---
    // Agregado para que puedas ejecutar "este programa" (esta clase) y verificar la lógica
    public static void main(String[] args) {
        System.out.println("--- PRUEBAS DE CÁLCULO DE TARIFA ---");
        
        Tarifa tarifaAuto = new Tarifa();
        tarifaAuto.setTipoVehiculo("CARRO");
        tarifaAuto.setValorHora(3000); // 3000 pesos por hora

        LocalDateTime ahora = LocalDateTime.now();

        // Prueba 1: Menos de 15 minutos (Debe redondear a 0 por minutos de gracia)
        LocalDateTime entrada1 = ahora.minusMinutes(10);
        System.out.println("Prueba 1 (10 mins, Gracia): $" + calcular(entrada1, ahora, tarifaAuto));

        // Prueba 2: 45 minutos (Debe cobrar 1 hora completa)
        LocalDateTime entrada2 = ahora.minusMinutes(45);
        System.out.println("Prueba 2 (45 mins, 1 hora): $" + calcular(entrada2, ahora, tarifaAuto));

        // Prueba 3: 65 minutos (Debe cobrar 2 horas completas por pasarse 5 min)
        LocalDateTime entrada3 = ahora.minusMinutes(65);
        System.out.println("Prueba 3 (65 mins, 2 horas): $" + calcular(entrada3, ahora, tarifaAuto));
        
        // Prueba 4: Valores nulos (Error que ahora fue corregido)
        System.out.println("Prueba 4 (Valores nulos corregido): $" + calcular(null, ahora, tarifaAuto));
        System.out.println("------------------------------------");
    }
}
