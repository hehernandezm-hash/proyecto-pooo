package src;

import java.io.Serializable;

/** Estado persistente del restaurante. */
public class DatosRestaurante implements Serializable {
    private static final long serialVersionUID = 1L;

    private Producto[] productos;
    private Cliente[] clientes;
    private Pedido[] pedidos;
    private Factura[] facturas;
    private LocalRestaurante local;
    private Caja caja;
    private Ventas ventas;
    private Cliente clienteActual;
    private Pedido pedidoActual;

    public DatosRestaurante() {
        this(new Producto[0], new Cliente[0], new Pedido[0], new Factura[0],
                new LocalRestaurante(2, 5), new Caja(), new Ventas(), null, null);
    }

    public DatosRestaurante(Producto[] productos, Cliente[] clientes,
            Pedido[] pedidos, Factura[] facturas,
            LocalRestaurante local, Caja caja) {
        this(productos, clientes, pedidos, facturas, local, caja,
                new Ventas(), null, null);
    }

    public DatosRestaurante(Producto[] productos, Cliente[] clientes,
            Pedido[] pedidos, Factura[] facturas, LocalRestaurante local,
            Caja caja, Ventas ventas, Cliente clienteActual, Pedido pedidoActual) {
        this.productos = productos;
        this.clientes = clientes;
        this.pedidos = pedidos;
        this.facturas = facturas;
        this.local = local;
        this.caja = caja;
        this.ventas = ventas;
        this.clienteActual = clienteActual;
        this.pedidoActual = pedidoActual;
    }

    public Producto[] getProductos() { return productos; }
    public Cliente[] getClientes() { return clientes; }
    public Pedido[] getPedidos() { return pedidos; }
    public Factura[] getFacturas() { return facturas; }
    public LocalRestaurante getLocal() { return local; }
    public Caja getCaja() { return caja; }

    /** Compatible con archivos guardados antes de incorporar el reporte de ventas. */
    public Ventas getVentas() {
        if (ventas == null) ventas = new Ventas();
        return ventas;
    }

    public Cliente getClienteActual() { return clienteActual; }
    public Pedido getPedidoActual() { return pedidoActual; }
}
