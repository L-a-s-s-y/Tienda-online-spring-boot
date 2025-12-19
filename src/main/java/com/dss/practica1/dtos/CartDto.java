package com.dss.practica1.dtos;

import java.util.List;

public class CartDto {
	
    private List<CartItemDto> items;
    private double total;

    public CartDto(List<CartItemDto> items, double total) {
        this.items = items;
        this.total = total;
    }

	public List<CartItemDto> getItems() {
		return items;
	}

	public void setItems(List<CartItemDto> items) {
		this.items = items;
	}

	public double getTotal() {
		return total;
	}

	public void setTotal(double total) {
		this.total = total;
	}
}