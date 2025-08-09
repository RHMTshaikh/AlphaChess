import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class ChessSimulator implements Iterable<ChessSimulator> {

    public static void main(String[] args) {
        ChessSimulator ch = new ChessSimulator("d4 d5 Nb3 Nb6 Nf3 Bf5 Bf4 e6 e3 Qc8 Ne5 Nf6 Be2 Nbd7 Nd2 Nxe5 Bxe5 Nd7 Rc1 Nxe5 dxe5 c5 Nf3 Bc7 Qa1 Qb8 O-O Bxe5 Nxe5 Qxe5 Rfe1 g5 b4 Qxa1 Rxa1 cxb4 Bd3 Bxd3 cxd3 Kg7 d4 Rc8 Rab1 Rc4 Rb2 a5 Reb1 Rhc8 a3 Rc1+,");
        ch.getGameStateList();
        
    }
    
    
    @Override
    public Iterator<ChessSimulator> iterator() {
        return new Iterator<ChessSimulator>() {
            // private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return moveIndex < moves.length;
            }

            @Override
            public ChessSimulator next() {
                currMove = moves[ChessSimulator.this.moveIndex++];
                return simulateMove();
            }
        };
    }
    
    public int[][] board = {
        { 1, 2, 3, 4, 5, 3, 2, 1},
        { 0, 0, 0, 0, 0, 0, 0, 0},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        {10,10,10,10,10,10,10,10},
        {11,12,13,14,15,13,12,11},
    };
    public boolean whiteTurn = true;
    public int promotion = 9;
    public String enPassant = "";
    public String fromPosition = null;
    public String toPosition = null;
    
    public boolean castelWhiteLeft = false;
    public boolean castelWhiteRight = false;
    public boolean castelBlackLeft = false;
    public boolean castelBlackRight = false;
    public String currMove;
    public int moveIndex = 0;
    
    
    private int[][] tempBoard = {
        { 1, 2, 3, 4, 5, 3, 2, 1},
        { 0, 0, 0, 0, 0, 0, 0, 0},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        { 9, 9, 9, 9, 9, 9, 9, 9},
        {10,10,10,10,10,10,10,10},
        {11,12,13,14,15,13,12,11},
    };
    private int fromPiece = 9;
    private int fromRank = -1;
    private int fromFile = -1;
    private List<Integer> ranks = new ArrayList<>();
    private List<Integer> files = new ArrayList<>();
    private List<int[]> fromPositions = new ArrayList<>();
    
    private static Map<Character, Integer> dic = Map.of('R', 1, 'N', 2, 'B', 3, 'Q', 4, 'K', 5);    

    private String blackKingPosition = "e8";
    private String whiteKingPosition = "e1";
    
    private boolean castelWhiteLeftMovement = false;
    private boolean castelWhiteRightMovement = false;
    private boolean castelBlackLeftMovement = false;
    private boolean castelBlackRightMovement = false;
    
    private String[] moves;

    public ChessSimulator() {}
    
    public ChessSimulator(String moves) {
        this.moves = moves.split(" ");
    }

    public List<ChessSimulator> getGameStateList(){
        List<ChessSimulator> gameStates = new ArrayList<>();
        while (moveIndex < moves.length) {
            currMove = moves[moveIndex++];
            gameStates.add(simulateMove());
            
        }
        return gameStates;
    }

    private ChessSimulator simulateMove() {
        ChessSimulator previousGameState = this.snapShotOfPublicFields();
        promotion = 9;
        fromPosition = null;// keep it null at the start it is good for debugging
        toPosition = null;
        fromRank = -1;
        fromFile = -1;

        if (currMove.startsWith("O")) {
            fromPosition = whiteTurn ? "e1" : "e8";
            fromPiece = whiteTurn ? 15 : 5;
            if (currMove.startsWith("O-O-O")) {
                toPosition = whiteTurn ? "c1" : "c8";

            } else if (currMove.startsWith("O-O")) {
                toPosition = whiteTurn ? "g1" : "g8";
            }
            // printBoard(moveNumber, board, enPassant, castelWhiteLeft, castelWhiteRight, castelBlackLeft, castelBlackRight, whiteTurn, currMove, fromPosition, toPosition, promotion);
            // correcting for rook postion
            if (currMove.startsWith("O-O-O")) {
                putPieceAt(9, whiteTurn ? "a1" : "a8");
                putPieceAt(whiteTurn ? 11 : 1, whiteTurn ? "d1" : "d8");

            } else if (currMove.startsWith("O-O")) {
                putPieceAt(9, whiteTurn ? "h1" : "h8");
                putPieceAt(whiteTurn ? 11 : 1, whiteTurn ? "f1" : "f8");
            }
            updateBoard(fromPosition, toPosition, promotion, board);
            updateCastelConditions(fromPosition);
            whiteTurn = !whiteTurn;
            enPassant = "";

            previousGameState.currMove = currMove;
            previousGameState.fromPosition = fromPosition;
            previousGameState.toPosition = toPosition;
            previousGameState.promotion = promotion;

            return previousGameState;
        }

        int i = currMove.indexOf('=');
        if (i != -1) {
            promotion = dic.get(currMove.charAt(i + 1));
            promotion += whiteTurn ? 10 : 0;
            // move = move.substring(0, i);
        }
        i = 0;
        if (Character.isUpperCase(currMove.charAt(i))) {
            fromPiece = dic.get(currMove.charAt(i));
            i++;
        } else {
            fromPiece = 0;
        }
        fromPiece += whiteTurn ? 10 : 0;

        i += currMove.charAt(i) == 'x' ? 1 : 0;
        
        if (Character.isDigit(currMove.charAt(i)) ||( Character.isLetter(currMove.charAt(i)) && !Character.isDigit(currMove.charAt(i+1)))) {
            if (Character.isDigit(currMove.charAt(i))) {
                fromRank = 8 - Character.getNumericValue(currMove.charAt(i));
            } else {
                fromFile = currMove.charAt(i) - 'a';
            }
            i++;
        }
        
        i += currMove.charAt(i) == 'x' ? 1 : 0;

        toPosition = currMove.substring(i, i + 2);

        ranks = fromRank == -1 ? List.of(0, 1, 2, 3, 4, 5, 6, 7) : List.of(fromRank);
        files = fromFile == -1 ? List.of(0, 1, 2, 3, 4, 5, 6, 7) : List.of(fromFile);

        fromPositions = new ArrayList<>();
        
        for (int r : ranks) {
            for (int f : files) {
                if (board[r][f] == fromPiece) {
                    fromPositions.add(new int[]{r, f});
                }
            }
        }


        if (fromPositions.size() == 1) {
            fromPosition = indexToNotation(fromPositions.get(0));
        } else {
            deepCopyBoardToTempBoard();
            for (int[] pos : fromPositions) {
                if (validMoves(pos[0], pos[1]).contains(toPosition)) {
                    fromPosition = indexToNotation(pos);
                    updateBoard(fromPosition, toPosition, 9, tempBoard);
                    if (notCheck(new String[]{whiteKingPosition, blackKingPosition}, whiteTurn ? 15 : 5, tempBoard)) {
                        updateBoard(toPosition, fromPosition, 9, tempBoard);
                        break;
                    }
                    updateBoard(toPosition, fromPosition, 9, tempBoard);
                }
            }
        }
        // printBoard(moveNumber, board, enPassant, castelWhiteLeft, castelWhiteRight, castelBlackLeft, castelBlackRight, whiteTurn, currMove, fromPosition, toPosition, promotion);
        updateBoard(fromPosition, toPosition, promotion, board);
        updateCastelConditions(fromPosition);

        if (fromPiece%10 == 0 && Math.abs(notationToIndex(toPosition)[0] - notationToIndex(fromPosition)[0]) == 2) {
            enPassant = indexToNotation(new int[]{(notationToIndex(fromPosition)[0] + (whiteTurn ? -1 : 1)), notationToIndex(fromPosition)[1]});
        } else {
            enPassant = "";
        }
        
        whiteTurn = !whiteTurn;

        previousGameState.currMove = currMove;
        previousGameState.fromPosition = fromPosition;
        previousGameState.toPosition = toPosition;
        previousGameState.promotion = promotion;

        return previousGameState;
    }

    public ChessSimulator snapShotOfPublicFields() {
        ChessSimulator copy = new ChessSimulator();
    
        // Deep copy the board
        copy.board = new int[board.length][];
        for (int i = 0; i < board.length; i++) {
            copy.board[i] = board[i].clone();
        }
    
        // Copy basic fields
        copy.currMove = this.currMove;
        copy.moveIndex = this.moveIndex;
        copy.whiteTurn = this.whiteTurn;
        copy.promotion = this.promotion;
        // copy.fromPiece = this.fromPiece;
        copy.enPassant = this.enPassant;
        copy.fromPosition = this.fromPosition;
        copy.toPosition = this.toPosition;
    
        copy.castelWhiteLeft = this.castelWhiteLeft;
        copy.castelWhiteRight = this.castelWhiteRight;
        copy.castelBlackLeft = this.castelBlackLeft;
        copy.castelBlackRight = this.castelBlackRight;
    
        return copy;
    }
    
    public void printBoard(int n, int[][] board, String enPassant, boolean castelWhiteLeft, boolean castelWhiteRight, boolean castelBlackLeft, boolean castelBlackRight, boolean whiteTurn, String move, String fromPosition, String toPosition, int promotion) {
        System.out.println();
        int r = 8;
        for (int[] row : board) {
            System.out.print(r + " ");
            r -= 1;
            for (int cell : row) {
                System.out.print(" ".repeat(3 - String.valueOf(cell).length()) + cell + ",");
            }
            System.out.println();
        }
        System.out.println("    a   b   c   d   e   f   g   h");
        System.out.println("en_passant: " + enPassant + " ".repeat(4 - String.valueOf(enPassant).length()) + " wL: " + (castelWhiteLeft ? "T" : "F") + " wR: " + (castelWhiteRight ? "T" : "F") + " bL: " + (castelBlackLeft ? "T" : "F") + " bR: " + (castelBlackRight ? "T" : "F") + " turn: " + (whiteTurn ? "W" : "B"));
        System.out.println(n + ". " + move + " ".repeat(5 - move.length()) + fromPosition + " ".repeat(5 - fromPosition.length()) + toPosition + " ".repeat(5 - toPosition.length()) + promotion + " ".repeat(2 - String.valueOf(promotion).length()));
    }

    private void deepCopyBoardToTempBoard() {
        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                tempBoard[r][f] = board[r][f];
            }
        }
    }

    private void putPieceAt( int piece, String position) {
        int[] index = notationToIndex(position);
        board[index[0]][index[1]] = piece;
    }
    
    private void updateCastelConditions(String fromPosition) {
        if (fromPosition.equals("e8")) {  // Black King
            castelBlackRightMovement = true;
            castelBlackLeftMovement = true;
        } else if (fromPosition.equals("e1")) {  // White King
            castelWhiteRightMovement = true;
            castelWhiteLeftMovement = true;
        } else if (fromPosition.equals("a8")) {  // Black's left rook
            castelBlackLeftMovement = true;
        } else if (fromPosition.equals("h8")) {  // Black's right rook
            castelBlackRightMovement = true;
        } else if (fromPosition.equals("a1")) {  // White's left rook
            castelWhiteLeftMovement = true;
        } else if (fromPosition.equals("h1")) {  // White's right rook
            castelWhiteRightMovement = true;
        }

        castelWhiteLeft  = !castelWhiteLeftMovement  && emptyCells(new String[]{"b1", "c1", "d1"}) && notCheck(new String[]{"c1", "d1", "e1"}, 11, board);
        castelWhiteRight = !castelWhiteRightMovement && emptyCells(new String[]{"f1", "g1"}) && notCheck(new String[]{"e1", "f1", "g1"}, 11, board);
        castelBlackLeft  = !castelBlackLeftMovement  && emptyCells(new String[]{"b8", "c8", "d8"}) && notCheck(new String[]{"c8", "d8", "e8"}, 1, board);
        castelBlackRight = !castelBlackRightMovement && emptyCells(new String[]{"f8", "g8"}) && notCheck(new String[]{"e8", "f8", "g8"}, 1, board);
    }
    
    private void updateBoard(String fromPosition, String toPosition, int promotion, int[][] board) {
        putPieceAt(promotion==9 ? fromPiece : promotion, toPosition);
        putPieceAt(9, fromPosition);

        if (enPassant.equals(toPosition) && fromPiece % 10 == 0) {
            putPieceAt(9, indexToNotation(new int[]{8 - Character.getNumericValue(enPassant.charAt(1))+(whiteTurn ? 1: -1), enPassant.charAt(0) - 'a'}));
        }

        if (fromPiece == 15) {
            whiteKingPosition = toPosition;
        } else if (fromPiece == 5) {
            blackKingPosition = toPosition;
        }
    }

    private boolean notCheck(String[] positions, int piece, int[][] board) {
        for (int r = 0; r < 8; r++) {
            for (int f = 0; f < 8; f++) {
                if (opponent(r, f, piece) && containsAnySubstring(positions, validMoves(r, f))) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean containsAnySubstring(String[] positions, List<String> moves) {
        for (String position : positions) {
            if (moves.contains(position)) {
                return true;
            }
        }
        return false;
    }

    private List<String> validMoves(int r, int f) {
        List<String> moves = new ArrayList<>();
        int piece = board[r][f];
        if (piece == 0) { // black pawn
            if (inside(r + 1, f) && empty(r + 1, f)) {
                moves.add(indexToNotation(new int[]{r + 1, f}));
                if (r == 1 && empty(r + 2, f)) {
                    moves.add(indexToNotation(new int[]{r + 2, f}));
                }
            }
            if (inside(r + 1, f - 1) && (opponent(r + 1, f - 1, piece) || enPassant.equals(indexToNotation(new int[]{r + 1, f - 1})))) {
                moves.add(indexToNotation(new int[]{r + 1, f - 1}));
            }
            if (inside(r + 1, f + 1) && (opponent(r + 1, f + 1, piece) || enPassant.equals(indexToNotation(new int[]{r + 1, f + 1})))) {
                moves.add(indexToNotation(new int[]{r + 1, f + 1}));
            }
        } else if (piece == 10) { // white pawn
            if (inside(r - 1, f) && empty(r - 1, f)) {
                moves.add(indexToNotation(new int[]{r - 1, f}));
                if (r == 6 && empty(r - 2, f)) {
                    moves.add(indexToNotation(new int[]{r - 2, f}));
                }
            }
            if (inside(r - 1, f - 1) && (opponent(r - 1, f - 1, piece) || enPassant.equals(indexToNotation(new int[]{r - 1, f - 1})))) {
                moves.add(indexToNotation(new int[]{r - 1, f - 1}));
            }
            if (inside(r - 1, f + 1) && (opponent(r - 1, f + 1, piece) || enPassant.equals(indexToNotation(new int[]{r - 1, f + 1})))) {
                moves.add(indexToNotation(new int[]{r - 1, f + 1}));
            }
        } else if (piece % 10 == 1) { // rook
            for (int[] direction : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                for (int i = 1; i < 8; i++) {
                    int newR = r + i * direction[0];
                    int newF = f + i * direction[1];
                    if (!inside(newR, newF)) {
                        break;
                    } else if (empty(newR, newF)) {
                        moves.add(indexToNotation(new int[]{newR, newF}));
                    } else if (opponent(newR, newF, piece)) {
                        moves.add(indexToNotation(new int[]{newR, newF}));
                        break;
                    } else {
                        break;
                    }
                }
            }
        } else if (piece % 10 == 2) { // knight
            for (int[] direction : new int[][]{{1, 2}, {1, -2}, {-1, 2}, {-1, -2}, {2, 1}, {2, -1}, {-2, 1}, {-2, -1}}) {
                int newR = r + direction[0];
                int newF = f + direction[1];
                if (inside(newR, newF) && !sameTeam(newR, newF, piece)) {
                    moves.add(indexToNotation(new int[]{newR, newF}));
                }
            }
        } else if (piece % 10 == 3) { // bishop
            for (int[] direction : new int[][]{{1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
                for (int i = 1; i < 8; i++) {
                    int newR = r + i * direction[0];
                    int newF = f + i * direction[1];
                    if (!inside(newR, newF)) {
                        break;
                    } else if (empty(newR, newF)) {
                        moves.add(indexToNotation(new int[]{newR, newF}));
                    } else if (opponent(newR, newF, piece)) {
                        moves.add(indexToNotation(new int[]{newR, newF}));
                        break;
                    } else {
                        break;
                    }
                }
            }
        } else if (piece % 10 == 4) { // queen
            for (int[] direction : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
                for (int i = 1; i < 8; i++) {
                    int newR = r + i * direction[0];
                    int newF = f + i * direction[1];
                    if (!inside(newR, newF)) {
                        break;
                    } else if (empty(newR, newF)) {
                        moves.add(indexToNotation(new int[]{newR, newF}));
                    } else if (opponent(newR, newF, piece)) {
                        moves.add(indexToNotation(new int[]{newR, newF}));
                        break;
                    } else {
                        break;
                    }
                }
            }
        } else if (piece % 10 == 5) { // king
            for (int[] direction : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
                int newR = r + direction[0];
                int newF = f + direction[1];
                if (inside(newR, newF) && !sameTeam(newR, newF, piece)) {
                    moves.add(indexToNotation(new int[]{newR, newF}));
                }
            }
        }
        return moves;
    }

    private boolean inside(int r, int f) {
        return r >= 0 && r < 8 && f >= 0 && f < 8;
    }

    private boolean empty(int r, int f) {
        return board[r][f] == 9;
    }

    private boolean opponent(int r, int f, int piece) {
        return board[r][f] != 9 && (board[r][f] < 10) != (piece < 10);
    }

    private boolean sameTeam(int r, int f, int piece) {
        return board[r][f] != 9 && (board[r][f] < 10) == (piece < 10);
    }

    private int pieceAt(String position) {
        int[] index = notationToIndex(position);
        return board[index[0]][index[1]];
    }
    
    private boolean emptyCells(String[] positions) {
        for (String position : positions) {
            if (pieceAt(position) != 9) {
                return false;
            }
        }
        return true;
    }
    
    private int[] notationToIndex(String notation) {
        if (notation == null) {
            throw new IllegalArgumentException("position is null at " + (moveIndex+1) + " " + moves[moveIndex] + "  moves: " + Arrays.toString(moves));
        }
        int[] index = new int[2];
        index[0] = 8 - Character.getNumericValue(notation.charAt(1));
        index[1] = notation.charAt(0) - 'a';
        return index;
    }

    private String indexToNotation(int[] index) {
        char file = (char) ('a' + index[1]);
        int rank = 8 - index[0];
        return "" + file + rank;
    }
}