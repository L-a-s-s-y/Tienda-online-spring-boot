package com.dss.practica1.service;

import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import com.dss.practica1.models.Cart;
import com.dss.practica1.models.Product;
import com.dss.practica1.repository.CartRepo;
import com.dss.practica1.repository.ProductRepo;

import java.io.File;
import java.io.IOException;

import org.springframework.core.io.FileSystemResource;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.util.Map;


@Service
@SessionScope
public class CartService {

    private CartRepo cartRepo;
    private ProductRepo productRepo;
    private Cart cart;

    public CartService(CartRepo cartRepo, ProductRepo productRepo) {
        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.cart = new Cart();
    }

    public Map<Product, Integer> getCart() {
        return cart.getProducts();
    }

    public void saveProduct(Long id) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product does not exist"));
        cart.saveProduct(product);

        cartRepo.save(cart);
    }

    public void deleteProduct(Long id) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product does not exist"));
        cart.deleteProduct(product);
        cartRepo.save(cart);
    }

    public double getTotal() {
        return cart.getTotal();
    }

    public void clearCart() {
        cart.clearCart();
        cartRepo.save(cart);
    }
    
    public FileSystemResource downloadBill() throws IOException {
        File file = new File("bill.pdf");

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream contentStream = new PDPageContentStream(document, page);

            writeHeader(contentStream, "Factura de compra");
            drawTableHeader(contentStream);

            Map<Product, Integer> products = getCart();
            int yOffset = 650;
            for (Map.Entry<Product, Integer> entry : products.entrySet()) {
                Product product = entry.getKey();
                int quantity = entry.getValue();
                yOffset = addProductRow(contentStream, product, quantity, yOffset);
            }

            double total = getTotal();
            drawTotalRow(contentStream, total, yOffset - 30);

            contentStream.close();
            document.save(file);
        }

        return new FileSystemResource(file);
    }

    private void writeHeader(PDPageContentStream contentStream, String storeName) throws IOException {
        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_BOLD, 30);
        contentStream.setNonStrokingColor(50, 70, 100);
        contentStream.newLineAtOffset(180, 770);
        contentStream.showText(storeName);
        contentStream.endText();

        contentStream.setNonStrokingColor(100, 149, 237);
        contentStream.addRect(50, 760, 495, 2);
        contentStream.fill();

        contentStream.setNonStrokingColor(220, 220, 220);
        contentStream.addRect(50, 758, 495, 2);
        contentStream.fill();
    }

    private void writeUserInfo(PDPageContentStream contentStream, String username, String date) throws IOException {
        contentStream.beginText();
        contentStream.setFont(PDType1Font.TIMES_ITALIC, 14);
        contentStream.setNonStrokingColor(80, 80, 80);
        contentStream.newLineAtOffset(50, 740);
        contentStream.showText("Cliente: " + username);
        contentStream.newLineAtOffset(0, -20);
        contentStream.showText("Fecha: " + date);
        contentStream.endText();
    }

    private void drawTableHeader(PDPageContentStream contentStream) throws IOException {
        contentStream.setNonStrokingColor(0, 102, 204);
        contentStream.addRect(50, 670, 495, 30);
        contentStream.fill();

        contentStream.beginText();
        contentStream.setFont(PDType1Font.COURIER_BOLD, 14);
        contentStream.setNonStrokingColor(255, 255, 255);
        contentStream.newLineAtOffset(60, 677);
        contentStream.showText("Producto");
        contentStream.newLineAtOffset(200, 0);
        contentStream.showText("Cantidad");
        contentStream.newLineAtOffset(100, 0);
        contentStream.showText("Precio");
        contentStream.newLineAtOffset(100, 0);
        contentStream.showText("Total");
        contentStream.endText();

        contentStream.setNonStrokingColor(220, 220, 220);
        contentStream.addRect(50, 667, 495, 1);
        contentStream.fill();
    }

    private int addProductRow(PDPageContentStream contentStream, Product product, int quantity, int yOffset) throws IOException {
        double totalPrice = product.getPrice() * quantity;

        contentStream.beginText();
        contentStream.setFont(PDType1Font.HELVETICA_OBLIQUE, 12);
        contentStream.setNonStrokingColor(50, 50, 50);
        contentStream.newLineAtOffset(60, yOffset);
        contentStream.showText(product.getName());
        contentStream.newLineAtOffset(200, 0);
        contentStream.showText(String.valueOf(quantity));
        contentStream.newLineAtOffset(100, 0);
        contentStream.showText(String.format("%.2f€", product.getPrice()));
        contentStream.newLineAtOffset(100, 0);
        contentStream.showText(String.format("%.2f€", totalPrice));
        contentStream.endText();

        contentStream.setNonStrokingColor(220, 220, 220);
        contentStream.addRect(50, yOffset - 5, 495, 1);
        contentStream.fill();

        return yOffset - 25;
    }

    private void drawTotalRow(PDPageContentStream contentStream, double total, int yOffset) throws IOException {
        contentStream.setNonStrokingColor(34, 139, 34);
        contentStream.addRect(50, yOffset, 495, 30);
        contentStream.fill();

        contentStream.beginText();
        contentStream.setFont(PDType1Font.TIMES_BOLD_ITALIC, 16);
        contentStream.setNonStrokingColor(255, 255, 255);
        contentStream.newLineAtOffset(400, yOffset + 10);
        contentStream.showText("Total: " + String.format("%.2f", total) + "€");
        contentStream.endText();

        contentStream.setNonStrokingColor(0, 100, 0);
        contentStream.addRect(50, yOffset - 2, 495, 2);
        contentStream.fill();
    }

}
