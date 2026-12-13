package src;

import java.io.Serializable;

/**
 * Estado persistente del restaurante. Contiene solo datos del negocio,
 * no elementos de la interfaz.
 */
public class DatosRestaurante implements Serializable {
    private static final long serialVersionUID = 1L;

    private Producto[] productos;
    private Cliente[] clientes;
    private Pedido[] pedidos;
    private Factura[] facturas;
    private LocalRestaurante local;
    private Caja caja;

    public DatosRestaurante() {
        this(new Producto[0], new Cliente[0], new Pedido[0], new Factura[0],
                new LocalRestaurante(2, 5), new Caja());
    }

    public DatosRestaurante(Producto[] productos, Cliente[] clientes,
            Pedido[] pedidos, Factura[] facturas,
            LocalRestaurante local, Caja caja) {
        this.productos = productos;
        this.clientes = clientes;
        this.pedidos = pedidos;
        this.facturas = facturas;
        this.local = local;
        this.caja = caja;
    }

    public Producto[] getProductos() {
        return productos;
    }

    public Cliente[] getClientes() {
        return clientes;
    }

    public Pedido[] getPedidos() {
        return pedidos;
    }

    public Factura[] getFacturas() {
        return facturas;
    }

    public LocalRestaurante getLocal() {
        return local;
    }

    public Caja getCaja() {
        return caja;
    }
}
