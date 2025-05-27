package it.polito.extgol;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class GameRepository extends GenericExtGOLRepository<Game, Long> {
    public GameRepository() {
        super(Game.class);
    }

    @Override
    public Game load(Long id) {
        EntityManager em = getEntityManager();

        String jpql = """
            SELECT g FROM Game g
            LEFT JOIN FETCH g.generations gen
            LEFT JOIN FETCH gen.board b
            LEFT JOIN FETCH b.tiles t
            LEFT JOIN FETCH t.cell c
            LEFT JOIN FETCH gen.events e
            WHERE g.id = :id
            """;

        TypedQuery<Game> query = em.createQuery(jpql, Game.class);
        query.setParameter("id", id);

        // Restituisce il Game completo con tutti i dati caricati
        return query.getSingleResult();
    }
}