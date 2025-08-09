import java.util.Arrays;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.io.IOException;
import java.util.Deque;
import java.util.ArrayDeque;



public class GameState {   //5b38e604  first state hash

    public static void main(String[] args) {
        ChessSimulator chessSimulator = new ChessSimulator("d4 d5 c4 e6 Nc3 Nf6 cxd5 exd5 Nf3 Bb4 Qa4+ Nc6 Bg5 O-O e3 Bxc3+ bxc3 Bg4 Be2 Qd6 Bf4 Qd7 O-O Ne4 Rfc1 a6 h3 Bh5 Rab1 Bg6 Rxb7 Rfb8 Rxc7 Qf5 Qxc6 Re8 Bd3 h5 Bxe4 dxe4 Nd2 Qe6 Qc5 f6 Rc6 Qd7 d5 Bf7 Rc7 Qd8 d6 Re6 Nc4 Rb8 Nb6 Kh7 Rc8 Rxc8 Nxc8 Be8 Rd1 Bd7 Nb6 Be8 d7 Bf7 Qd5 Rxb6 Qxf7 Rb7 Qd5 Rxd7 Qd2 Rxd2 Rf1 Rc2 Bg3 Qd2 Kh2 h4 Bxh4 g5 Bg3 Rxa2 h4 a5 hxg5 a4 Kh3 fxg5 Kg4 Qd7+ Kxg5 Rd2 Kf4 Rd5 Rh1+ Kg7 Kxe4 Qf5#");
        for (ChessSimulator chessSimulator2 : chessSimulator) {
            GameState gameState = new GameState(chessSimulator2);
            System.out.println(gameState.stateHashHex);
        }
    }
    
    public final String stateHashHex;
    private final String fromPosition;
    private final String toPosition;
    private final boolean turnWhite;
    private final boolean turnBlack;
    public CustomTreeMap movesMap;
    public CustomTreeMap promotionsMap;
    private final int[][] boardState;
    private final String enPassent;
    private final boolean wL;
    private final boolean wR;
    private final boolean bL;
    private final boolean bR;
    private final int promotion;
    private final int moveTakenOnGrid;
    private final String inputLayer;
    
    public GameState(ChessSimulator gameState) {


        String inputLayer     = inputGameStateLayer(gameState);
        this.stateHashHex     = hashHexFNV1a(inputLayer);
        this.inputLayer       = inputLayer;
        this.boardState       = gameState.board;
        this.enPassent        = gameState.enPassant;
        this.wL               = gameState.castelWhiteLeft;
        this.wR               = gameState.castelWhiteRight;
        this.bL               = gameState.castelBlackLeft;
        this.bR               = gameState.castelBlackRight;
        this.turnWhite        = gameState.whiteTurn;
        this.turnBlack        = !gameState.whiteTurn;
        this.fromPosition     = gameState.fromPosition;
        this.toPosition       = gameState.toPosition;
        this.moveTakenOnGrid  = moveTakenOnGrid(gameState.fromPosition, gameState.toPosition);
        this.promotion        = gameState.promotion;
        this.movesMap         = new CustomTreeMap();
        this.promotionsMap    = new CustomTreeMap();
        movesMap.put(this.moveTakenOnGrid,1);
        promotionsMap.put(this.promotion,1);
        // addNumber(moveTakenOnGrid(gameState.fromPosition, gameState.toPosition), movesMap);
        // addNumber(gameState.promotion, promotionsMap);
    }


    public static void findFilesWithMoreThanTwoLines(String rootPath) {
        File root = new File(rootPath);

        Deque<File> stack = new ArrayDeque<File>();
        stack.push(root);
        
        while (!stack.isEmpty()) {
            File current = stack.pop();
            if (current.isDirectory()) {
                File[] childs = current.listFiles();
                if (childs != null) {
                    for (File child : childs) {
                        stack.push(child);
                    }
                }
            } else {
                try (BufferedReader reader = new BufferedReader(new FileReader(current))) {
                    int lineCount = 0;
                    while (reader.readLine() != null) {
                        lineCount++;
                        if (lineCount > 2) {
                            System.out.println("File: " + current.getPath() + " has more than 2 lines.");
                            break;
                        }
                    }
                } catch (IOException e) {
                    System.err.println("Error reading file: " + current.getName() + " - " + e.getMessage());
                }
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder boardStateString = new StringBuilder();
        boardStateString.append("[");
        for (int[] row : boardState) {
            boardStateString.append("[");
            for (int cell : row) {
                boardStateString.append(cell).append(' ');
            }
            boardStateString.append("]");
        }
        boardStateString.append("]");


        return  
            stateHashHex + ',' +
            fromPosition + ',' +
            toPosition + ',' +
            boardStateString.toString() + ',' +
            turnWhite + ',' +
            turnBlack + ',' +
            enPassent + ',' +
            wL + ',' +
            wR + ',' +
            bL + ',' +
            bR + ',' +
            movesMap.toString() + ',' +
            promotionsMap.toString() + ',' +
            promotion + ',' +
            inputLayer + ',' +
            moveTakenOnGrid + ',' +
            '\n'
        ;
    }

    private String inputGameStateLayer(ChessSimulator gameState) {
        StringBuilder inputLayer = new StringBuilder();
        
        inputLayer.append(inputBoardStateLayer(gameState));
        inputLayer.append(inputCastleStateLayer(gameState));
        inputLayer.append(inputEnpassantStateLayer(gameState));
        inputLayer.append(inputTurnStateLayer(gameState));
        return inputLayer.toString();
    }

    public String hashHexFNV1a (String gameState01) {
        final int FNV_OFFSET_BASIS = 0x811C9DC5;
        final int FNV_32_PRIME = 0x01000193;

        int hash = FNV_OFFSET_BASIS;
        for (int i = 0; i < gameState01.length(); i++) {
            hash ^= gameState01.charAt(i);
            hash *= FNV_32_PRIME;
            hash &= 0xFFFFFFFF;  // Keep it within 32 bits
        }
        String hexString = Integer.toHexString(hash);
    
        // Pad the hex string with leading zeros to ensure it's exactly 8 characters
        while (hexString.length() < 8) {
            hexString = "0" + hexString; // Add leading zeros
        }
    
        return hexString; 
    }

    public String hashHexSHA_256 (String gameState01) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            
            byte[] hash = digest.digest(gameState01.getBytes());
    
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static StringBuilder inputBoardStateLayer(ChessSimulator gameState) {
        int[][] board = gameState.board;
        StringBuilder inputLayer = new StringBuilder();
        int[] pieces = {0, 1, 2, 3, 4, 5, 10, 11, 12, 13, 14, 15};
        
        for (int piece : pieces) {
            for (int[] row : board) {
                for (int square : row) {
                    inputLayer.append(square == piece ? 1 : 0);
                }
            }
        }
        return inputLayer;
    }

    public static StringBuilder inputEnpassantStateLayer(ChessSimulator gameState) {
        StringBuilder inputLayer = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            inputLayer.append('0');
        }
        String enpassant = gameState.enPassant;
        if (enpassant != "") {
            int r = 8 - Character.getNumericValue(enpassant.charAt(1));
            int f = enpassant.charAt(0) - 'a';
            inputLayer.setCharAt((r % 2) * 8 + f, '1');
        }
        return inputLayer;
    }

    public static StringBuilder inputTurnStateLayer(ChessSimulator gameState) {
        StringBuilder inputLayer = new StringBuilder();
        inputLayer.append(gameState.whiteTurn ? "10" : "01");
        return inputLayer;
    }

    public static StringBuilder inputCastleStateLayer(ChessSimulator gameState) {
        boolean wL = gameState.castelWhiteLeft; 
        boolean wR = gameState.castelWhiteRight;
        boolean bL = gameState.castelBlackLeft;
        boolean bR = gameState.castelBlackRight;

        StringBuilder inputLayer = new StringBuilder();

        inputLayer.append(wL ? '1' : '0');
        inputLayer.append(wR ? '1' : '0');
        inputLayer.append(bL ? '1' : '0');
        inputLayer.append(bR ? '1' : '0');

        return inputLayer;
    }

    public static String outputLayer(ChessSimulator gameState) {
        StringBuilder outputLayer = new StringBuilder("0".repeat(4096));
        outputLayer.append(outputMoveTakenOnGridLayer(gameState.fromPosition, gameState.toPosition));
        outputLayer.append(outputPromotionLayer(gameState.promotion));
        return outputLayer.toString();
    }

    public static StringBuilder outputMoveTakenOnGridLayer(String fromSquare, String toSquare) {
        StringBuilder moveLayer = new StringBuilder("0".repeat(4096));
        moveLayer.setCharAt(moveTakenOnGrid(fromSquare, toSquare), '1');
        return moveLayer;
    }

    public static int moveTakenOnGrid(String fromSquare, String toSquare) {
        int fromIndex = (8 - Character.getNumericValue(fromSquare.charAt(1))) * 8 + (fromSquare.charAt(0) - 'a');
        int toIndex = (8 - Character.getNumericValue(toSquare.charAt(1))) * 8 + (toSquare.charAt(0) - 'a');
        return fromIndex * 64 + toIndex;
    }

    public static StringBuilder outputPromotionLayer(int promotion) {
        StringBuilder outputLayer = new StringBuilder("0".repeat(9));
        
        List<Integer> promotionPieces = Arrays.asList(9, 1, 2, 3, 4, 11, 12, 13, 14);
        int promotionIndex = promotionPieces.indexOf(promotion);
        
        outputLayer.setCharAt(promotionIndex, '1');
        
        return outputLayer;
    }

}