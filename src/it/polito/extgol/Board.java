package it.polito.extgol;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IntSummaryStatistics;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

/**
 * Entity representing the game board grid in the Extended Game of Life.
 *
 * This class models a two-dimensional board of fixed dimensions (defaulting to 5×5)
 * composed of Tile entities. It maintains the mapping from coordinates to tiles,
 * establishes neighbor relationships, and provides both basic Conway visualization
 * and hooks for extended behaviors such as energy modifiers, interactive tiles,
 * and analytic methods over cell lifePoints.
 *
 * Core responsibilities:
 * - Persistence via JPA annotations (@Entity, @Id, @OneToMany, etc.)
 * - Initialization of the tile grid and adjacency links
 * - Retrieval of tiles and cells for simulation logic
 * - String-based visualization of cell states in a generation
 * - Factory support for the extended version (interactable tiles, default moods/types)
 * - Analytic operations over generations (e.g., counting, grouping, statistics)
 */
@Entity
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Number of columns on the board. */
    @Column(nullable = false)
    private Integer width=5;

    /** Number of rows on the board. */
    @Column(nullable = false)    
    private Integer height=5;

    /** Inverse one-to-one back to owning Game. */
    @OneToOne(mappedBy = "board", fetch = FetchType.LAZY)
    private Game game;

    /**
     * Map of tile coordinates to Tile entities.  
     */
    @OneToMany(
      mappedBy      = "board",
      cascade       = CascadeType.ALL,
      orphanRemoval = true,
      fetch         = FetchType.LAZY
    )
    @MapKey(name = "tileCoord")
    private Map<Coord, Tile> tiles = new HashMap<>();

    /**
     * Default constructor required by JPA.
     */
    public Board() {}

    /**
     * Constructs a Board of the given width and height, associates it with the
     * specified Game (if non-null), and initializes all Tiles and their neighbor
     * relationships.
     *
     * @param width  the number of columns in the board grid
     * @param height the number of rows in the board grid
     * @param g      the Game instance this board belongs to;
     */
    public Board(int width, int height, Game g) {
        this.width = width;
        this.height = height;
        this.game = g;
        initializeTiles();
    }

    /**
     * Factory method to create a fully initialized Board for the extended Game of Life.
     * 
     * This sets up a new Board of the given dimensions, associates it with the provided
     * Game instance, and applies default extended settings:
     * 
     *   -All tiles are made interactable with a lifePointModifier of 0.
     *   -All cells are initialized with a NAIVE mood and BASIC cell type.
     *
     *
     * @param width  the number of columns on the board
     * @param height the number of rows on the board
     * @param game   the Game instance to which this board belongs
     * @return the Board instance ready for use in the extended simulation
     */
    public static Board createExtended(int width, int height, Game game) {
        Board board = new Board(width, height, game);

        // Initialize all tiles as interactable with zero modifier
        for (Tile t : board.getTiles()) {
            Board.setInteractableTile(board, t.getCoordinates(), 0);
        }

        // Set default mood and type for every cell
        for (Cell c : board.getCellSet()) {
            c.setMood(CellMood.NAIVE);
            c.setType(CellType.BASIC);
        }

        return board;
    }

    /**
     * Populates and links all Tile instances for this Board.
     *
     * This method clears any existing tiles, then:
     *   1. Creates a Tile at each (x, y) coordinate within the board’s width and height,
     *      associates it with this Board and its Game, and stores it in the tiles map.
     *   2. Iterates over every Tile to establish neighbor relationships by
     *      calling Tile's initializeNeighbors(...) with the adjacent tiles.
     *
     * This setup ensures each tile knows its position and its surrounding tiles,
     * enabling neighbor-based logic in the simulation.
     */
    private void initializeTiles() {
        tiles.clear();        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Tile tile = new Tile(x, y, this, this.game);
                tile.setBoard(this);
                tiles.put(tile.getCoordinates(), tile);
            }
        }
        for (Tile t : tiles.values()) {   
            t.initializeNeighbors(getAdjacentTiles(t));
        }
    }

    /**
     * Computes and returns all neighboring Tiles surrounding the specified tile.
     *
     * Iterates over the eight possible offsets (dx, dy) around the tile’s coordinates,
     * skips the tile itself, and includes only those tiles that exist within the neighborhood.
     *
     * @param tile the central Tile for which neighbors are sought
     * @return a Set of adjacent Tile instances (up to eight) surrounding the given tile
     */
    public Set<Tile> getAdjacentTiles(Tile tile) {
        Set<Tile> adj = new HashSet<>();
        int cx = tile.getX();
        int cy = tile.getY();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                // skip the center tile itself
                if (dx == 0 && dy == 0) continue;

                Tile t = getTile(new Coord(cx + dx, cy + dy));
                
                if (t != null) { // skipping null references (e.g., border conditions)
                    adj.add(t);
                }
            }
        }
        return adj;
    }

    /**
    * Getters and setters
    */

    /**
     * Returns the unique identifier for this Board.
     *
     * @return the board’s id
     */
    public int getId() {
        return id;
    }

    /**
     * Retrieves the Tile at the specified coordinates.
     *
     * @param c the Coord position to look up
     * @return the Tile at those coordinates
     */
    public Tile getTile(Coord c){
        return tiles.get(c);
    }

    /**
     * Returns an immutable list of all Tiles on this Board.
     *
     * This defensive copy prevents external modification of the board’s tile collection.
     *
     * @return a List of all Tile instances on the board
     */
    public List<Tile> getTiles() {
        return List.copyOf(tiles.values());
    }

    /**
     * Gathers and returns the set of all Cells currently placed on this Board.
     *
     * @return a Set of all Cell instances belonging to this board
     */
    public Set<Cell> getCellSet() {
        Set<Cell> cellSet = new HashSet<>();
        for (Tile t : tiles.values()) {
            cellSet.add(t.getCell());
        }
        return cellSet;
    }
    
    /**
     * Visualizes the given Generation by mapping alive and dead cells onto a character grid.
     * Alive cells are represented by 'C' and dead cells by '0'.
     * Each row of the board is separated by a newline character.
     *
     * @param generation the Generation object containing the current cell states
     * @return a multi-line String representing the board, where each line corresponds to a row (y-coordinate)
     */
    public String visualize(Generation generation) {
        Set<Coord> alive = generation.getAliveCells().stream()
            .map(Cell::getCoordinates)
            .collect(Collectors.toSet());
    
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                char representation = '0';  // Default is the dead cell represantation (0)

                if (alive.contains(new Coord(x, y))) {  // The cell in this coordinate is alive
                    Cell aliveCell = generation.getBoard().getTile(new Coord(x, y)).getCell();

                    // Decide on the correct representation:
                    if (aliveCell instanceof Highlander) {
                        representation = 'H';
                    } else if (aliveCell instanceof Loner) {
                        representation = 'L';
                    } else if (aliveCell instanceof Social) {
                        representation = 'S';
                    } else {  // aliveCell is a regular cell
                        representation = 'C';
                    }
                }

                sb.append(representation);
            }
            // use height here so you don't append a newline after the last row
            if (y < height - 1) {
                sb.append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    // EXTENDED BEHAVIORS

    /**
     * Creates an interactable Tile with the specified lifePoints modifier 
     * at the given coordinate on the board.
     *
     * @param board               the Board on which to place the tile
     * @param coord               the Coord position for the new tile
     * @param lifePointsModifier  the amount of lifePoints this tile will add (or subtract) each generation
     * @return the newly created Interactable tile
     */
    public static Interactable setInteractableTile(Board board, Coord coord, Integer lifePointsModifier) {
        Tile interactableTile = board.getTile(coord);
        interactableTile.setLifePointModifier(lifePointsModifier);

        return interactableTile;
    }

    /**
     * Returns the total number of alive cells in the given generation.
     *
     * @param gen the Generation instance to analyze
     * @return the count of alive cells in gen
     */
    public Integer countCells(Generation generation) {
        if (generation != null) {
            return generation.getAliveCells().size();
        }

        return -1;
    }

    /**
     * Finds the single cell with the highest lifePoints in the given generation.
     * In case of a tie, returns the cell closest to the top-left corner.
     *
     * @param gen the Generation instance to analyze
     * @return the Cell with maximum lifePoints, or null if no cells are alive
     */
    public Cell getHighestEnergyCell(Generation gen) {
        Cell maxCell = null;

        Set<Cell> aliveCells = gen.getAliveCells();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                // Get current coordinate and tile in the coordinate
                Coord coordinate = new Coord(x, y);
                Tile tile = gen.getBoard().getTile(coordinate);

                // Skip missing tiles or null cells
                if (tile == null || tile.getCell() == null) continue;

                // Get the current cell
                Cell currentCell = tile.getCell();

                // Only consider alive cells
                if (!aliveCells.contains(currentCell)) continue;

                // Compare energy and set new maximum if needed
                if ((maxCell == null || gen.getEnergyStates().get(currentCell) > gen.getEnergyStates().get(maxCell))) {
                    maxCell = currentCell;
                }
            }
        }

        return maxCell;
    }

    /**
     * Groups all alive cells in the generation by their current lifePoints.
     *
     * @param gen the Generation instance to analyze
     * @return a Map from lifePoints value to the List of Cells having that energy
     */
    public Map<Integer, List<Cell>> getCellsByEnergyLevel(Generation gen) {
        Map<Integer, List<Cell>> cellsByEnergyLevel = new HashMap<>();

        for (Cell aliveCell : gen.getAliveCells()) {
            int energyLevel = gen.getEnergyStates().get(aliveCell);

            if (cellsByEnergyLevel.get(energyLevel) == null) {
                cellsByEnergyLevel.put(energyLevel, new LinkedList<>());
            }
            cellsByEnergyLevel.get(energyLevel).add(aliveCell);
        }

        return cellsByEnergyLevel;
    }

    /**
     * Counts alive cells per CellType in the given generation.
     *
     * @param gen the Generation instance to analyze
     * @return a Map from CellType to the count of alive cells of that type
     */
    public Map<CellType, Integer> countCellsByType(Generation gen) {
        Map<CellType, Integer> counts = gen.getAliveCells()
                                           .stream()
                                           .collect(
                                                Collectors.groupingBy(
                                                    Cell::getType, 
                                                    Collectors.collectingAndThen(
                                                        Collectors.counting(), 
                                                        Long::intValue
                                                    )
                                                )
                                            );
        
        return counts;
    }

    /**
     * Returns the top n cells sorted by descending lifePoints.
     *
     * @param gen the Generation instance to analyze
     * @param n   the number of top-energy cells to return
     * @return a List of the top n Cells by lifePoints, in descending order
     */
    public List<Cell> topEnergyCells(Generation gen, int n) {
        List<Cell> topEnergyCells = gen.getEnergyStates()
                                       .entrySet()
                                       .stream()
                                       .sorted(Comparator.comparingInt(Map.Entry<Cell, Integer>::getValue).reversed())
                                       .map((e) -> { return e.getKey(); })
                                       .limit(n)
                                       .collect(Collectors.toList());

        return topEnergyCells;
    }

    /**
     * Groups each alive cell by its number of live neighbors.
     *
     * @param gen the Generation instance to analyze
     * @return a Map from neighbor count to the List of Cells having that many alive neighbors
     */
    public Map<Integer, List<Cell>> groupByAliveNeighborCount(Generation gen) {
        Map<Integer, List<Cell>> cellsByAliveNeighborCount = new HashMap<>();

        for (Cell aliveCell : gen.getAliveCells()) {
            int aliveNeighborCount = gen.getCellAliveNeighborsCount(aliveCell);

            if (cellsByAliveNeighborCount.get(aliveNeighborCount) == null) {
                cellsByAliveNeighborCount.put(aliveNeighborCount, new LinkedList<>());
            }
            cellsByAliveNeighborCount.get(aliveNeighborCount).add(aliveCell);
        }

        return cellsByAliveNeighborCount;
    }

    /**
     * Computes summary statistics (count, min, max, sum, average) over all alive cells’ lifePoints.
     *
     * @param gen the Generation instance to analyze
     * @return an IntSummaryStatistics with aggregated lifePoints metrics
     */
    public IntSummaryStatistics energyStatistics(Generation gen) {
        IntSummaryStatistics statistics = gen.getAliveCells()
                                             .stream()
                                             .map((cell) -> { return gen.getEnergyStates().get(cell); })
                                             .collect(IntSummaryStatistics::new,
                                                      IntSummaryStatistics::accept,
                                                      IntSummaryStatistics::combine);

        return statistics;
    }

    /**
     * Returns a time series of energy statistics for each generation step in [fromStep, toStep].
     *
     * @param fromStep the starting generation index (inclusive)
     * @param toStep   the ending generation index (inclusive)
     * @return a Map from generation step index to its IntSummaryStatistics
     */
    public Map<Integer, IntSummaryStatistics> getTimeSeriesStats(int fromStep, int toStep) {
        Map<Integer, IntSummaryStatistics> statistics = new HashMap<>();
        for (int i = fromStep; i <= toStep; i++) {
            IntSummaryStatistics currentGenerationStatistics = this.energyStatistics(this.game.getGenerations().get(i));
            statistics.put(i, currentGenerationStatistics);
        }
        
        return statistics;
    }
    
    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
