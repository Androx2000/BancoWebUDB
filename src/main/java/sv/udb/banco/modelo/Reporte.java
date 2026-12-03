package sv.udb.banco.modelo;

import java.util.List;

/**
 * Resultado de un reporte: título, columnas, filas y una línea de resumen con totales.
 */
public record Reporte(String titulo, String[] columnas, List<Object[]> filas, String resumen) { }
