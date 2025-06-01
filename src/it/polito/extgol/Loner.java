package it.polito.extgol;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * A specialized cell type that thrives in isolation, surviving with as few as one neighbor.
 */
@Entity
@DiscriminatorValue("LONER")
public class Loner extends Cell {

    public Loner() {
        super();
        this.cellType = CellType.LONER;
    }

    public Loner(Coord coord) {
        super(coord);
        this.cellType = CellType.LONER;
    }

    public Loner(Coord coord, Tile tile, Board board, Game game) {
        super(coord, tile, board, game);
        this.cellType = CellType.LONER;
    }

    @Override
    public Boolean evolve(int aliveNeighbors) {
        // Loner can survive with 1-3 neighbors
        if (this.isAlive && aliveNeighbors >= 1 && aliveNeighbors <= 3) {
            return true;
        }
        
        // For respawn, still need exactly 3 neighbors
        if (!this.isAlive && aliveNeighbors == 3) {
            return true;
        }

        return false;
    }
} 
