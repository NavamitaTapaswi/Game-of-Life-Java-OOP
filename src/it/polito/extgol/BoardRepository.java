package it.polito.extgol;

import java.util.Optional;

public class BoardRepository extends GenericExtGOLRepository<Board, Long> {

    public BoardRepository() {
        super(Board.class);
    }

    public Board load(Long id) {
        Optional<Board> boardOptional = this.findById(id);

        Board board = null;
        
        if (boardOptional.isPresent()) {
            board = boardOptional.get();

            board.getTiles().size(); // forces initialization of tiles
            for (Tile tile : board.getTiles()) {
                if (tile.getCell() != null) {
                    tile.getCell().getLifePoints(); // force initialization of cell
                }
            }
        }

        return board;
    }

}
