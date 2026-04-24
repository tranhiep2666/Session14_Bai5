package com.example.session14_bai5;

import jakarta.persistence.EntityManager;

public class WalletRepository {

    private EntityManager em;

    public WalletRepository(EntityManager em) {
        this.em = em;
    }

    public Wallet find(Long id) {
        return em.find(Wallet.class, id);
    }

    public void save(Wallet w) {
        em.merge(w);
    }
}
