package src;

/** Error de validación al agregar un producto a un pedido. */
public class PedidoException extends Exception {
    private static final long serialVersionUID = 1L;

    public PedidoException(String mensaje) {
        super(mensaje);
    }
}
