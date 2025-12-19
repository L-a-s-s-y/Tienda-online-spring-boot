package com.dss.practica1.repository;

import com.dss.practica1.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepo extends JpaRepository<Product, Long>{

}
