package exceptions;

/** Permite distinguir errores de identificación de otros datos incorrectos. */
public class RutInvalidoException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;
    public RutInvalidoException() { super("RUT inválido. Revise el número y su dígito verificador."); }
    @Override public String toString() { return getMessage(); }
}
