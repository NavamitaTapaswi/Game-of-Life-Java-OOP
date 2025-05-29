package it.polito.extgol.test;

import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;

import org.junit.AfterClass;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

import it.polito.extgol.Board;
import it.polito.extgol.Cell;
import it.polito.extgol.Coord;
import it.polito.extgol.ExtendedGameOfLife;
import it.polito.extgol.Game;
import it.polito.extgol.Generation;
import it.polito.extgol.Interactable;
import it.polito.extgol.JPAUtil;
import it.polito.extgol.Tile;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import static it.polito.extgol.test.TestBranchUtils.assumeBranch;

public class ExtGOLR2BoardStudentTests {
    private ExtendedGameOfLife facade;
    private Game game;
    private Board board;

    /**
     * Close JPA after all tests.
     */
    @AfterClass
    public static void closeDB() {
        JPAUtil.close();
    }

    /**
     * Prepare a clean database and new game before each test.
     */
    @Before
    public void setUp() {
        clearDatabase();
        facade = new ExtendedGameOfLife();
        game  = Game.createExtended("TestGame", 6, 6);
        board = game.getBoard();
    }

    private void clearDatabase() {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        for (String table : List.of("generation_state", "generation","board", "game", "tile")) {
            try {
                em.createNativeQuery("DELETE FROM " + table).executeUpdate();
            } catch (Exception e) {
                System.out.println(table +" does not exist!");
            }
        }
        tx.commit();
        em.close();
    }

    // R2 Board Extended Behaviors

    @Test
    public void testR2GetHighestEnergyCellWithEqualValues() {
        // Test added by Ran Hamdi (student)
        assumeBranch("R2");
        Generation.createInitial(game, board,List.of(
            new Coord(1, 1),
            new Coord(2, 1),
            new Coord(1, 2),
            new Coord(2, 2)
        ));
        Board.setInteractableTile(game.getBoard(), new Coord(2,2), 4);
        Board.setInteractableTile(game.getBoard(), new Coord(2,1), 4);
        Game result = facade.run(game, 1);
        Generation next = result.getGenerations().get(1);
        Cell highest = board.getHighestEnergyCell(next);
        assertEquals("Highest energy should be at (2,1) but was at "+highest.getCoordinates().getX() +", "+highest.getCoordinates().getY(), new Coord(2,1), highest.getCoordinates());
    }

    @Test
    public void testR2GetHighestEnergyCellWithEqualValuesAndDistance() {
        // Test added by Ran Hamdi (student)
        assumeBranch("R2");
        Generation.createInitial(game, board,List.of(
            new Coord(1, 1),
            new Coord(2, 1),
            new Coord(1, 2),
            new Coord(2, 2)
        ));
        Board.setInteractableTile(game.getBoard(), new Coord(1,2), 4);
        Board.setInteractableTile(game.getBoard(), new Coord(2,1), 4);
        Game result = facade.run(game, 1);
        Generation next = result.getGenerations().get(1);
        Cell highest = board.getHighestEnergyCell(next);
        // TODO ask what is expected output in this case (same distance)
        assertEquals("Highest energy should be at (2,1) but was at "+highest.getCoordinates().getX() +", "+highest.getCoordinates().getY(), new Coord(2,1), highest.getCoordinates());
    }

}
