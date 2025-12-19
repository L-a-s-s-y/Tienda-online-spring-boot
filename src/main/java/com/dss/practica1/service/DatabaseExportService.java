package com.dss.practica1.service;

import com.dss.practica1.models.Product;
import com.dss.practica1.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class DatabaseExportService {

    @Autowired
    private ProductRepo productRepo;

    public byte[] exportDatabaseToSql() {
        List<Product> products = productRepo.findAll();

        StringBuilder sb = new StringBuilder();

        sb.append("DROP TABLE IF EXISTS PRODUCT;\n");
        sb.append("CREATE TABLE PRODUCT (\n");
        sb.append("  ID BIGINT PRIMARY KEY,\n");
        sb.append("  NAME VARCHAR(255),\n");
        sb.append("  PRICE DOUBLE\n");
        sb.append(");\n\n");

        for (Product p : products) {
            String nameEscaped = p.getName().replace("'", "''");

            sb.append("INSERT INTO PRODUCT (ID, NAME, PRICE) VALUES (");
            sb.append(p.getId()).append(", ");
            sb.append("'").append(nameEscaped).append("', ");
            sb.append(p.getPrice()); // número tal cual
            sb.append(");\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}