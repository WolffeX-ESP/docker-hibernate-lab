package com.example;

import com.example.dao.CategoriaDAO;
import com.example.dao.ProyectoDAO;
import com.example.dao.TareaDAO;
import com.example.entity.Categoria;
import com.example.entity.Proyecto;
import com.example.entity.Tarea;
import com.example.util.HibernateUtil;
import org.hibernate.Session;

import java.time.LocalDateTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        var sessionFactory = HibernateUtil.getSessionFactory();
        var proyectoDAO = new ProyectoDAO(sessionFactory);
        var tareaDAO = new TareaDAO(sessionFactory);
        var categoriaDAO = new CategoriaDAO(sessionFactory);

        System.out.println("=== MICROPROYECTO HIBERNATE/JPA + POSTGRESQL ===");
        System.out.println("Datos semilla cargados:");
        System.out.println("  Proyectos: " + proyectoDAO.contarTotal());
        System.out.println("  Categorías: " + categoriaDAO.contarTotal());

        System.out.println("\n-- Proyectos cuyo nombre contiene 'gestión' (HQL) --");
        proyectoDAO.buscarPorNombreContaining("gestión").forEach(System.out::println);

        System.out.println("\n-- Tareas del proyecto 1 --");
        List<Tarea> tareasProyecto1 = proyectoDAO.tareasDeProyecto(1L);
        tareasProyecto1.forEach(t ->
                System.out.println("  " + t + " | proyectoId=" + t.getProyecto().getId()));

        System.out.println("\n-- Tareas pendientes (Criteria API) --");
        tareaDAO.buscarPorEstadoCriteria("PENDIENTE").forEach(System.out::println);

        // ---------- CRUD sobre Proyecto ----------
        System.out.println("\n-- CRUD sobre Proyecto --");
        Proyecto nuevo = new Proyecto("Proyecto de demostración", "Creado desde Main", LocalDateTime.now());
        proyectoDAO.save(nuevo);
        System.out.println("Creado: " + nuevo);

        Proyecto encontrado = proyectoDAO.findById(nuevo.getId());
        System.out.println("Consultado por id: " + encontrado);

        encontrado.setNombre("Proyecto de demostración (modificado)");
        proyectoDAO.update(encontrado);
        System.out.println("Tras update: " + proyectoDAO.findById(nuevo.getId()));

        proyectoDAO.delete(encontrado);
        System.out.println("Tras delete -> findById: " + proyectoDAO.findById(nuevo.getId()));
        System.out.println("CRUD completado correctamente.");

        // ---------- ManyToMany Proyecto <-> Categoria ----------
        System.out.println("\n-- ManyToMany: vincular proyecto 2 con categoría 'Diseño' --");
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Proyecto p = session.find(Proyecto.class, 2L);
            Categoria diseno = session.createQuery(
                    "from Categoria c where c.nombre = 'Diseño'", Categoria.class).getSingleResult();
            p.getCategorias().add(diseno);
            session.getTransaction().commit();
            System.out.println("Vinculado. Proyecto 2 id=" + p.getId());
        }

        // Deshacer el vínculo para dejar la base de datos como estaba
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Proyecto p = session.find(Proyecto.class, 2L);
            p.getCategorias().removeIf(c -> c.getNombre().equals("Diseño"));
            session.getTransaction().commit();
        }
        System.out.println("Vínculo deshecho.");

        HibernateUtil.shutdown();
        System.out.println("\nFinalizado con éxito.");
    }
}
