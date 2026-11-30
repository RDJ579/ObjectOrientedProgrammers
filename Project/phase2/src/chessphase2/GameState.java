package chessphase2;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stores the integrated chess game state independently of Swing.
 * Uses ChessRules to validate legal chess moves.
 */
public final class GameState {
    private final ChessPiece[][] board = new ChessPiece[8][8];
    private final List<MoveRecord> history = new ArrayList<>();
    private ChessPiece.Side turn = ChessPiece.Side.WHITE;
    private ChessPiece.Side winner;

    /** Creates a new game. */
    public GameState() {
        reset();
    }

    /** Restores the standard starting board and player turn. */
    public void reset() {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                board[row][col] = null;
            }
        }

        history.clear();
        turn = ChessPiece.Side.WHITE;
        winner = null;

        ChessPiece.Type[] back = {
            ChessPiece.Type.ROOK,
            ChessPiece.Type.KNIGHT,
            ChessPiece.Type.BISHOP,
            ChessPiece.Type.QUEEN,
            ChessPiece.Type.KING,
            ChessPiece.Type.BISHOP,
            ChessPiece.Type.KNIGHT,
            ChessPiece.Type.ROOK
        };

        for (int col = 0; col < 8; col++) {
            board[0][col] = new ChessPiece(
                    ChessPiece.Side.BLACK, back[col]);
            board[1][col] = new ChessPiece(
                    ChessPiece.Side.BLACK, ChessPiece.Type.PAWN);

            board[6][col] = new ChessPiece(
                    ChessPiece.Side.WHITE, ChessPiece.Type.PAWN);
            board[7][col] = new ChessPiece(
                    ChessPiece.Side.WHITE, back[col]);
        }
    }

    /**
     * @return the piece on a square or null if the square is empty
     */
    public ChessPiece getPiece(int row, int col) {
        requireSquare(row, col);
        return board[row][col];
    }

    /** @return the current player */
    public ChessPiece.Side getTurn() {
        return turn;
    }

    /** @return the winner or null if the game has not ended */
    public ChessPiece.Side getWinner() {
        return winner;
    }

    /** Checks if a player's King is currently in check. */
    public boolean isInCheck(ChessPiece.Side side) {
        return ChessRules.isInCheck(this, side);
    }

    /** Used internally when testing hypothetical legal moves. */
    void setForRuleCheck(int row, int col, ChessPiece piece) {
        board[row][col] = piece;
    }

    /** @return a read-only list of completed moves */
    public List<MoveRecord> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Applies a legal chess move.
     * Illegal moves do not change the game state.
     */
    public MoveRecord move(
            int fromRow, int fromCol, int toRow, int toCol) {

        requireSquare(fromRow, fromCol);
        requireSquare(toRow, toCol);

        if (winner != null) {
            throw new IllegalArgumentException(
                    "Checkmate. Start a new game.");
        }

        ChessPiece moving = board[fromRow][fromCol];

        if (moving == null) {
            throw new IllegalArgumentException(
                    "Select a square containing a piece.");
        }

        if (moving.getSide() != turn) {
            throw new IllegalArgumentException(
                    "It is " + turn + "'s turn.");
        }

        if (!ChessRules.isPseudoLegal(
                this, fromRow, fromCol, toRow, toCol)) {
            throw new IllegalArgumentException(
                    "That piece cannot legally move there.");
        }

        if (!ChessRules.isLegalMove(
                this, fromRow, fromCol, toRow, toCol)) {
            throw new IllegalArgumentException(
                    "That move would leave your King in check.");
        }

        ChessPiece captured = board[toRow][toCol];

        MoveRecord record = new MoveRecord(
                fromRow, fromCol, toRow, toCol, moving, captured);

        board[toRow][toCol] = moving;
        board[fromRow][fromCol] = null;
        history.add(record);

        turn = ChessRules.opposite(turn);

        if (ChessRules.isInCheck(this, turn)
                && !ChessRules.hasAnyLegalMove(this, turn)) {
            winner = moving.getSide();
        }

        return record;
    }

    /**
     * Undoes the last move, restoring any captured piece.
     * @return true if a move was undone
     */
    public boolean undo() {
        if (history.isEmpty()) return false;

        MoveRecord last = history.remove(history.size() - 1);

        board[last.getFromRow()][last.getFromCol()] = last.getMoved();
        board[last.getToRow()][last.getToCol()] = last.getCaptured();

        turn = last.getMoved().getSide();
        winner = null;

        return true;
    }

    /** Saves the board, player turn, winner, and move history. */
    public void save(Path file) throws IOException {
        List<String> lines = new ArrayList<>();

        lines.add("CHESS_PHASE2_V1");
        lines.add("TURN " + turn.name());
        lines.add("WINNER " +
                (winner == null ? "NONE" : winner.name()));

        for (int row = 0; row < 8; row++) {
            StringBuilder line = new StringBuilder();

            for (int col = 0; col < 8; col++) {
                if (col > 0) line.append(' ');

                line.append(board[row][col] == null
                        ? "--" : board[row][col].getCode());
            }

            lines.add(line.toString());
        }

        lines.add("HISTORY " + history.size());

        for (MoveRecord record : history) {
            lines.add(record.toSaveLine());
        }

        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /** Loads a saved game from a text file. */
    public static GameState load(Path file) throws IOException {
        List<String> lines =
                Files.readAllLines(file, StandardCharsets.UTF_8);

        if (lines.size() < 12
                || !"CHESS_PHASE2_V1".equals(lines.get(0))) {
            throw new IllegalArgumentException(
                    "This is not a Phase 2 chess save file.");
        }

        GameState restored = new GameState();

        if (!lines.get(1).startsWith("TURN ")
                || !lines.get(2).startsWith("WINNER ")) {
            throw new IllegalArgumentException(
                    "Missing saved player information.");
        }

        restored.turn = ChessPiece.Side.valueOf(
                lines.get(1).substring(5));

        String winnerText = lines.get(2).substring(7);

        restored.winner = "NONE".equals(winnerText)
                ? null : ChessPiece.Side.valueOf(winnerText);

        for (int row = 0; row < 8; row++) {
            String[] cells =
                    lines.get(row + 3).trim().split("\\s+");

            if (cells.length != 8) {
                throw new IllegalArgumentException(
                        "Invalid saved board row.");
            }

            for (int col = 0; col < 8; col++) {
                restored.board[row][col] =
                        ChessPiece.fromCode(cells[col]);
            }
        }

        String countLine = lines.get(11);

        if (!countLine.startsWith("HISTORY ")) {
            throw new IllegalArgumentException(
                    "Missing saved history.");
        }

        int count = Integer.parseInt(countLine.substring(8));

        if (count < 0 || lines.size() != 12 + count) {
            throw new IllegalArgumentException(
                    "Incorrect saved move count.");
        }

        restored.history.clear();

        for (int i = 0; i < count; i++) {
            restored.history.add(
                    MoveRecord.fromSaveLine(lines.get(12 + i)));
        }

        return restored;
    }

    private static void requireSquare(int row, int col) {
        if (row < 0 || row >= 8 || col < 0 || col >= 8) {
            throw new IllegalArgumentException(
                    "Square must be inside the 8x8 chessboard.");
        }
    }
}