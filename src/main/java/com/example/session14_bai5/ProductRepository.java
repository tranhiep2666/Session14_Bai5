package com.example.session14_bai5;

import jakarta.persistence.EntityManager;

public class ProductRepository {

    private EntityManager em;

    public ProductRepository(EntityManager em) {
        this.em = em;
    }

    public Product find(Long id) {
        return em.find(Product.class, id);
    }

    public void save(Product p) {
        em.merge(p);
    }
}
