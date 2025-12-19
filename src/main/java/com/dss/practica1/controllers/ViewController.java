package com.dss.practica1.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.dss.practica1.service.ProductService;;

@Controller
public class ViewController {

	private final ProductService productService;

	public ViewController(ProductService productService) {
        this.productService = productService;
    }

	@GetMapping({"/", "/index"})
	public String index(Model model) {
		return "index";
	}

	@GetMapping("/admin")
	public String admin(Model model) {
		model.addAttribute("products", productService.getAllProducts());
	    return "admin";
	}
}