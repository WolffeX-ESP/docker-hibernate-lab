package com.example.dao;

import com.example.entity.Proyecto;
import com.example.entity.Tarea;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import java.util.List;

public class ProyectoDAO extends GenericDAO<Proyecto, Long> {

    public ProyectoDAO(SessionFactory sessionFactory) {
        super(sessionFactory);
    }

    public List<Proyecto> buscarPorNombreContaining(String texto) {
        try (Session session = openSession()) {
            return session.createQuery(
                    "from Proyecto p where lower(p.nombre) like lower(:texto)", Proyecto.class)
                    .setParameter("texto", "%" + texto + "%")
                    .list();
        }
    }

    public List<Tarea> tareasDeProyecto(Long proyectoId) {
        try (Session session = openSession()) {
            return session.createQuery(
                    "from Tarea t where t.proyecto.id = :id order by t.id", Tarea.class)
                    .setParameter("id", proyectoId)
                    .list();
        }
    }

    public long contarTotal() {
        try (Session session = openSession()) {
            return session.createQuery("select count(p) from Proyecto p", Long.class)
                    .uniqueResult();
        }
    }
}
