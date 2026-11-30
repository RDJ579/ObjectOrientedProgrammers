package chessphase2;

/**
 * Phase 3 chess movement rules.
 * The board is stored by GameState.
 * Special chess rules are not implemented.
 */
public final class ChessRules {
    private ChessRules() { }

    /** Returns the opposing side. */
    public static ChessPiece.Side opposite(ChessPiece.Side side) {
        return side == ChessPiece.Side.WHITE
                ? ChessPiece.Side.BLACK
                : ChessPiece.Side.WHITE;
    }

    /**
     * Checks movement patterns, blocking pieces, and captures.
     * This method does not check whether the player's King stays safe.
     */
    public static boolean isPseudoLegal(
            GameState state, int fr, int fc, int tr, int tc) {

        if (!inside(fr, fc) || !inside(tr, tc)
                || (fr == tr && fc == tc)) return false;

        ChessPiece moving = state.getPiece(fr, fc);
        if (moving == null) return false;

        ChessPiece target = state.getPiece(tr, tc);

        if (target != null && (
                target.getSide() == moving.getSide()
                || target.getType() == ChessPiece.Type.KING)) {
            return false;
        }

        int dr = tr - fr;
        int dc = tc - fc;
        int absR = Math.abs(dr);
        int absC = Math.abs(dc);

        switch (moving.getType()) {
            case PAWN:
                int direction =
                        moving.getSide() == ChessPiece.Side.WHITE ? -1 : 1;
                int start =
                        moving.getSide() == ChessPiece.Side.WHITE ? 6 : 1;

                if (dc == 0 && target == null) {
                    if (dr == direction) return true;

                    return dr == 2 * direction
                            && fr == start
                            && state.getPiece(fr + direction, fc) == null;
                }

                return absC == 1
                        && dr == direction
                        && target != null;

            case KNIGHT:
                return (absR == 2 && absC == 1)
                        || (absR == 1 && absC == 2);

            case KING:
                return Math.max(absR, absC) == 1;

            case BISHOP:
                return absR == absC
                        && pathClear(state, fr, fc, tr, tc);

            case ROOK:
                return (dr == 0 || dc == 0)
                        && pathClear(state, fr, fc, tr, tc);

            case QUEEN:
                return (dr == 0 || dc == 0 || absR == absC)
                        && pathClear(state, fr, fc, tr, tc);

            default:
                return false;
        }
    }

    /**
     * Checks a complete move, including the safety of the moving King.
     */
    public static boolean isLegalMove(
            GameState state, int fr, int fc, int tr, int tc) {

        if (!isPseudoLegal(state, fr, fc, tr, tc)) return false;

        ChessPiece moving = state.getPiece(fr, fc);
        ChessPiece captured = state.getPiece(tr, tc);

        state.setForRuleCheck(fr, fc, null);
        state.setForRuleCheck(tr, tc, moving);

        try {
            return !isInCheck(state, moving.getSide());
        } finally {
            state.setForRuleCheck(fr, fc, moving);
            state.setForRuleCheck(tr, tc, captured);
        }
    }

    /** Checks whether a player's King is being attacked. */
    public static boolean isInCheck(
            GameState state, ChessPiece.Side side) {

        int kingRow = -1;
        int kingCol = -1;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                ChessPiece piece = state.getPiece(r, c);

                if (piece != null
                        && piece.getSide() == side
                        && piece.getType() == ChessPiece.Type.KING) {
                    kingRow = r;
                    kingCol = c;
                }
            }
        }

        if (kingRow < 0) {
            throw new IllegalStateException("Missing " + side + " King.");
        }

        return isSquareAttacked(
                state, kingRow, kingCol, opposite(side));
    }

    /** Checks whether a square is attacked by a side. */
    public static boolean isSquareAttacked(
            GameState state, int targetRow, int targetCol,
            ChessPiece.Side attackingSide) {

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                ChessPiece piece = state.getPiece(r, c);

                if (piece == null
                        || piece.getSide() != attackingSide) continue;

                int dr = targetRow - r;
                int dc = targetCol - c;
                int ar = Math.abs(dr);
                int ac = Math.abs(dc);

                switch (piece.getType()) {
                    case PAWN:
                        int dir =
                                attackingSide == ChessPiece.Side.WHITE
                                        ? -1 : 1;
                        if (dr == dir && ac == 1) return true;
                        break;

                    case KNIGHT:
                        if ((ar == 2 && ac == 1)
                                || (ar == 1 && ac == 2)) return true;
                        break;

                    case KING:
                        if (Math.max(ar, ac) == 1) return true;
                        break;

                    case ROOK:
                        if ((dr == 0 || dc == 0)
                                && !(dr == 0 && dc == 0)
                                && pathClear(state, r, c,
                                        targetRow, targetCol)) return true;
                        break;

                    case BISHOP:
                        if (ar == ac && ar != 0
                                && pathClear(state, r, c,
                                        targetRow, targetCol)) return true;
                        break;

                    case QUEEN:
                        if ((dr == 0 || dc == 0 || ar == ac)
                                && !(dr == 0 && dc == 0)
                                && pathClear(state, r, c,
                                        targetRow, targetCol)) return true;
                        break;

                    default:
                        break;
                }
            }
        }

        return false;
    }

    /** Checks if the specified player has any legal moves. */
    public static boolean hasAnyLegalMove(
            GameState state, ChessPiece.Side side) {

        for (int fr = 0; fr < 8; fr++) {
            for (int fc = 0; fc < 8; fc++) {
                ChessPiece piece = state.getPiece(fr, fc);

                if (piece == null || piece.getSide() != side) continue;

                for (int tr = 0; tr < 8; tr++) {
                    for (int tc = 0; tc < 8; tc++) {
                        if (isLegalMove(state, fr, fc, tr, tc)) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /** Checks that no pieces block a sliding move. */
    private static boolean pathClear(
            GameState state, int fr, int fc, int tr, int tc) {

        int dr = Integer.compare(tr, fr);
        int dc = Integer.compare(tc, fc);

        if (dr == 0 && dc == 0) return false;

        int row = fr + dr;
        int col = fc + dc;

        while (row != tr || col != tc) {
            if (state.getPiece(row, col) != null) return false;

            row += dr;
            col += dc;
        }

        return true;
    }

    private static boolean inside(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }
}