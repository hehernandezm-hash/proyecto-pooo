package src;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** Interfaz de escritorio del sistema del restaurante. */
public class InterfazRestaurante extends JFrame {
    private static final Color FONDO = new Color(246, 244, 236);
    private static final Color VERDE = new Color(31, 91, 68);
    private static final Color VERDE_CLARO = new Color(226, 238, 229);
    private static final Color TINTA = new Color(39, 48, 42);
    private static final Color NARANJA = new Color(221, 143, 57);
    private static final Color ROJO = new Color(179, 75, 62);

    private final LocalRestaurante local;
    private final Caja caja;
    private Ventas ventas;
    private final Buscador buscador = new Buscador();
    private final List<Producto> productos = new ArrayList<>();
    private final List<Producto> productosVisibles = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();
    private final List<Factura> facturas = new ArrayList<>();

    private final DefaultTableModel modeloProductos = new DefaultTableModel(
            new Object[]{"Producto", "Categoría", "Precio", "Existencias"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private JTable tablaProductos;
    private JTextField busquedaProducto;
    private JTextField nombreProducto;
    private JTextField precioProducto;
    private JTextField cantidadProducto;
    private JComboBox<String> categoriaProducto;
    private JPanel panelMesas;
    private JTextField nombreCliente;
    private JComboBox<String> mesaCliente;
    private JComboBox<Producto> selectorProducto;
    private JSpinner cantidadPedido;
    private JTextArea detallePedido;
    private JTextArea pedidosPendientes;
    private Pedido pedidoActual;
    private Cliente clienteActual;
    private JComboBox<String> selectorCobro;
    private JComboBox<String> metodoPago;
    private JTextArea reporte;
    private JLabel etiquetaEstado;

    public InterfazRestaurante() throws IOException, ClassNotFoundException {
        DatosRestaurante datos = Archivos.cargar();
        this.local = datos.getLocal() == null ? new LocalRestaurante(2, 5) : datos.getLocal();
        this.caja = datos.getCaja() == null ? new Caja() : datos.getCaja();
        this.ventas = datos.getVentas();
        if (datos.getProductos() != null) java.util.Collections.addAll(productos, datos.getProductos());
        if (datos.getClientes() != null) java.util.Collections.addAll(clientes, datos.getClientes());
        if (datos.getPedidos() != null) java.util.Collections.addAll(pedidos, datos.getPedidos());
        if (datos.getFacturas() != null) java.util.Collections.addAll(facturas, datos.getFacturas());
        this.clienteActual = datos.getClienteActual();
        this.pedidoActual = datos.getPedidoActual();

        setTitle("Ricos BBQ | Administración del restaurante");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                if (guardarEstado()) dispose();
            }
        });
        setMinimumSize(new Dimension(1000, 680));
        setSize(1180, 760);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
        setLayout(new BorderLayout(0, 0));
        add(crearEncabezado(), BorderLayout.NORTH);

        JTabbedPane pestañas = new JTabbedPane();
        pestañas.setFont(new Font("SansSerif", Font.BOLD, 14));
        pestañas.setBackground(FONDO);
        pestañas.addTab("  Inventario  ", crearPanelInventario());
        pestañas.addTab("  Mesas  ", crearPanelMesas());
        pestañas.addTab("  Pedidos  ", crearPanelPedidos());
        pestañas.addTab("  Caja  ", crearPanelCaja());
        pestañas.addTab("  Reportes  ", crearPanelReportes());
        pestañas.setBorder(BorderFactory.createEmptyBorder(12, 18, 16, 18));
        add(pestañas, BorderLayout.CENTER);
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(VERDE);
        header.setBorder(BorderFactory.createEmptyBorder(18, 26, 18, 26));
        JLabel nombre = new JLabel("RICOS BBQ");
        nombre.setForeground(Color.WHITE);
        nombre.setFont(new Font("SansSerif", Font.BOLD, 24));
        JLabel subtitulo = new JLabel("  ·  Administración del restaurante");
        subtitulo.setForeground(new Color(223, 235, 225));
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        JPanel titulos = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titulos.setOpaque(false);
        titulos.add(nombre);
        titulos.add(subtitulo);
        etiquetaEstado = new JLabel("Sistema listo");
        etiquetaEstado.setForeground(Color.WHITE);
        etiquetaEstado.setFont(new Font("SansSerif", Font.PLAIN, 13));
        header.add(titulos, BorderLayout.WEST);
        header.add(etiquetaEstado, BorderLayout.EAST);
        return header;
    }

    private JPanel crearPanelInventario() {
        JPanel root = panelBase(new BorderLayout(18, 12));
        root.add(titulo("Inventario", "Crea, consulta y actualiza los productos disponibles."), BorderLayout.NORTH);

        JPanel formulario = tarjeta(new GridLayout(0, 1, 8, 8));
        formulario.setPreferredSize(new Dimension(270, 0));
        formulario.add(etiquetaCampo("Nombre del producto"));
        nombreProducto = new JTextField();
        formulario.add(nombreProducto);
        formulario.add(etiquetaCampo("Categoría"));
        categoriaProducto = new JComboBox<>(new String[]{"Plato", "Bebida", "Bebida alcohólica", "Postre"});
        formulario.add(categoriaProducto);
        formulario.add(etiquetaCampo("Precio ($)"));
        precioProducto = new JTextField();
        formulario.add(precioProducto);
        formulario.add(etiquetaCampo("Unidades disponibles"));
        cantidadProducto = new JTextField();
        formulario.add(cantidadProducto);
        JButton crear = boton("Agregar producto", VERDE);
        crear.addActionListener(e -> agregarProducto());
        formulario.add(crear);
        JButton editar = boton("Editar seleccionado", NARANJA);
        editar.addActionListener(e -> editarProducto());
        formulario.add(editar);
        JButton eliminar = boton("Eliminar seleccionado", ROJO);
        eliminar.addActionListener(e -> eliminarProducto());
        formulario.add(eliminar);

        tablaProductos = new JTable(modeloProductos);
        tablaProductos.setRowHeight(30);
        tablaProductos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaProductos.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        JPanel listado = tarjeta(new BorderLayout(8, 8));
        JPanel cabeceraListado = new JPanel(new BorderLayout(8, 8));
        cabeceraListado.setOpaque(false);
        cabeceraListado.add(etiquetaCampo("Productos registrados"), BorderLayout.NORTH);
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        busqueda.setOpaque(false);
        busquedaProducto = new JTextField(14);
        JButton buscar = boton("Buscar", VERDE);
        buscar.addActionListener(e -> refrescarProductos());
        JButton verTodos = boton("Ver todos", NARANJA);
        verTodos.addActionListener(e -> { busquedaProducto.setText(""); refrescarProductos(); });
        busqueda.add(new JLabel("Nombre/categoría"));
        busqueda.add(busquedaProducto);
        busqueda.add(buscar);
        busqueda.add(verTodos);
        cabeceraListado.add(busqueda, BorderLayout.SOUTH);
        listado.add(cabeceraListado, BorderLayout.NORTH);
        listado.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);
        root.add(formulario, BorderLayout.WEST);
        root.add(listado, BorderLayout.CENTER);
        refrescarProductos();
        return root;
    }

    private void agregarProducto() {
        try {
            String nombre = nombreProducto.getText().trim();
            int precio = Integer.parseInt(precioProducto.getText().trim());
            int cantidad = Integer.parseInt(cantidadProducto.getText().trim());
            if (nombre.isEmpty() || precio <= 0 || cantidad < 0) {
                throw new IllegalArgumentException("Escribe un nombre, un precio positivo y existencias desde cero.");
            }
            String categoria = (String) categoriaProducto.getSelectedItem();
            Producto nuevo;
            switch (categoria) {
                case "Bebida": nuevo = new Bebida(nombre, precio, cantidad, false); break;
                case "Bebida alcohólica": nuevo = new Bebida(nombre, precio, cantidad, true); break;
                case "Postre": nuevo = new Postre(nombre, precio, cantidad); break;
                default: nuevo = new Plato(nombre, precio, cantidad);
            }
            productos.add(nuevo);
            nombreProducto.setText(""); precioProducto.setText(""); cantidadProducto.setText("");
            refrescarProductos();
            refrescarSelectorProductos();
            actualizarEstado("Producto agregado: " + nombre);
            guardarEstado();
        } catch (NumberFormatException ex) {
            aviso("El precio y las existencias deben ser números enteros.");
        } catch (IllegalArgumentException ex) {
            aviso(ex.getMessage());
        }
    }

    private void editarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila < 0) { aviso("Selecciona un producto de la tabla."); return; }
        Producto producto = productosVisibles.get(tablaProductos.convertRowIndexToModel(fila));
        JTextField precio = new JTextField(String.valueOf(producto.getPrecio()));
        JTextField stock = new JTextField(String.valueOf(producto.getCantidad()));
        Object[] campos = {"Precio nuevo", precio, "Existencias nuevas", stock};
        if (JOptionPane.showConfirmDialog(this, campos, "Editar " + producto.getNombre(), JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            int nuevoPrecio = Integer.parseInt(precio.getText().trim());
            int nuevoStock = Integer.parseInt(stock.getText().trim());
            if (nuevoPrecio <= 0 || nuevoStock < 0) { aviso("El precio debe ser positivo y las existencias no pueden ser negativas."); return; }
            producto.setPrecio(nuevoPrecio);
            producto.setCantidad(nuevoStock);
            refrescarProductos();
            refrescarSelectorProductos();
            actualizarEstado("Producto actualizado: " + producto.getNombre());
            guardarEstado();
        } catch (NumberFormatException ex) { aviso("Precio y existencias deben ser números enteros."); }
    }

    private void eliminarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila < 0) { aviso("Selecciona un producto de la tabla."); return; }
        Producto elegido = productosVisibles.get(tablaProductos.convertRowIndexToModel(fila));
        if (JOptionPane.showConfirmDialog(this, "¿Eliminar " + elegido.getNombre() + " del inventario?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            productos.remove(elegido);
            refrescarProductos();
            refrescarSelectorProductos();
            actualizarEstado("Producto eliminado");
            guardarEstado();
        }
    }

    private void refrescarProductos() {
        if (modeloProductos == null) return;
        modeloProductos.setRowCount(0);
        productosVisibles.clear();
        String consulta = busquedaProducto == null ? "" : busquedaProducto.getText().trim();
        Producto[] resultado = consulta.isEmpty()
                ? productos.toArray(new Producto[0])
                : buscador.buscar(productos.toArray(new Producto[0]), consulta);
        for (Producto p : resultado) {
            productosVisibles.add(p);
            modeloProductos.addRow(new Object[]{p.getNombre(), p.getCategoria(), "$" + p.getPrecio(), p.getCantidad()});
        }
    }

    private JPanel crearPanelMesas() {
        JPanel root = panelBase(new BorderLayout(12, 12));
        root.add(titulo("Mesas", "Selecciona una mesa para consultar su estado o cambiarlo."), BorderLayout.NORTH);
        panelMesas = new JPanel(new GridLayout(local.getFilas(), local.getColumnas(), 12, 12));
        panelMesas.setOpaque(false);
        panelMesas.setBorder(BorderFactory.createEmptyBorder(10, 30, 20, 30));
        root.add(panelMesas, BorderLayout.CENTER);
        refrescarMesas();
        return root;
    }

    private void refrescarMesas() {
        if (panelMesas == null) return;
        panelMesas.removeAll();
        for (int f = 1; f <= local.getFilas(); f++) {
            for (int c = 1; c <= local.getColumnas(); c++) {
                final int fila = f, columna = c;
                Mesa mesa = local.getMesa(f, c);
                JButton b = new JButton("Mesa " + mesa.getNumero() + "\n" + estadoMesa(mesa));
                b.setFont(new Font("SansSerif", Font.BOLD, 16));
                b.setFocusPainted(false);
                b.setBackground(colorMesa(mesa));
                b.setForeground(estadoMesa(mesa).equals("Libre") ? VERDE : Color.WHITE);
                b.addActionListener(e -> cambiarEstadoMesa(fila, columna));
                panelMesas.add(b);
            }
        }
        panelMesas.revalidate(); panelMesas.repaint();
        refrescarSelectorMesas();
    }

    private String estadoMesa(Mesa mesa) {
        if (mesa.getOcupada()) return "Ocupada";
        if (mesa.getReservada()) return "Reservada";
        return "Libre";
    }

    private Color colorMesa(Mesa mesa) {
        if (mesa.getOcupada()) return ROJO;
        if (mesa.getReservada()) return NARANJA;
        return VERDE_CLARO;
    }

    private void cambiarEstadoMesa(int fila, int columna) {
        Mesa mesa = local.getMesa(fila, columna);
        String estado = estadoMesa(mesa);
        Object[] opciones = estado.equals("Libre") ? new Object[]{"Ocupar", "Reservar", "Cancelar"}
                : estado.equals("Reservada") ? new Object[]{"Liberar reserva", "Ocupar", "Cancelar"}
                : new Object[]{"Liberar", "Cancelar"};
        int opcion = JOptionPane.showOptionDialog(this, "Mesa " + mesa.getNumero() + " · " + estado,
                "Estado de mesa", JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
        if (opcion < 0 || opcion >= opciones.length - 1) return;
        String accion = opciones[opcion].toString();
        boolean ok;
        switch (accion) {
            case "Ocupar": ok = local.ocuparMesa(fila, columna); break;
            case "Reservar": ok = local.reservarMesa(fila, columna); break;
            case "Liberar reserva": ok = mesa.cancelarReserva(); break;
            default: ok = local.liberarMesa(fila, columna);
        }
        if (!ok) aviso("No se pudo cambiar el estado de esa mesa.");
        else actualizarEstado("Mesa " + mesa.getNumero() + ": " + estadoMesa(mesa));
        refrescarMesas();
        guardarEstado();
    }

    private JPanel crearPanelPedidos() {
        JPanel root = panelBase(new BorderLayout(14, 12));
        root.add(titulo("Pedidos", "Asigna una mesa, agrega productos y confirma el pedido."), BorderLayout.NORTH);
        JPanel flujo = tarjeta(new BorderLayout(10, 10));
        JPanel clienteForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        clienteForm.setOpaque(false);
        clienteForm.add(etiquetaCampo("Nombre del cliente"));
        nombreCliente = new JTextField(14);
        clienteForm.add(nombreCliente);
        clienteForm.add(etiquetaCampo("Mesa libre"));
        mesaCliente = new JComboBox<>();
        mesaCliente.setPreferredSize(new Dimension(115, 28));
        clienteForm.add(mesaCliente);
        JButton iniciar = boton("Iniciar pedido", VERDE);
        iniciar.addActionListener(e -> iniciarPedido());
        clienteForm.add(iniciar);
        flujo.add(clienteForm, BorderLayout.NORTH);

        JPanel lineaPedido = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        lineaPedido.setOpaque(false);
        selectorProducto = new JComboBox<>();
        selectorProducto.setPreferredSize(new Dimension(220, 30));
        cantidadPedido = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        JButton agregar = boton("Agregar producto", NARANJA);
        agregar.addActionListener(e -> agregarAlPedido());
        lineaPedido.add(etiquetaCampo("Producto")); lineaPedido.add(selectorProducto);
        lineaPedido.add(etiquetaCampo("Cantidad")); lineaPedido.add(cantidadPedido); lineaPedido.add(agregar);
        JButton finalizar = boton("Confirmar pedido", VERDE);
        finalizar.addActionListener(e -> finalizarPedido());
        JButton cancelar = boton("Cancelar pedido", ROJO);
        cancelar.addActionListener(e -> cancelarPedido());
        lineaPedido.add(finalizar); lineaPedido.add(cancelar);

        detallePedido = areaTexto(10, 40);
        JPanel detalle = tarjeta(new BorderLayout(8, 8));
        detalle.add(etiquetaCampo("Pedido en preparación"), BorderLayout.NORTH);
        detalle.add(new JScrollPane(detallePedido), BorderLayout.CENTER);
        flujo.add(lineaPedido, BorderLayout.CENTER);
        flujo.add(detalle, BorderLayout.SOUTH);

        pedidosPendientes = areaTexto(10, 24);
        JPanel pendientes = tarjeta(new BorderLayout(8, 8));
        pendientes.setPreferredSize(new Dimension(300, 0));
        pendientes.add(etiquetaCampo("Pendientes de pago"), BorderLayout.NORTH);
        pendientes.add(new JScrollPane(pedidosPendientes), BorderLayout.CENTER);
        root.add(flujo, BorderLayout.CENTER);
        root.add(pendientes, BorderLayout.EAST);
        refrescarSelectorMesas();
        refrescarSelectorProductos();
        refrescarPedidosPendientes();
        actualizarDetallePedido();
        return root;
    }

    private void iniciarPedido() {
        if (pedidoActual != null) { aviso("Termina o cancela el pedido actual antes de iniciar otro."); return; }
        String nombre = nombreCliente.getText().trim();
        if (nombre.isEmpty()) { aviso("Escribe el nombre del cliente."); return; }
        if (productos.isEmpty()) { aviso("Primero agrega productos al inventario."); return; }
        if (mesaCliente.getSelectedItem() == null) { aviso("No hay mesas libres disponibles."); return; }
        int numeroMesa = Integer.parseInt(mesaCliente.getSelectedItem().toString().replaceAll("\\D+", ""));
        Mesa mesa = buscarMesa(numeroMesa);
        if (mesa == null || !local.ocuparMesa(mesaNumeroFila(numeroMesa), mesaNumeroColumna(numeroMesa))) { aviso("Esa mesa ya no está disponible."); refrescarMesas(); return; }
        clienteActual = new Cliente(nombre, mesa);
        pedidoActual = new Pedido(clienteActual);
        nombreCliente.setText("");
        refrescarMesas();
        actualizarDetallePedido();
        actualizarEstado("Pedido iniciado para " + nombre + " · mesa " + numeroMesa);
        guardarEstado();
    }

    private void agregarAlPedido() {
        if (pedidoActual == null) { aviso("Inicia un pedido antes de agregar productos."); return; }
        Producto elegido = (Producto) selectorProducto.getSelectedItem();
        if (elegido == null) { aviso("No hay productos en el inventario."); return; }
        Producto[] menu = productos.toArray(new Producto[0]);
        int indice = productos.indexOf(elegido);
        int cantidad = (Integer) cantidadPedido.getValue();
        try {
            pedidoActual.agregarDesdeMenu(menu, indice + 1, cantidad);
        } catch (PedidoException ex) {
            avisoError(ex.getMessage());
            return;
        }
        refrescarProductos(); refrescarSelectorProductos(); actualizarDetallePedido();
        guardarEstado();
    }

    private void finalizarPedido() {
        if (pedidoActual == null) { aviso("No hay un pedido en preparación."); return; }
        if (pedidoActual.getItems().length == 0) { aviso("Agrega al menos un producto antes de confirmar."); return; }
        pedidoActual.PedidoFinalizado();
        pedidos.add(pedidoActual);
        clientes.add(clienteActual);
        actualizarEstado("Pedido confirmado · " + clienteActual.getNombre());
        pedidoActual = null; clienteActual = null;
        actualizarDetallePedido(); refrescarPedidosPendientes(); refrescarMesas();
        guardarEstado();
    }

    private void cancelarPedido() {
        if (pedidoActual == null) { aviso("No hay un pedido en preparación."); return; }
        for (Producto item : pedidoActual.getItems()) {
            for (Producto stock : productos) if (stock.getNombre().equals(item.getNombre())) stock.SumarCantidad(item.getCantidad());
        }
        Mesa mesa = clienteActual.getMesa();
        local.liberarMesa(mesaNumeroFila(mesa.getNumero()), mesaNumeroColumna(mesa.getNumero()));
        pedidoActual = null; clienteActual = null;
        refrescarProductos(); refrescarSelectorProductos(); refrescarMesas(); actualizarDetallePedido();
        actualizarEstado("Pedido cancelado; inventario y mesa restaurados");
        guardarEstado();
    }

    private void actualizarDetallePedido() {
        if (detallePedido == null) return;
        if (pedidoActual == null) { detallePedido.setText("Inicia un pedido para comenzar.\n"); return; }
        StringBuilder sb = new StringBuilder("Cliente: ").append(clienteActual.getNombre())
                .append("\nMesa: ").append(clienteActual.getMesa().getNumero()).append("\n\n");
        for (Producto p : pedidoActual.getItems()) sb.append(p.getNombre()).append("  ·  ").append(p.getCantidad()).append(" x $").append(p.getPrecio()).append("\n");
        sb.append("\nTotal: $").append(pedidoActual.calcularTotal());
        detallePedido.setText(sb.toString());
    }

    private JPanel crearPanelCaja() {
        JPanel root = panelBase(new BorderLayout(12, 12));
        root.add(titulo("Caja", "Cobra los pedidos confirmados y registra sus facturas."), BorderLayout.NORTH);
        JPanel contenido = tarjeta(new GridLayout(0, 1, 12, 12));
        contenido.add(etiquetaCampo("Pedido por cobrar"));
        selectorCobro = new JComboBox<>();
        contenido.add(selectorCobro);
        contenido.add(etiquetaCampo("Método de pago"));
        metodoPago = new JComboBox<>(new String[]{"Efectivo", "Tarjeta (recargo del 5%)"});
        contenido.add(metodoPago);
        JButton cobrar = boton("Registrar cobro", VERDE);
        cobrar.addActionListener(e -> cobrarPedido());
        contenido.add(cobrar);
        root.add(contenido, BorderLayout.CENTER);
        JLabel ayuda = new JLabel("  Los pedidos pagados liberan su mesa y quedan en el reporte de facturas.");
        ayuda.setForeground(new Color(100, 107, 99));
        root.add(ayuda, BorderLayout.SOUTH);
        refrescarPedidosPendientes();
        return root;
    }

    private void cobrarPedido() {
        int indice = selectorCobro.getSelectedIndex();
        if (indice < 0 || indice >= pedidos.size()) { aviso("No hay pedidos pendientes de pago."); return; }
        Pedido pedido = pedidos.get(indice);
        int metodo = metodoPago.getSelectedIndex() == 0 ? 1 : 2;
        double total = caja.registrarVenta(pedido.calcularTotal(), metodo);
        if (total < 0) { aviso("No se pudo registrar el pago. Revisa el total del pedido."); return; }
        facturas.add(new Factura(pedido, metodo, caja.getPedidosAtendidos(), total));
        for (Producto p : pedido.getItems()) ventas.registrar(p.getNombre(), p.getCantidad());
        Mesa mesa = pedido.getCliente().getMesa();
        if (mesa != null) local.liberarMesa(mesaNumeroFila(mesa.getNumero()), mesaNumeroColumna(mesa.getNumero()));
        pedidos.remove(indice);
        clientes.remove(pedido.getCliente());
        actualizarEstado("Pago registrado · $" + String.format("%.0f", total));
        refrescarPedidosPendientes(); refrescarMesas();
        if (reporte != null) actualizarReporteCaja();
        guardarEstado();
        JOptionPane.showMessageDialog(this, "Pago registrado correctamente.\nTotal cobrado: $" + String.format("%.0f", total), "Cobro exitoso", JOptionPane.INFORMATION_MESSAGE);
    }

    private JPanel crearPanelReportes() {
        JPanel root = panelBase(new BorderLayout(12, 12));
        JPanel acciones = tarjeta(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JButton cierre = boton("Cierre de caja", VERDE);
        cierre.addActionListener(e -> actualizarReporteCaja());
        JButton facturasBtn = boton("Ver facturas", NARANJA);
        facturasBtn.addActionListener(e -> mostrarFacturas());
        JButton ventasBtn = boton("Más vendidos", VERDE);
        ventasBtn.addActionListener(e -> mostrarVentas());
        acciones.add(cierre); acciones.add(facturasBtn); acciones.add(ventasBtn);
        JPanel superior = new JPanel(new BorderLayout(0, 8));
        superior.setOpaque(false);
        superior.add(titulo("Reportes", "Consulta el cierre de caja, las facturas y los productos más vendidos."), BorderLayout.NORTH);
        superior.add(acciones, BorderLayout.SOUTH);
        root.add(superior, BorderLayout.NORTH);
        reporte = areaTexto(22, 70);
        JPanel salida = tarjeta(new BorderLayout());
        salida.add(new JScrollPane(reporte), BorderLayout.CENTER);
        root.add(salida, BorderLayout.CENTER);
        return root;
    }

    private void actualizarReporteCaja() {
        if (reporte != null) reporte.setText("CIERRE DE CAJA\n==============================\n" + caja.resumen());
    }

    private void mostrarFacturas() {
        if (facturas.isEmpty()) { reporte.setText("Aún no se han registrado facturas."); return; }
        StringBuilder sb = new StringBuilder("FACTURAS\n==============================\n\n");
        for (Factura f : facturas) {
            sb.append("Factura #").append(f.getNumeroFactura()).append("\n")
                    .append(f.getPedido().getCliente().getNombre()).append(" · Mesa ")
                    .append(f.getPedido().getCliente().getMesa() == null ? "—" : f.getPedido().getCliente().getMesa().getNumero()).append("\n");
            for (Producto p : f.getPedido().getItems()) sb.append("  ").append(p.getCantidad()).append(" x ").append(p.getNombre()).append(" — $").append(p.CalcularTotal()).append("\n");
            sb.append("Pago: ").append(f.getMetodo()).append("\nTotal: $").append(String.format("%.0f", f.getTotal())).append("\n\n");
        }
        reporte.setText(sb.toString());
    }

    private void mostrarVentas() {
        StringBuilder sb = new StringBuilder("PRODUCTOS MÁS VENDIDOS\n==============================\n\n");
        List<java.util.Map.Entry<String, Integer>> lista = ventas.masVendidos();
        if (lista.isEmpty()) sb.append("Aún no se han vendido productos.");
        else for (java.util.Map.Entry<String, Integer> e : lista) sb.append(e.getKey()).append("  ·  ").append(e.getValue()).append(" unidades\n");
        reporte.setText(sb.toString());
    }

    private void refrescarPedidosPendientes() {
        if (pedidosPendientes != null) {
            StringBuilder sb = new StringBuilder();
            if (pedidos.isEmpty()) sb.append("No hay pedidos pendientes.\n");
            for (int i = 0; i < pedidos.size(); i++) {
                Pedido p = pedidos.get(i);
                sb.append("Pedido ").append(i + 1).append("\n")
                        .append(p.getCliente().getNombre()).append(" · Mesa ").append(p.getCliente().getMesa().getNumero()).append("\n")
                        .append("Total: $").append(p.calcularTotal()).append("\n\n");
            }
            pedidosPendientes.setText(sb.toString());
        }
        if (selectorCobro != null) {
            selectorCobro.removeAllItems();
            for (int i = 0; i < pedidos.size(); i++) {
                Pedido p = pedidos.get(i);
                selectorCobro.addItem("Pedido " + (i + 1) + " · " + p.getCliente().getNombre() + " · Mesa " + p.getCliente().getMesa().getNumero() + " · $" + p.calcularTotal());
            }
        }
    }

    private void refrescarSelectorMesas() {
        if (mesaCliente == null) return;
        mesaCliente.removeAllItems();
        for (int f = 1; f <= local.getFilas(); f++) for (int c = 1; c <= local.getColumnas(); c++) {
            Mesa m = local.getMesa(f, c);
            if ("L".equals(m.getEstado())) mesaCliente.addItem("Mesa " + m.getNumero());
        }
    }

    private void refrescarSelectorProductos() {
        if (selectorProducto == null) return;
        Producto seleccionado = (Producto) selectorProducto.getSelectedItem();
        selectorProducto.removeAllItems();
        for (Producto p : productos) if (p.getCantidad() > 0) selectorProducto.addItem(p);
        if (seleccionado != null) selectorProducto.setSelectedItem(seleccionado);
        selectorProducto.setRenderer((list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel(value == null ? "" : value.getNombre() + "  ·  $" + value.getPrecio() + "  ·  " + value.getCantidad() + " disp.");
            label.setOpaque(true);
            label.setBackground(isSelected ? VERDE_CLARO : Color.WHITE);
            label.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return label;
        });
    }

    private Mesa buscarMesa(int numero) {
        for (int f = 1; f <= local.getFilas(); f++) for (int c = 1; c <= local.getColumnas(); c++) if (local.getMesa(f, c).getNumero() == numero) return local.getMesa(f, c);
        return null;
    }
    private int mesaNumeroFila(int numero) { return (numero - 1) / local.getColumnas() + 1; }
    private int mesaNumeroColumna(int numero) { return (numero - 1) % local.getColumnas() + 1; }

    private boolean guardarEstado() {
        try {
            Archivos.guardar(new DatosRestaurante(
                    productos.toArray(new Producto[0]),
                    clientes.toArray(new Cliente[0]),
                    pedidos.toArray(new Pedido[0]),
                    facturas.toArray(new Factura[0]),
                    local, caja, ventas, clienteActual, pedidoActual));
            return true;
        } catch (IOException e) {
            aviso("No se pudieron guardar los datos: " + e.getMessage());
            return false;
        }
    }

    private JPanel panelBase(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(FONDO);
        p.setBorder(BorderFactory.createEmptyBorder(10, 8, 8, 8));
        return p;
    }

    private JPanel tarjeta(java.awt.LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(224, 225, 216)), BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        return p;
    }

    private JPanel titulo(String titulo, String subtitulo) {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 3));
        p.setOpaque(false);
        JLabel t = new JLabel(titulo); t.setFont(new Font("SansSerif", Font.BOLD, 23)); t.setForeground(TINTA);
        JLabel s = new JLabel(subtitulo); s.setFont(new Font("SansSerif", Font.PLAIN, 13)); s.setForeground(new Color(100, 107, 99));
        p.add(t); p.add(s); p.setBorder(BorderFactory.createEmptyBorder(5, 2, 8, 2));
        return p;
    }

    private JLabel etiquetaCampo(String texto) {
        JLabel l = new JLabel(texto); l.setFont(new Font("SansSerif", Font.BOLD, 12)); l.setForeground(TINTA); return l;
    }

    private JButton boton(String texto, Color color) {
        JButton b = new JButton(texto); b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 12)); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13)); return b;
    }

    private JTextArea areaTexto(int filas, int columnas) {
        JTextArea area = new JTextArea(filas, columnas); area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13)); area.setBackground(new Color(250, 250, 247));
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); return area;
    }

    private void actualizarEstado(String texto) { etiquetaEstado.setText(texto); }
    private void aviso(String texto) { JOptionPane.showMessageDialog(this, texto, "Ricos BBQ", JOptionPane.INFORMATION_MESSAGE); }
    private void avisoError(String texto) { JOptionPane.showMessageDialog(this, texto, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE); }

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                new InterfazRestaurante().setVisible(true);
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(null, "No se pudieron cargar los datos: " + e.getMessage(),
                        "Error de inicio", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
