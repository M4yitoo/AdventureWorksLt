package com.uv.ordenes.controller;

import com.uv.ordenes.model.OrdenLinea;
import com.uv.ordenes.service.OrdenService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

// Controller principal - maneja las peticiones del navegador
@Controller
public class OrdenController {

    private final OrdenService service;

    public OrdenController(OrdenService service) {
        this.service = service;
    }

    // Muestra la pagina principal con el formulario
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // Recibe el ID de la orden y busca el detalle
    @PostMapping("/buscar")
    public String buscar(@RequestParam int ordenId, Model model) {

        try {
            System.out.println("Buscando orden con ID: " + ordenId);

            // Obtenemos la lista de productos de la orden
            List<OrdenLinea> lineas = service.obtenerDetalle(ordenId);

            // Si no hay resultados avisamos al usuario
            if (lineas.isEmpty()) {
                model.addAttribute("error", "No se encontró ninguna orden con el ID: " + ordenId);
                return "index";
            }

            // Calculamos cantidad total y subtotal usando los dos hilos
            Map<String, Number> resultados = service.calcularConHilos(lineas);

            // Guardamos el detalle en un archivo CSV
            String archivoGuardado = service.guardarArchivo(lineas, ordenId);

            // Pasamos todo a la vista
            model.addAttribute("lineas", lineas);
            model.addAttribute("ordenId", ordenId);
            model.addAttribute("cantidadTotal", resultados.get("cantidadTotal"));
            model.addAttribute("subtotal", resultados.get("subtotal"));
            model.addAttribute("archivo", archivoGuardado);

        } catch (Exception e) {
            System.out.println("Ocurrio un error: " + e.getMessage());
            model.addAttribute("error", "Ocurrió un error: " + e.getMessage());
        }

        return "detalle";
    }
}
