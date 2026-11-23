package ad.ra1.modelo;

import java.math.BigDecimal;

/**
 * Representa un vehículo en el taller mecánico.
 * Es un {@code record}: clase de datos inmutable.
 *
 * @param id          identificador numérico del vehículo/orden
 * @param matricula   matrícula del vehículo (obligatoria)
 * @param modelo      marca y modelo comercial del vehículo
 * @param coste       coste presupuestado en euros (nunca negativo)
 * @param kilometros  kilometraje actual del vehículo (nunca negativo)
 */
public record Vehiculo(int id, String matricula, String modelo, BigDecimal coste, int kilometros) {

    /** Validación de negocio: datos incoherentes impiden instanciar el objeto. */
    public Vehiculo {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("El vehículo " + id + " debe tener una matrícula válida");
        }
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El vehículo " + id + " debe tener un modelo especificado");
        }
        if (coste == null || coste.signum() < 0) {
            throw new IllegalArgumentException("El vehículo " + id + " tiene un coste no válido");
        }
        if (kilometros < 0) {
            throw new IllegalArgumentException("El vehículo " + id + " tiene kilometraje negativo");
        }
    }
}
