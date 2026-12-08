package com.vista.rental;

import javax.persistence.*;

public class Main {

    public static void main(String[] args) {

        // Connect to ObjectDB
        EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("property-rental.odb");

        EntityManager em = emf.createEntityManager();

        try {
            // Begin transaction
            em.getTransaction().begin();

            // Create a property
            Property property = new Property(
                "Madinaty",
                "2 Bedroom",
                80.0,
                "Available"
            );

            // Save property to database
            em.persist(property);

            // Commit transaction
            em.getTransaction().commit();

            System.out.println("Property saved successfully!");
            System.out.println("Property ID: " + property.getId());
         // READ: Retrieve property from database
            Property foundProperty =
                em.find(Property.class, property.getId());

            System.out.println("Retrieved Property:");
            System.out.println("Location: " + foundProperty.getLocation());
            System.out.println("Type: " + foundProperty.getPropertyType());
            System.out.println("Price: " + foundProperty.getPrice());
            System.out.println("Status: " + foundProperty.getStatus());
         // UPDATE: Change property price
            em.getTransaction().begin();

            foundProperty.setPrice(100.0);

            em.getTransaction().commit();

            System.out.println("Property updated successfully!");
            System.out.println("New Price: " + foundProperty.getPrice());

         // CREATE TENANT
         em.getTransaction().begin();

         Tenant tenant = new Tenant(
             "Mohammed",
             "01000000000",
             "mohammed@gmail.com",
             "Nigerian"
         );

         em.persist(tenant);

         // CREATE RENTAL
         Rental rental = new Rental(
             "2026-12-01",
             "2026-12-08",
             700.0,
             tenant,
             foundProperty
         );

         em.persist(rental);

         em.getTransaction().commit();

         System.out.println("Tenant registered successfully!");
         System.out.println("Rental created successfully!");

         // JPQL QUERY: Retrieve all tenants
         TypedQuery<Tenant> tenantQuery =
             em.createQuery("SELECT t FROM Tenant t", Tenant.class);

         System.out.println("Registered Tenants:");

         for (Tenant t : tenantQuery.getResultList()) {
             System.out.println(t.getName() + " - " + t.getNationality());
         }

         // JPQL QUERY: Retrieve all rentals
         TypedQuery<Rental> rentalQuery =
             em.createQuery("SELECT r FROM Rental r", Rental.class);

         System.out.println("All Rentals:");

         for (Rental r : rentalQuery.getResultList()) {
             System.out.println(
                 r.getStartDate() + " to " + r.getEndDate()
                 + " - Total: " + r.getTotalPrice()
             );
         }

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            e.printStackTrace();

        } finally {
            em.close();
            emf.close();
        }
    }
}
