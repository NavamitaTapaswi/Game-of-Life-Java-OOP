package it.polito.extgol;

import jakarta.persistence.EntityManager;

public class CellRepository extends GenericExtGOLRepository<Cell, Long> {

    public CellRepository() {
        super(Cell.class);
    }

    public Cell load(Long id) {
        
        EntityManager em = JPAUtil.getEntityManager();

        Cell cell = em.find(Cell.class, id);

        em.close();

        return cell;
    }

}
