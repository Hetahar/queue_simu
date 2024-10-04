package dao;

import datasource.MariaDbJpaConnection;
import jakarta.persistence.EntityManager;
import simu.model.customerTypes.AbstractCustomer;

import java.util.List;

public class ACustomerDao {

    public void persist(AbstractCustomer abstractCustomer) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        em.getTransaction().begin();
        em.persist(abstractCustomer);
        em.getTransaction().commit();
    }

    public AbstractCustomer find(int id) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        return em.find(AbstractCustomer.class, id);
    }

    public List<AbstractCustomer> findAll() {
        EntityManager em = MariaDbJpaConnection.getInstance();
        return em.createQuery("SELECT a FROM AbstractCustomer a", AbstractCustomer.class).getResultList();
    }

    public void update(AbstractCustomer abstractCustomer) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        em.getTransaction().begin();
        em.merge(abstractCustomer);
        em.getTransaction().commit();
    }

    public void delete(AbstractCustomer abstractCustomer) {
        EntityManager em = MariaDbJpaConnection.getInstance();
        em.getTransaction().begin();
        em.remove(abstractCustomer);
        em.getTransaction().commit();
    }
}
