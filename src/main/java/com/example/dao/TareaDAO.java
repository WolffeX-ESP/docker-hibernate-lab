package com.example.dao;

import com.example.entity.Tarea;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import java.util.List;

public class TareaDAO extends GenericDAO<Tarea, Long> {

    public TareaDAO(SessionFactory sessionFactory) {
        super(sessionFactory);
    }

    public long contarTotal() {
        try (Session session = openSession()) {
            return session.createQuery("select count(t) from Tarea t", Long.class)
                    .uniqueResult();
        }
    }

    public List<Tarea> buscarPorEstado(String estado) {
        try (Session session = openSession()) {
            return session.createQuery(
                    "from Tarea t where t.estado = :estado order by t.fechaLimite", Tarea.class)
                    .setParameter("estado", estado)
                    .list();
        }
    }

    /**
     * Ejemplo de consulta con Criteria API (estilo Hibernate 6 / Jakarta).
     */
    public List<Tarea> buscarPorEstadoCriteria(String estado) {
        try (Session session = openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Tarea> cq = cb.createQuery(Tarea.class);
            Root<Tarea> root = cq.from(Tarea.class);
            cq.select(root).where(cb.equal(root.get("estado"), estado));
            return session.createQuery(cq).getResultList();
        }
    }

    public List<Tarea> tareasPendientesDeProyecto(Long proyectoId) {
        try (Session session = openSession()) {
            return session.createQuery(
                    "from Tarea t where t.proyecto.id = :id and t.estado = 'PENDIENTE' order by t.fechaLimite",
                    Tarea.class)
                    .setParameter("id", proyectoId)
                    .list();
        }
    }
}
