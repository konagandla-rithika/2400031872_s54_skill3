package com.klu.loader;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import com.klu.model.Product;

public class ProductDataLoader {

    public static void main(String[] args) {

        // Create SessionFactory
        SessionFactory factory = new Configuration()
                .configure("hibernate.cfg.xml")
                .addAnnotatedClass(Product.class)
                .buildSessionFactory();

        Session session = null;
        Transaction transaction = null;

        try {
            session = factory.openSession();
            transaction = session.beginTransaction();

            // Insert Sample Products
            Product p1 = new Product("Laptop", 65000.0, 10, "Gaming Laptop");
            Product p2 = new Product("Mobile", 25000.0, 20, "Android Smartphone");
            Product p3 = new Product("Headphones", 2000.0, 50, "Wireless Headset");
            Product p4 = new Product("Keyboard", 1500.0, 30, "Mechanical Keyboard");

            session.save(p1);
            session.save(p2);
            session.save(p3);
            session.save(p4);

            transaction.commit();

            System.out.println("✅ Sample data inserted successfully!");

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.close();
            }
            factory.close();
        }
    }
}