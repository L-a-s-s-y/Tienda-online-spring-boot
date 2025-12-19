package com.dss.practica1.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.dss.practica1.service.ProductService;
import com.dss.practica1.models.Product;

@Controller
@RequestMapping("/products")
public class ProductController {
	@Autowired
	private ProductService productService;
	
	@GetMapping
    public String getProductsPage(Model model) {
		model.addAttribute("products", productService.getAllProducts());
        return "products";
    }
	
	@GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        return "redirect:/admin";
    }
	
	@GetMapping("/edit/{id}")
	public String showEditForm(@PathVariable Long id, Model model) {
	    Product product = productService.getProductById(id);
	    if (product == null) {
	        return "redirect:/admin";
	    }
	    model.addAttribute("product", product);
	    return "edit_product";
	}
	
	@PostMapping("/update/{id}")
	public String updateProduct(
	        @PathVariable Long id,
	        @RequestParam String name,
	        @RequestParam Double price
	) {
	    Product product = productService.getProductById(id);
	    if (product != null) {
	        product.setName(name);
	        product.setPrice(price);
	        productService.saveProduct(product);
	    }
	    return "redirect:/admin";
	}
	
	@PostMapping("/add")
	   public String addProduct(@RequestParam String name, @RequestParam double price) {
	        Product product = new Product();
	        product.setName(name);
	        product.setPrice(price);
	        productService.saveProduct(product);
	        return "redirect:/admin";
	    }
	
	@PostMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id, @RequestParam String name, @RequestParam double price) {
        Product product = productService.getProductById(id);
        if (product != null) {
            product.setName(name);
            product.setPrice(price);
            productService.saveProduct(product);
        }
        return "redirect:/admin";
    }
	@PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "redirect:/admin";
    }
}
