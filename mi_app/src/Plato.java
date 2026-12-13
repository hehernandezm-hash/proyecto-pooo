package src;

import java.io.Serializable;

public class Plato extends Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    public Plato(String nombre, int precio, int cantidad) {
        super(nombre, precio, cantidad);
    }

    @Override
    public int CalcularTotal() {
        return getPrecio() * getCantidad();
    }

    @Override
    public String getCategoria() { return "Plato"; }

    @Override
    public Producto copiar(int cantidad) {
        return new Plato(getNombre(), getPrecio(), cantidad);
    }
}