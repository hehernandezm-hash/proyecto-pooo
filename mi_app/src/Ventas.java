package src;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class Ventas implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    // nombre del producto -> cantidad vendida
    private HashMap<String, Integer> conteo = new HashMap<>();

    // Suma una venta. getOrDefault: si no existe, arranca en 0.
    public void registrar(String producto, int cantidad) {
        conteo.put(producto, conteo.getOrDefault(producto, 0) + cantidad);
    }

    // Devuelve los productos ordenados del mas vendido al menos vendido (usa lambda)
    public List<Map.Entry<String, Integer>> masVendidos() {
        List<Map.Entry<String, Integer>> lista = new ArrayList<>(conteo.entrySet());
        // LAMBDA: ordena comparando la cantidad (b contra a = de mayor a menor)
        lista.sort((a, b) -> b.getValue() - a.getValue());
        return lista;
    }

    // Muestra el conteo
    public void mostrar() {
        for (Map.Entry<String, Integer> e : masVendidos()) {
            System.out.println(e.getKey() + ": " + e.getValue());
        }
    }
}
