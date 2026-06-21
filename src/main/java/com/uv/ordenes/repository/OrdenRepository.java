package com.uv.ordenes.repository;

import com.uv.ordenes.model.OrdenLinea;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

// Aqui se hacen las consultas a la base de datos
@Repository
public class OrdenRepository {

    private final JdbcTemplate jdbc;

    public OrdenRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // Consulta el detalle de una orden por su ID
    // Une las tablas SalesOrderHeader, SalesOrderDetail y Product
    public List<OrdenLinea> findByOrdenId(int ordenId) {

        // La consulta trae el ID de la orden, nombre del producto,
        // cantidad, precio unitario y total de cada linea
        String sql = "SELECT soh.SalesOrderID, p.Name, sod.OrderQty, sod.UnitPrice, " +
                     "sod.OrderQty * sod.UnitPrice AS LineTotal " +
                     "FROM SalesLT.SalesOrderHeader soh " +
                     "JOIN SalesLT.SalesOrderDetail sod ON soh.SalesOrderID = sod.SalesOrderID " +
                     "JOIN SalesLT.Product p ON sod.ProductID = p.ProductID " +
                     "WHERE soh.SalesOrderID = ?";

        System.out.println("Ejecutando consulta para la orden: " + ordenId);

        // Guardamos cada fila en una lista de OrdenLinea
        List<OrdenLinea> lista = new ArrayList<>();

        lista = jdbc.query(sql, (rs, rowNum) -> {
            OrdenLinea linea = new OrdenLinea(
                rs.getInt("SalesOrderID"),
                rs.getString("Name"),
                rs.getInt("OrderQty"),
                rs.getDouble("UnitPrice"),
                rs.getDouble("LineTotal")
            );
            return linea;
        }, ordenId);

        System.out.println("Se encontraron " + lista.size() + " productos en la orden " + ordenId);

        return lista;
    }
}
