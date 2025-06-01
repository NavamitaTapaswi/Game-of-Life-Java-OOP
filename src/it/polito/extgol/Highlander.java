package it.polito.extgol;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;

/**
 * A specialized cell type that can survive death-inducing conditions for three consecutive generations.
 */
@Entity
@DiscriminatorValue("HIGHLANDER")
public class Highlander extends Cell {
    
    @Column(name = "death_generation_count", nullable = false)
    private int deathGenerationCount = 0;

    public Highlander() {
        super();
        this.cellType = CellType.HIGHLANDER;
    }

    public Highlander(Coord coord) {
        super(coord);
        this.cellType = CellType.HIGHLANDER;
    }

    public Highlander(Coord coord, Tile tile, Board board, Game game) {
        super(coord, tile, board, game);
        this.cellType = CellType.HIGHLANDER;
    }

    @Override
    public Boolean evolve(int aliveNeighbors) {
        // Check if we're in a death-inducing condition
        boolean isDeathCondition = (aliveNeighbors < 2 || aliveNeighbors > 3);
        
        if (isDeathCondition && this.isAlive) {
            deathGenerationCount++;
            if (deathGenerationCount <= 3) {
                // Can survive for three generations in death conditions
                return true;
            }
        } else {
            // Reset counter if not in death condition
            deathGenerationCount = 0;
        }

        // Use parent's evolve method for normal conditions
        return super.evolve(aliveNeighbors);
    }
} 
