package com.dss.practica1.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import java.io.IOException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.dss.practica1.service.CartService;



@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public String getCart(Model model) {
        model.addAttribute("products", cartService.getCart());
        model.addAttribute("total", cartService.getTotal());
        return "cart";
    }
    
    @GetMapping("/checkout")
    public String checkout(Model model) {

        model.addAttribute("products", cartService.getCart());
        model.addAttribute("total", cartService.getTotal());

        return "checkout";
    }

    @PostMapping("/add/{id}")
    public String saveProduct(@PathVariable Long id) {
        cartService.saveProduct(id);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{id}")
    public String deleteProduct(@PathVariable Long id) {
        cartService.deleteProduct(id);
        return "redirect:/cart";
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
        } catch (IOException | IllegalStateException e) {
        	e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
}