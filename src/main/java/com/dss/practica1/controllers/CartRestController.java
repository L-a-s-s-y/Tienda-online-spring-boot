package com.dss.practica1.controllers;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dss.practica1.service.CartService;
import com.dss.practica1.models.Product;
import com.dss.practica1.dtos.CartItemDto;
import com.dss.practica1.dtos.CartDto;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

	@Autowired
    private CartService cartService;
	

	//@ResponseBody
    @GetMapping
    public CartDto getCart() {
        Map<Product, Integer> cart = cartService.getCart();
        double total = cartService.getTotal();

        List<CartItemDto> items = cart.entrySet().stream()
                .map(entry -> new CartItemDto(
                        entry.getKey().getId(),
                        entry.getKey().getName(),
                        entry.getKey().getPrice(),
                        entry.getValue()
                ))
                .toList();

        return new CartDto(items, total);
    }
	
    @PostMapping("/add/{id}")
    public void saveProduct(@PathVariable Long id) {
        cartService.saveProduct(id);
    }
	
    @PostMapping("/remove/{id}")
    public void deleteProduct(@PathVariable Long id) {
        cartService.deleteProduct(id);
    }
    
    @GetMapping("/invoice")
    public ResponseEntity<FileSystemResource> billExport() {

        try {
            FileSystemResource resource = cartService.downloadBill();
            cartService.clearCart();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bill.pdf")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    .body(resource);
        } catch (IOException e) {
            return handleError(HttpStatus.INTERNAL_SERVER_ERROR, e);
        } catch (IllegalStateException e) {
            return handleError(HttpStatus.NOT_FOUND, e);
        }
    }

    /**
     * Handles errors by logging the exception and returning a ResponseEntity with the specified status.
     * @param status the HTTP status to return
     * @param e the exception to log
     * @return a ResponseEntity with the specified status and no body
     */
    private ResponseEntity<FileSystemResource> handleError(HttpStatus status, Exception e) {
        e.printStackTrace();
        return ResponseEntity.status(status).body(null);
    }
}
