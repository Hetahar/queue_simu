package dao;

import datasource.MariaDbJpaConnection;
import jakarta.persistence.EntityManager;
import simu.model.Order;
import simu.model.customerTypes.AbstractCustomer;

public class OrderDao {

    public void persist(Order order) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        em.getTransaction().begin();
        em.persist(order);
        em.getTransaction().commit();
    }

    public Order findByCustomer(AbstractCustomer abstractCustomer) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        return em.find(Order.class, abstractCustomer);
    }

    public Order findByCustomerId(int id) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        AbstractCustomer abstractCustomer = em.find(AbstractCustomer.class, id);
        return em.find(Order.class, abstractCustomer);
    }

    public void update(Order order) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        em.getTransaction().begin();
        em.merge(order);
        em.getTransaction().commit();
    }

    public void delete(Order order) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        em.getTransaction().begin();
        em.remove(order);
        em.getTransaction().commit();
    }
}
