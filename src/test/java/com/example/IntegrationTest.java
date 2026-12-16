package com.example;

import com.example.dao.CategoriaDAO;
import com.example.dao.ProyectoDAO;
import com.example.dao.TareaDAO;
import com.example.entity.Categoria;
import com.example.entity.Proyecto;
import com.example.entity.Tarea;
import com.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de integración contra PostgreSQL real (localhost:5433).
 * Requieren que los contenedores de Docker Compose estén levantados.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class IntegrationTest {

    private SessionFactory sessionFactory;
    private ProyectoDAO proyectoDAO;
    private TareaDAO tareaDAO;
    private CategoriaDAO categoriaDAO;

    @BeforeAll
    void setUp() {
        sessionFactory = HibernateUtil.getSessionFactory();
        proyectoDAO = new ProyectoDAO(sessionFactory);
        tareaDAO = new TareaDAO(sessionFactory);
        categoriaDAO = new CategoriaDAO(sessionFactory);
    }

    @AfterAll
    void tearDown() {
        HibernateUtil.shutdown();
    }

    @Test
    void contextoCargadoYDatosSemilla() {
        assertTrue(proyectoDAO.contarTotal() >= 3, "Debe haber al menos 3 proyectos semilla");
        assertTrue(categoriaDAO.contarTotal() >= 6, "Debe haber al menos 6 categorías semilla");
        assertTrue(tareaDAO.contarTotal() >= 6, "Debe haber al menos 6 tareas semilla");
    }

    @Test
    void consultaHqlProyectosPorNombre() {
        List<Proyecto> resultados = proyectoDAO.buscarPorNombreContaining("Delivery");
        assertFalse(resultados.isEmpty());
        assertTrue(resultados.stream().anyMatch(p -> p.getNombre().contains("Delivery")));
    }

    @Test
    void consultaHqlTareasDeProyecto() {
        List<Tarea> tareas = proyectoDAO.tareasDeProyecto(1L);
        assertFalse(tareas.isEmpty(), "El proyecto 1 debe tener tareas");
        tareas.forEach(t -> assertNotNull(t.getProyecto()));
    }

    @Test
    void consultaCriteriaTareasPorEstado() {
        List<Tarea> pendientes = tareaDAO.buscarPorEstadoCriteria("PENDIENTE");
        assertFalse(pendientes.isEmpty(), "Debe existir al menos una tarea PENDIENTE");
        pendientes.forEach(t -> assertEquals("PENDIENTE", t.getEstado()));
    }

    @Test
    void crudCompletoProyecto() {
        String nombre = "Proyecto IT " + System.nanoTime();
        Proyecto proyecto = new Proyecto(nombre, "Descripción de prueba", LocalDateTime.now());
        proyectoDAO.save(proyecto);
        assertNotNull(proyecto.getId(), "El proyecto debe recibir un id al persistirse");

        Proyecto encontrado = proyectoDAO.findById(proyecto.getId());
        assertNotNull(encontrado);
        assertEquals(nombre, encontrado.getNombre());

        encontrado.setNombre(nombre + " (modificado)");
        proyectoDAO.update(encontrado);
        assertEquals(nombre + " (modificado)", proyectoDAO.findById(proyecto.getId()).getNombre());

        proyectoDAO.delete(encontrado);
        assertNull(proyectoDAO.findById(proyecto.getId()), "El proyecto debe haberse eliminado");
    }

    @Test
    void crudTareaConRelacionUnoAVarios() {
        Proyecto proyecto = proyectoDAO.findById(1L);
        assertNotNull(proyecto, "El proyecto 1 debe existir en datos semilla");

        Tarea tarea = new Tarea(
                "Tarea de prueba integración",
                "Creada por IntegrationTest",
                "PENDIENTE",
                LocalDateTime.now().plusDays(7));
        tarea.setProyecto(proyecto);
        tareaDAO.save(tarea);
        assertNotNull(tarea.getId());

        Tarea encontrada = tareaDAO.findById(tarea.getId());
        assertNotNull(encontrada);
        assertEquals(proyecto.getId(), encontrada.getProyecto().getId());

        tareaDAO.delete(encontrada);
        assertNull(tareaDAO.findById(tarea.getId()), "La tarea debe haberse eliminado");
    }

    @Test
    void manyToManyProyectoCategoria() {
        // Vincular proyecto 3 con categoría 'Diseño' dentro de una misma sesión
        try (Session session = sessionFactory.openSession()) {
            session.beginTransaction();
            Proyecto proyecto = session.find(Proyecto.class, 3L);
            Categoria diseno = session.createQuery(
                    "from Categoria c where c.nombre = 'Diseño'", Categoria.class)
                    .getSingleResult();
            assertNotNull(diseno);
            proyecto.getCategorias().add(diseno);
            session.getTransaction().commit();
        }

        // Verificar el vínculo en una nueva sesión
        try (Session session = sessionFactory.openSession()) {
            Proyecto proyecto = session.find(Proyecto.class, 3L);
            assertTrue(proyecto.getCategorias().stream()
                    .anyMatch(c -> c.getNombre().equals("Diseño")),
                    "El proyecto 3 debe estar vinculado con 'Diseño'");

            // Deshacer el vínculo
            session.beginTransaction();
            proyecto.getCategorias().removeIf(c -> c.getNombre().equals("Diseño"));
            session.getTransaction().commit();
        }

        // Verificar que el vínculo se eliminó
        try (Session session = sessionFactory.openSession()) {
            Proyecto proyecto = session.find(Proyecto.class, 3L);
            assertFalse(proyecto.getCategorias().stream()
                    .anyMatch(c -> c.getNombre().equals("Diseño")),
                    "El vínculo con 'Diseño' debe haberse eliminado");
        }
    }
}
