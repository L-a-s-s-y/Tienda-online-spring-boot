package com.dss.practica1.controllers; // ajusta al package que uses

import com.dss.practica1.service.DatabaseExportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private DatabaseExportService databaseExportService;

    @GetMapping("/download-db-sql")
    public ResponseEntity<byte[]> exportDatabase() {
        byte[] sqlBytes = databaseExportService.exportDatabaseToSql();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename("database_export.sql")
                        .build()
        );
        headers.setContentLength(sqlBytes.length);

        return new ResponseEntity<>(sqlBytes, headers, HttpStatus.OK);
    }
}
