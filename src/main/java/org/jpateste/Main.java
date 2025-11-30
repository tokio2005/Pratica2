package org.jpateste;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.model.Usuario;

public class Main {
    public static void main(String[] args) {
            EntityManagerFactory emf = Persistence.createEntityManagerFactory("un-jpa");
            EntityManager em = emf.createEntityManager();
            em.getTransaction().begin();
            Usuario usuario = new Usuario();
            usuario.setNome("João Silva");
            usuario.setEmail("joaosilva@gmail.com");
            usuario.setSenha("123456");
            em.persist(usuario);
            em.getTransaction().commit();
            em.close();
        }
    }
