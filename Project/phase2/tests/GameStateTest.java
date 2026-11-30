import chessphase2.ChessPiece;
import chessphase2.GameState;
import chessphase2.MoveRecord;
import java.nio.file.Files;
import java.nio.file.Path;

/** Tests movement, capture, check and checkmate. */
public final class GameStateTest {
    private static int checks;

    private static void check(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        checks++;
    }

    private static void illegal(
            GameState game, String from, String to) {

        int count = game.getHistory().size();
        ChessPiece.Side turn = game.getTurn();

        ChessPiece atFrom =
                game.getPiece(row(from), col(from));
        ChessPiece atTo =
                game.getPiece(row(to), col(to));

        try {
            game.move(row(from), col(from), row(to), col(to));

            throw new AssertionError(
                    "Move should be rejected: " + from + " " + to);
        } catch (IllegalArgumentException expected) {
            // Expected illegal move
        }

        check(game.getHistory().size() == count,
                "History unchanged on illegal move");

        check(game.getTurn() == turn,
                "Turn unchanged on illegal move");

        check(game.getPiece(row(from), col(from)) == atFrom
                && game.getPiece(row(to), col(to)) == atTo,
                "Board unchanged on illegal move");
    }

    private static int row(String square) {
        return 8 - Character.digit(square.charAt(1), 10);
    }

    private static int col(String square) {
        return Character.toUpperCase(square.charAt(0)) - 'A';
    }

    private static MoveRecord move(
            GameState game, String from, String to) {

        return game.move(
                row(from), col(from), row(to), col(to));
    }

    public static void main(String[] args) throws Exception {
        GameState game = new GameState();

        check(game.getPiece(row("E1"), col("E1"))
                .getType() == ChessPiece.Type.KING,
                "White King starts on E1");

        check(game.getPiece(row("E8"), col("E8"))
                .getType() == ChessPiece.Type.KING,
                "Black King starts on E8");

        check(!game.isInCheck(ChessPiece.Side.WHITE),
                "Initial White King is safe");

        illegal(game, "E2", "E5");
        illegal(game, "F1", "B5");
        illegal(game, "A7", "A6");

        move(game, "E2", "E4");
        move(game, "D7", "D5");
        MoveRecord capture = move(game, "E4", "D5");

        check(capture.getCaptured() != null,
                "Pawn capture recorded");

        check(game.getPiece(row("D5"), col("D5"))
                .getSide() == ChessPiece.Side.WHITE,
                "White Pawn on captured square");

        check(game.undo(), "Undo works");

        check(game.getPiece(row("D5"), col("D5"))
                .getSide() == ChessPiece.Side.BLACK,
                "Undo restores captured Pawn");

        check(game.getTurn() == ChessPiece.Side.WHITE,
                "Undo restores player turn");

        GameState checkGame = new GameState();

        move(checkGame, "E2", "E4");
        move(checkGame, "F7", "F6");
        move(checkGame, "D1", "H5");

        check(checkGame.isInCheck(ChessPiece.Side.BLACK),
                "Queen puts Black King in check");

        illegal(checkGame, "A7", "A6");

        move(checkGame, "G7", "G6");

        check(!checkGame.isInCheck(ChessPiece.Side.BLACK),
                "Check blocked by pawn");

        GameState mate = new GameState();

        move(mate, "F2", "F3");
        move(mate, "E7", "E5");
        move(mate, "G2", "G4");

        MoveRecord finalMove =
                move(mate, "D8", "H4");

        check(finalMove.getCaptured() == null,
                "Checkmate does not capture King");

        check(mate.isInCheck(ChessPiece.Side.WHITE),
                "White King is in check");

        check(mate.getWinner() == ChessPiece.Side.BLACK,
                "Black wins by checkmate");

        check(mate.getPiece(row("E1"), col("E1"))
                .getType() == ChessPiece.Type.KING,
                "White King remains on board");

        illegal(mate, "A2", "A3");

        Path file =
                Files.createTempFile("chess-phase3", ".txt");

        try {
            mate.save(file);

            GameState restored = GameState.load(file);

            check(restored.getWinner()
                    == ChessPiece.Side.BLACK,
                    "Save/load checkmate");

            check(restored.getHistory().size() == 4,
                    "Save/load move history");

            check(restored.undo(),
                    "Undo after loading");

            check(restored.getWinner() == null,
                    "Undo clears winner");
        } finally {
            Files.deleteIfExists(file);
        }

        System.out.println(
                "All " + checks +
                " Phase 3 rules checks passed.");
    }
}