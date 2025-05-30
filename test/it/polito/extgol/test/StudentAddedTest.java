package it.polito.extgol.test;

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
import it.polito.extgol.CellMood;
import it.polito.extgol.Coord;
import it.polito.extgol.EventType;
import it.polito.extgol.ExtendedGameOfLife;
import it.polito.extgol.Game;
import it.polito.extgol.GameRepository;
import it.polito.extgol.Generation;
import it.polito.extgol.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import static it.polito.extgol.test.TestBranchUtils.assumeBranch;

public class StudentAddedTest {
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
        for (String table : List.of("generation_state", "generation", "board", "game", "tile")) {
            try {
                em.createNativeQuery("DELETE FROM " + table).executeUpdate();
            } catch (Exception e) {
                System.out.println(table +" does not exist!");
            }
        }
        tx.commit();
        em.close();
    }

    //new test created for the R3 branch

    @Test
    public void testR3FamineRemovesOneLifePoint() {
    assumeBranch("R3");

    // Inizializza 4 celle vive
    Generation.createInitial(game, board,
        List.of(new Coord(1,1), new Coord(1,2), new Coord(2,1), new Coord(2,2))
    );

    // Applica FAMINE alla generazione 0 e evolve
    Game result = facade.run(game, 1, Map.of(0, EventType.FAMINE));
    Generation gen1 = result.getGenerations().get(1);

    // Preleva una cella viva e controlla i lifePoints
    Cell sample = facade.getAliveCells(gen1).get(new Coord(1,1));
    int lp = gen1.getEnergyStates().get(sample);
    
    // +1 per sopravvivenza, -1 per FAMINE → totale 0
    assertEquals("Survival gives +1, but FAMINE removes -1 lifePoint", 0, lp);
    }


    // Test for R3 Blood Moon converting HEALER to VAMPIRE

    @Test
    public void testR3BloodMoonConvertsHealerToVampire() {
    assumeBranch("R3");

    // Inizializza due celle vive: una VAMPIRE (1,1), una HEALER (1,2)
    Generation.createInitial(game, board, List.of(new Coord(1,1), new Coord(1,2)));

    Cell vampire = board.getTile(new Coord(1,1)).getCell();
    vampire.setMood(CellMood.VAMPIRE);

    Cell healer = board.getTile(new Coord(1,2)).getCell();
    healer.setMood(CellMood.HEALER);

    // BLOOD_MOON al passo 0 → evolve 1 generazione
    Game result = facade.run(game, 1, Map.of(0, EventType.BLOOD_MOON));
    Generation gen1 = result.getGenerations().get(1);

    // Verifica che la cella HEALER sia diventata VAMPIRE
    Cell updated = gen1.getBoard().getTile(new Coord(1,2)).getCell();
    assertEquals("HEALER should be converted to VAMPIRE", CellMood.VAMPIRE, updated.getMood());
    }

    //test for R3 respawn behavior

    @Test
    public void testRespawnResetsLifePoints() {
    assumeBranch("R3");
    Generation.createInitial(game, board,
        List.of(new Coord(0,1), new Coord(1,0), new Coord(1,2))  // 3 vicini vivi
    );
    
    Game result = facade.run(game, 1, Map.of());
    Generation gen1 = result.getGenerations().get(1);

    Cell respawned = facade.getAliveCells(gen1).get(new Coord(1,1));
    assertNotNull("Cell should respawn", respawned);
    assertTrue(respawned.isAlive());
    assertEquals("LifePoints should reset to 0 on respawn", 0, gen1.getEnergyStates().get(respawned).intValue());
}

    // Test for R3 survival behavior

    @Test
    public void testSurvivalGainsLifePoint() {
    assumeBranch("R3");
    Generation.createInitial(game, board,
        List.of(new Coord(1,1), new Coord(1,2), new Coord(2,1))  // centro con 2 vicini
    );

    Cell c = board.getTile(new Coord(1,1)).getCell();
    c.setLifePoints(1);

    Game result = facade.run(game, 1, Map.of());
    Generation gen1 = result.getGenerations().get(1);

    Cell survived = facade.getAliveCells(gen1).get(new Coord(1,1));
    assertNotNull("Cell should survive", survived);
    assertEquals("Survival should give +1 lifePoint", 2, gen1.getEnergyStates().get(survived).intValue());
}

    //test for R3 death behavior

    @Test
    public void testDeathLosesLifePoint() {
    assumeBranch("R3");
    Generation.createInitial(game, board,
        List.of(new Coord(1,1), new Coord(1,2))  // solo 1 vicino
    );

    Cell c = board.getTile(new Coord(1,1)).getCell();
    c.setLifePoints(3); // alto, per vedere decremento

    Game result = facade.run(game, 1, Map.of());
    Generation gen1 = result.getGenerations().get(1);

    Cell died = board.getTile(new Coord(1,1)).getCell();
    assertFalse( "Cell should die from underpopulation", died.isAlive());
    assertEquals("Death should reduce lifePoints by 1", 2, gen1.getEnergyStates().get(died).intValue());
    }
}