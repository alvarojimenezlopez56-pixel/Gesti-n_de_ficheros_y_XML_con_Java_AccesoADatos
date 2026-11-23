package ad.ra1.servicio;

/**
 * Excepción propia del dominio del taller mecánico (Criterio f).
 * Contiene un mensaje claro y comprensible para el usuario final,
 * preservando la causa técnica original accesible mediante {@link #getCause()}
 * para su diagnóstico en los logs.
 */
public class TallerException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Construye la excepción con un mensaje informativo para el usuario.
     *
     * @param mensaje texto explicativo del error
     */
    public TallerException(String mensaje) {
        super(mensaje);
    }

    /**
     * Construye la excepción con un mensaje de usuario y la causa técnica subyacente encadenada.
     *
     * @param mensaje texto informativo
     * @param causa excepción original capturada
     */
    public TallerException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
