package com.uv.ordenes.service;

import com.uv.ordenes.model.OrdenLinea;
import com.uv.ordenes.repository.OrdenRepository;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

// Aqui va la logica principal de la aplicacion
@Service
public class OrdenService {

    private final OrdenRepository repository;

    public OrdenService(OrdenRepository repository) {
        this.repository = repository;
    }

    // Llama al repositorio para obtener los renglones de la orden
    public List<OrdenLinea> obtenerDetalle(int ordenId) {
        List<OrdenLinea> resultado = repository.findByOrdenId(ordenId);
        return resultado;
    }

    // Usa dos hilos para calcular cantidad total y subtotal al mismo tiempo
    public Map<String, Number> calcularConHilos(List<OrdenLinea> lineas) throws Exception {

        // Creamos un pool de 2 hilos para procesar en paralelo
        ExecutorService executor = Executors.newFixedThreadPool(2);

        // Hilo 1 - cuenta cuantos articulos hay en total
        Future<Integer> hilo1 = executor.submit(() -> {
            int total = 0;
            for (OrdenLinea linea : lineas) {
                total += linea.getCantidad();
            }
            System.out.println("Hilo 1 termino - cantidad total: " + total);
            return total;
        });

        // Hilo 2 - suma todos los totales de cada linea
        Future<Double> hilo2 = executor.submit(() -> {
            double subtotal = 0.0;
            for (OrdenLinea linea : lineas) {
                subtotal += linea.getTotalLinea();
            }
            System.out.println("Hilo 2 termino - subtotal: " + subtotal);
            return subtotal;
        });

        // Esperamos a que los dos hilos terminen
        executor.shutdown();

        int cantidadTotal = hilo1.get();
        double subtotal = hilo2.get();

        // Guardamos los resultados en un mapa
        Map<String, Number> resultados = new HashMap<>();
        resultados.put("cantidadTotal", cantidadTotal);
        resultados.put("subtotal", subtotal);

        return resultados;
    }

    // Guarda el detalle de la orden en un archivo CSV en el escritorio
    public String guardarArchivo(List<OrdenLinea> lineas, int ordenId) {

        String ruta = System.getProperty("user.home") + "/Desktop/orden_" + ordenId + ".csv";

        try {
            FileWriter archivo = new FileWriter(ruta);

            // Escribimos el encabezado
            archivo.write("OrdenID,Producto,Cantidad,PrecioUnitario,TotalLinea\n");

            // Escribimos cada linea de la orden
            for (OrdenLinea linea : lineas) {
                archivo.write(linea.getOrdenId() + "," +
                              linea.getNombreProducto() + "," +
                              linea.getCantidad() + "," +
                              linea.getPrecioUnitario() + "," +
                              linea.getTotalLinea() + "\n");
            }

            archivo.close();
            System.out.println("Archivo guardado en: " + ruta);

        } catch (IOException e) {
            System.out.println("Error al guardar el archivo: " + e.getMessage());
            return "Error al guardar: " + e.getMessage();
        }

        return ruta;
    }
}
