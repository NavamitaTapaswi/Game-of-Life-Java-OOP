package it.polito.extgol;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * A specialized cell type that thrives in crowded environments, surviving with up to eight neighbors.
 */
@Entity
@DiscriminatorValue("SOCIAL")
public class Social extends Cell {

    public Social() {
        super();
        this.cellType = CellType.SOCIAL;
    }

    public Social(Coord coord) {
        super(coord);
        this.cellType = CellType.SOCIAL;
    }

    public Social(Coord coord, Tile tile, Board board, Game game) {
        super(coord, tile, board, game);
        this.cellType = CellType.SOCIAL;
    }

    @Override
    public Boolean evolve(int aliveNeighbors) {
        // Social can survive with 2-8 neighbors
        if (this.isAlive && aliveNeighbors >= 2 && aliveNeighbors <= 8) {
            return true;
        }
        
        // For respawn, still need exactly 3 neighbors
        if (!this.isAlive && aliveNeighbors == 3) {
            return true;
        }

        return false;
    }
} 
