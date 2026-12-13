package src;
import java.io.IOException;
import java.util.*;
/** Capa de aplicación: coordina las reglas del restaurante y el guardado del estado. */
public class RestauranteService {
 private final List<Producto> productos=new ArrayList<>(); private final List<Cliente> clientes=new ArrayList<>();
 private final List<Pedido> pedidos=new ArrayList<>(); private final List<Factura> facturas=new ArrayList<>();
 private final Buscador buscador=new Buscador(); private final LocalRestaurante local; private final Caja caja; private final Ventas ventas;
 private Cliente clienteActual; private Pedido pedidoActual;
 public RestauranteService()throws IOException,ClassNotFoundException{
  DatosRestaurante d=Archivos.cargar();local=d.getLocal()==null?new LocalRestaurante(2,5):d.getLocal();caja=d.getCaja()==null?new Caja():d.getCaja();ventas=d.getVentas();
  if(d.getProductos()!=null)Collections.addAll(productos,d.getProductos());if(d.getClientes()!=null)Collections.addAll(clientes,d.getClientes());
  if(d.getPedidos()!=null)Collections.addAll(pedidos,d.getPedidos());if(d.getFacturas()!=null)Collections.addAll(facturas,d.getFacturas());
  clienteActual=d.getClienteActual();pedidoActual=d.getPedidoActual();
 }
 public List<Producto> getProductos(){return Collections.unmodifiableList(productos);} public List<Pedido> getPedidos(){return Collections.unmodifiableList(pedidos);}
 public List<Factura> getFacturas(){return Collections.unmodifiableList(facturas);} public List<Map.Entry<String,Integer>> getMasVendidos(){return ventas.masVendidos();}
 public Pedido getPedidoActual(){return pedidoActual;} public Cliente getClienteActual(){return clienteActual;} public String getResumenCaja(){return caja.resumen();}
 public int getFilas(){return local.getFilas();} public int getColumnas(){return local.getColumnas();} public Mesa getMesa(int f,int c){return local.getMesa(f,c);}
 public Producto[] buscarProductos(String q){Producto[] a=productos.toArray(new Producto[0]);return q==null||q.trim().isEmpty()?a:buscador.buscar(a,q.trim());}
 public void agregarProducto(String n,String cat,int p,int cant){
  if(n==null||n.trim().isEmpty()||p<=0||cant<0)throw new IllegalArgumentException("Escribe un nombre, un precio positivo y existencias desde cero.");
  String nombre=n.trim();Producto x;switch(cat){case "Bebida":x=new Bebida(nombre,p,cant,false);break;case "Bebida alcohólica":x=new Bebida(nombre,p,cant,true);break;case "Postre":x=new Postre(nombre,p,cant);break;case "Plato":x=new Plato(nombre,p,cant);break;default:throw new IllegalArgumentException("Selecciona una categoría válida.");}productos.add(x);
 }
 public void editarProducto(Producto p,int precio,int stock){if(p==null||!productos.contains(p))throw new IllegalArgumentException("El producto seleccionado ya no está disponible.");if(precio<=0||stock<0)throw new IllegalArgumentException("El precio debe ser positivo y las existencias no pueden ser negativas.");p.setPrecio(precio);p.setCantidad(stock);}
 public void eliminarProducto(Producto p){if(!productos.remove(p))throw new IllegalArgumentException("El producto seleccionado ya no está disponible.");}
 public boolean cambiarEstadoMesa(int f,int c,String a){Mesa m=local.getMesa(f,c);if(m==null)return false;switch(a){case "Ocupar":return local.ocuparMesa(f,c);case "Reservar":return local.reservarMesa(f,c);case "Liberar reserva":return m.cancelarReserva();case "Liberar":return local.liberarMesa(f,c);default:return false;}}
 public void iniciarPedido(String n,int num){if(pedidoActual!=null)throw new IllegalArgumentException("Termina o cancela el pedido actual antes de iniciar otro.");if(n==null||n.trim().isEmpty())throw new IllegalArgumentException("Escribe el nombre del cliente.");if(productos.isEmpty())throw new IllegalArgumentException("Primero agrega productos al inventario.");Mesa m=buscarMesa(num);if(m==null||!local.ocuparMesa(fila(num),columna(num)))throw new IllegalArgumentException("Esa mesa ya no está disponible.");clienteActual=new Cliente(n.trim(),m);pedidoActual=new Pedido(clienteActual);}
 public void agregarAlPedido(Producto p,int cant){if(pedidoActual==null)throw new IllegalArgumentException("Inicia un pedido antes de agregar productos.");if(p==null)throw new IllegalArgumentException("No hay productos en el inventario.");int i=productos.indexOf(p);if(i<0)throw new IllegalArgumentException("El producto seleccionado ya no está disponible.");try{pedidoActual.agregarDesdeMenu(productos.toArray(new Producto[0]),i+1,cant);}catch(PedidoException e){throw new IllegalArgumentException(e.getMessage(),e);}}
 public void finalizarPedido(){if(pedidoActual==null)throw new IllegalArgumentException("No hay un pedido en preparación.");if(pedidoActual.getItems().length==0)throw new IllegalArgumentException("Agrega al menos un producto antes de confirmar.");pedidoActual.PedidoFinalizado();pedidos.add(pedidoActual);clientes.add(clienteActual);pedidoActual=null;clienteActual=null;}
 public void cancelarPedido(){if(pedidoActual==null)throw new IllegalArgumentException("No hay un pedido en preparación.");for(Producto i:pedidoActual.getItems())for(Producto s:productos)if(s.getNombre().equals(i.getNombre()))s.SumarCantidad(i.getCantidad());Mesa m=clienteActual.getMesa();local.liberarMesa(fila(m.getNumero()),columna(m.getNumero()));pedidoActual=null;clienteActual=null;}
 public double cobrarPedido(int i,int metodo){if(i<0||i>=pedidos.size())return -1;Pedido p=pedidos.get(i);double total=caja.registrarVenta(p.calcularTotal(),metodo);if(total<0)return -1;facturas.add(new Factura(p,metodo,caja.getPedidosAtendidos(),total));for(Producto x:p.getItems())ventas.registrar(x.getNombre(),x.getCantidad());Mesa m=p.getCliente().getMesa();if(m!=null)local.liberarMesa(fila(m.getNumero()),columna(m.getNumero()));pedidos.remove(i);clientes.remove(p.getCliente());return total;}
 public void guardar()throws IOException{Archivos.guardar(new DatosRestaurante(productos.toArray(new Producto[0]),clientes.toArray(new Cliente[0]),pedidos.toArray(new Pedido[0]),facturas.toArray(new Factura[0]),local,caja,ventas,clienteActual,pedidoActual));}
 private Mesa buscarMesa(int n){for(int f=1;f<=local.getFilas();f++)for(int c=1;c<=local.getColumnas();c++){Mesa m=local.getMesa(f,c);if(m.getNumero()==n)return m;}return null;}
 private int fila(int n){return(n-1)/local.getColumnas()+1;}private int columna(int n){return(n-1)%local.getColumnas()+1;}
}