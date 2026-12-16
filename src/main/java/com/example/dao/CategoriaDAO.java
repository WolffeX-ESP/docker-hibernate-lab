package com.example.dao;

import com.example.entity.Categoria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class CategoriaDAO extends GenericDAO<Categoria, Long> {

    public CategoriaDAO(SessionFactory sessionFactory) {
        super(sessionFactory);
    }

    public long contarTotal() {
        try (Session session = openSession()) {
            return session.createQuery("select count(c) from Categoria c", Long.class)
                    .uniqueResult();
        }
    }

    public Categoria buscarPorNombre(String nombre) {
        try (Session session = openSession()) {
            return session.createQuery("from Categoria c where c.nombre = :nombre", Categoria.class)
                    .setParameter("nombre", nombre)
                    .uniqueResult();
        }
    }
}
