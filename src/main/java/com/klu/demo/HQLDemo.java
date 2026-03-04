package com.klu.demo;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.hibernate.query.Query;

import com.klu.model.Product;

public class HQLDemo {

    public static void main(String[] args) {

        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        Session session = factory.openSession();

        try {

            // Sorting
            sortProductsByPriceAscending(session);
            sortProductsByPriceDescending(session);
            sortProductsByQuantityDescending(session);

            // Pagination
            getPaginatedProducts(session, 1, 3);
            getPaginatedProducts(session, 2, 3);

            // Aggregates
            countTotalProducts(session);
            findMinMaxPrice(session);

            // Price Range Filter
            filterProductsByPriceRange(session, 1000, 30000);

            // LIKE Queries
            findProductsStartingWith(session, "M");
            findProductsContaining(session, "top");

        } finally {
            session.close();
            factory.close();
        }
    }

    // ================= SORTING =================

    public static void sortProductsByPriceAscending(Session session) {
        String hql = "FROM Product p ORDER BY p.price ASC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> list = query.list();

        System.out.println("\n=== Price Ascending ===");
        list.forEach(System.out::println);
    }

    public static void sortProductsByPriceDescending(Session session) {
        String hql = "FROM Product p ORDER BY p.price DESC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> list = query.list();

        System.out.println("\n=== Price Descending ===");
        list.forEach(System.out::println);
    }

    public static void sortProductsByQuantityDescending(Session session) {
        String hql = "FROM Product p ORDER BY p.quantity DESC";
        Query<Product> query = session.createQuery(hql, Product.class);
        List<Product> list = query.list();

        System.out.println("\n=== Quantity Descending ===");
        list.forEach(p ->
                System.out.println(p.getName() + " - " + p.getQuantity()));
    }

    // ================= PAGINATION =================

    public static void getPaginatedProducts(Session session, int page, int size) {
        String hql = "FROM Product";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);

        List<Product> list = query.list();

        System.out.println("\n=== Page " + page + " ===");
        list.forEach(System.out::println);
    }

    // ================= AGGREGATES =================

    public static void countTotalProducts(Session session) {
        String hql = "SELECT COUNT(p) FROM Product p";
        Query<Long> query = session.createQuery(hql, Long.class);
        Long count = query.uniqueResult();

        System.out.println("\nTotal Products: " + count);
    }

    public static void findMinMaxPrice(Session session) {
        String hql = "SELECT MIN(p.price), MAX(p.price) FROM Product p";
        Query<Object[]> query = session.createQuery(hql, Object[].class);
        Object[] result = query.uniqueResult();

        System.out.println("\nMin Price: " + result[0]);
        System.out.println("Max Price: " + result[1]);
    }

    // ================= PRICE RANGE =================

    public static void filterProductsByPriceRange(Session session,
                                                  double min,
                                                  double max) {
        String hql = "FROM Product p WHERE p.price BETWEEN :min AND :max";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("min", min);
        query.setParameter("max", max);

        List<Product> list = query.list();

        System.out.println("\n=== Price Between " + min + " and " + max + " ===");
        list.forEach(p ->
                System.out.println(p.getName() + " - " + p.getPrice()));
    }

    // ================= LIKE QUERIES =================

    public static void findProductsStartingWith(Session session,
                                                String prefix) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("pattern", prefix + "%");

        List<Product> list = query.list();

        System.out.println("\nStarting With '" + prefix + "'");
        list.forEach(p -> System.out.println(p.getName()));
    }

    public static void findProductsContaining(Session session,
                                              String text) {
        String hql = "FROM Product p WHERE p.name LIKE :pattern";
        Query<Product> query = session.createQuery(hql, Product.class);

        query.setParameter("pattern", "%" + text + "%");

        List<Product> list = query.list();

        System.out.println("\nContaining '" + text + "'");
        list.forEach(p -> System.out.println(p.getName()));
    }
}