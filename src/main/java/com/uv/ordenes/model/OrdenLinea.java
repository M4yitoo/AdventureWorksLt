package com.uv.ordenes.model;

// Clase que representa una linea de una orden de venta
// Cada fila de la tabla SalesOrderDetail se convierte en un objeto de este tipo
public class OrdenLinea {

    private int ordenId;
    private String nombreProducto;
    private int cantidad;
    private double precioUnitario;
    private double totalLinea;

    // Constructor con todos los campos
    public OrdenLinea(int ordenId, String nombreProducto, int cantidad, double precioUnitario, double totalLinea) {
        this.ordenId = ordenId;
        this.nombreProducto = nombreProducto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.totalLinea = totalLinea;
    }

    // Getters
    public int getOrdenId() {
        return ordenId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }

    public double getTotalLinea() {
        return totalLinea;
    }
}
