package com.inventory.demo;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;

import com.inventory.entity.Product;
import com.inventory.loader.ProductDataLoader;
import com.inventory.util.HibernateUtil;

public class HQLDemo {

    public static void main(String[] args) {

        SessionFactory factory = HibernateUtil.getSessionFactory();
        Session session = factory.openSession();

        // Run once then comment to avoid duplicates
        ProductDataLoader.loadSampleProducts(session);

        sortProductsByPriceAscending(session);
        sortProductsByPriceDescending(session);
        sortProductsByQuantityDescending(session);

        getFirstThreeProducts(session);

        countTotalProducts(session);
        findMinMaxPrice(session);

        filterProductsByPriceRange(session, 20.0, 100.0);

        findProductsStartingWith(session, "D");

        session.close();
        factory.close();
    }

    // ASC
    public static void sortProductsByPriceAscending(Session session) {
        String hql = "FROM Product p ORDER BY p.price ASC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> products = query.list();

        System.out.println("\n=== Price ASC ===");
        products.forEach(System.out::println);
    }

    // DESC
    public static void sortProductsByPriceDescending(Session session) {
        String hql = "FROM Product p ORDER BY p.price DESC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> products = query.list();

        System.out.println("\n=== Price DESC ===");
        products.forEach(System.out::println);
    }

    // Quantity DESC
    public static void sortProductsByQuantityDescending(Session session) {
        String hql = "FROM Product p ORDER BY p.quantity DESC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> products = query.list();

        System.out.println("\n=== Quantity DESC ===");
        for(Product p : products) {
            System.out.println(p.getName() + " - " + p.getQuantity());
        }
    }

    // Pagination
    public static void getFirstThreeProducts(Session session) {
        String hql = "FROM Product";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setFirstResult(0);
        query.setMaxResults(3);

        List<Product> products = query.list();

        System.out.println("\n=== First 3 Products ===");
        products.forEach(System.out::println);
    }

    // COUNT
    public static void countTotalProducts(Session session) {
        String hql = "SELECT COUNT(p) FROM Product p";
        Query<Long> query = session.createQuery(hql, Long.class);
        Long count = query.uniqueResult();

        System.out.println("\nTotal Products: " + count);
    }

    // MIN & MAX
    public static void findMinMaxPrice(Session session) {
        String hql = "SELECT MIN(p.price), MAX(p.price) FROM Product p";
        Query<Object[]> query = session.createQuery(hql, Object[].class);
        Object[] result = query.uniqueResult();

        System.out.println("\nMin Price: " + result[0]);
        System.out.println("Max Price: " + result[1]);
    }

    // BETWEEN
    public static void filterProductsByPriceRange(Session session, double min, double max) {
        String hql = "FROM Product p WHERE p.price BETWEEN :min AND :max";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("min", min);
        query.setParameter("max", max);

        List<Product> products = query.list();

        System.out.println("\n=== Price Between " + min + " and " + max + " ===");
        for(Product p : products) {
            System.out.println(p.getName() + " - " + p.getPrice());
        }
    }

    // LIKE
    public static void findProductsStartingWith(Session session, String prefix) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        Query<Product> query = session.createQuery(hql, Product.class);
        query.setParameter("pattern", prefix + "%");

        List<Product> products = query.list();

        System.out.println("\n=== Starts With " + prefix + " ===");
        products.forEach(p -> System.out.println(p.getName()));
    }
}