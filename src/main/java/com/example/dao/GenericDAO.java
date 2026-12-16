package com.example.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.lang.reflect.ParameterizedType;
import java.util.List;

/**
 * Capa de acceso a datos genérica. Proporciona operaciones CRUD básicas
 * sobre cualquier entidad usando una {@link SessionFactory} de Hibernate.
 *
 * @param <T> tipo de entidad
 * @param <ID> tipo del identificador de la entidad
 */
public abstract class GenericDAO<T, ID> {

    private final SessionFactory sessionFactory;
    private final Class<T> entityClass;

    @SuppressWarnings("unchecked")
    public GenericDAO(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        ParameterizedType genericSuperclass = (ParameterizedType) getClass().getGenericSuperclass();
        this.entityClass = (Class<T>) genericSuperclass.getActualTypeArguments()[0];
    }

    protected SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    protected Session openSession() {
        return sessionFactory.openSession();
    }

    public T save(T entity) {
        try (Session session = openSession()) {
            session.beginTransaction();
            session.persist(entity);
            session.getTransaction().commit();
            return entity;
        }
    }

    public T findById(ID id) {
        try (Session session = openSession()) {
            return session.find(entityClass, id);
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> findAll() {
        try (Session session = openSession()) {
            return session.createQuery("from " + entityClass.getSimpleName(), entityClass).list();
        }
    }

    public void update(T entity) {
        try (Session session = openSession()) {
            session.beginTransaction();
            session.merge(entity);
            session.getTransaction().commit();
        }
    }

    public void delete(T entity) {
        try (Session session = openSession()) {
            session.beginTransaction();
            session.remove(entity);
            session.getTransaction().commit();
        }
    }

    public long count() {
        try (Session session = openSession()) {
            return session.createQuery("select count(e) from " + entityClass.getSimpleName() + " e", Long.class)
                    .uniqueResult();
        }
    }
}
