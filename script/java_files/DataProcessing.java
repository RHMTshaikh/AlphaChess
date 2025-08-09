import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class DataProcessing { //5b38e604  first state hash

    public static void main(String[] args) {
        
        String gamesDir = "AlphaChess\\data\\processed\\games";
        String gamesStateDir = "AlphaChess\\data\\processed\\game_states";
        String gamesStateDir2 = "AlphaChess\\data\\processed\\game_states2";
        String saveDir = "AlphaChess\\data\\processed\\games\\removeIllegal";
        String progressFilePath = "AlphaChess\\script\\java_files\\progress.csv";
        // String[] types =  { "string", "string", "int", "int", "string", "string", "string", "int", "string" };
        // System.out.println(Arrays.toString(types));
        
        // removeIllegalGames(gamesDir, saveDir);
        saveGameStates(gamesDir, gamesStateDir, gamesStateDir2, progressFilePath);

        // pickFilesAndMerge("data\\processed\\1", "data\\processed\\2");
        
        
    }
    
    static long startTime ;
    static long endTime ;
    
    static volatile int lastFileIndex = 0;
    static volatile int lastLineIndex = 0;
    static volatile int lastMoveIndex = 0;
    static CountDownLatch latch = new CountDownLatch(0);

    public static void saveGameStates(String gamesDir, String gamesStateDir, String gamesStateDir2, String progressFilePath) {
        startTime = System.currentTimeMillis();

        File file = new File(gamesStateDir2);
        if (!file.exists()) {
            file.mkdir();
        }

        int numberOfExecuterThreads = 3;

        ExecutorService executor = Executors.newFixedThreadPool(numberOfExecuterThreads); 

        // String[] headings  = { "stateHashHex", "turnWhite", "turnBlack", "movesMap", "promotionsMap", "boardState", "enPassent", "wL", "wR", "bL", "bR", "inputLayer" };
        String[] headings  = { "stateHashHex", "movesMap", "promotionsMap" };
        String[] dataTypes = { "string", "treemap", "treemap" };
        
        final GameStateDataFrame cacheDF = new GameStateDataFrame(headings, dataTypes );

        Row lastProgress = new DataFrame(progressFilePath, new String[] {"int", "int", "int"}).lastRow();

        lastFileIndex = (int) lastProgress.column("file_number");
        lastLineIndex = (int) lastProgress.column("index");
        lastMoveIndex = (int) lastProgress.column("move_number");

        System.out.println("Starting At File: " + lastFileIndex + ", Line: " + lastLineIndex );


        File gamesDirFile = new File(gamesDir);

        int MAX_SIZE = 10000;

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            int lf = lastFileIndex;
            int ll = lastLineIndex;
            int lm = lastMoveIndex;
            System.out.println("Shutdown hook triggered... Waiting for tasks to complete.");
            System.out.println("1Consumed till: File: " + lf + ", Line: " + ll + ", Move: " + lm+ " - in hook" );
            executor.shutdown();
            try {
                // Wait for existing tasks to complete
                if (!executor.awaitTermination(1, TimeUnit.MINUTES)) {
                    System.err.println("Forcing executor shutdown...");
                    executor.shutdownNow(); // Force shutdown if tasks take too long
                }
            } catch (InterruptedException e) {
                System.err.println("Shutdown interrupted.");
                executor.shutdownNow(); // Force shutdown on interruption
                Thread.currentThread().interrupt();
            }


            DataFrame progressDF = new DataFrame(progressFilePath, new String[] {"int", "int", "int"});
            progressDF.addRow(new Object[] {lf, ll, lm});
            progressDF.to_csv_overwrite(progressFilePath);

            System.out.println("2Consumed till: File: " + lf + ", Line: " + ll + ", Move: " + lm+ " - in hook" );

            endTime = System.currentTimeMillis();
            System.out.println("Execution time: " + (endTime-startTime)/1000 + " s");

        }));



        for (; lastFileIndex < gamesDirFile.listFiles().length; lastFileIndex++) {
            
            System.out.println("FileFileFile: " + lastFileIndex);
            
            file = new File(gamesDir + '/' + lastFileIndex + ".csv");
            if (!file.exists()) {
                System.out.println(file.getAbsolutePath() + " : does not exist");
                continue;
            }
            
            GameStateDataFrame gamesDF = new GameStateDataFrame(file.getAbsolutePath(), new String[] { "string", "string", "int", "int", "string", "string", "string", "int", "string" });
            
            Column movesColumn = gamesDF.column("moves");

            for (; lastLineIndex < gamesDF.length(); lastLineIndex++) {
                
                String moves = (String) movesColumn.dataRows.get(lastLineIndex);
                ChessSimulator chessSimulator = new ChessSimulator(moves);
                
                List<ChessSimulator> chessStateList = chessSimulator.getGameStateList();
                
                for (; lastMoveIndex < chessStateList.size(); lastMoveIndex++ ) {
                    GameState gameStateRow = new GameState(chessStateList.get(lastMoveIndex));

                    int index = Collections.binarySearch(
                        (List<String>) (List<?>) cacheDF.column("stateHashHex").dataRows, 
                        gameStateRow.stateHashHex, 
                        new HexStringComparator()
                    );
                    
                    if (index < 0) {
                        index = -(index + 1); // Get the insertion point
                        cacheDF.addRow(index, gameStateRow);
                    } else {
                        cacheDF.updateTreeMap(index, gameStateRow);
                    }
                    
                    // if (cacheDF.length()%10000 == 0) {
                    //     System.out.println("cacheDF rows: " + cacheDF.length());
                    // }
                    

                    if (cacheDF.length() >= MAX_SIZE) {
                        System.out.println("cacheDF full, size: " + cacheDF.length());
                        // System.out.println("DataFrame size in memory: " + cacheDF.calculateSize()/1000000 + " MB");
                        
                        List<Callable<Void>> callablesList = new ArrayList<>();
                        ArrayList<int[]> arrlist = cacheDF.getIntervalArray();
                        latch = new CountDownLatch(arrlist.size());
                        for (int[] indexes : arrlist) {
                            callablesList.add(()->{
                                String path = saveLocation(gamesStateDir2, (String) cacheDF.column("stateHashHex").dataRows.get(indexes[0]));
                                cacheDF.to_csv_append(path, indexes[0], indexes[1] );
                                latch.countDown();
                                return null;
                            });
                            
                        }
                        
                        try {
                            executor.invokeAll(callablesList);
                        } catch (InterruptedException e) {
                            // Thread.currentThread().interrupt();
                        }

                        try {
                            latch.await();
                            cacheDF.clear();
                            System.out.println("Consumed till: File: " + lastFileIndex + ", Line: " + lastLineIndex + ", Move: " + lastMoveIndex );
                        } catch (InterruptedException e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        }

                    }
                }
                lastMoveIndex = 0;
            }
            lastLineIndex = 0;

            if (lastFileIndex%50==0) {
                System.out.println("Transfering Files");
                pickFilesAndMerge(gamesStateDir, gamesStateDir2);
                System.out.println("Transfer Complete");
            }
        }
        System.out.println("Transfering Files");
        pickFilesAndMerge(gamesStateDir, gamesStateDir2);
        System.out.println("Transfer Complete");

    }
            
    public static void pickFilesAndMerge(String dirPath1, String dirPath2) throws IllegalArgumentException{
        File dir1 = new File(dirPath1);
        if (!dir1.exists()) {
            dir1.mkdirs();
        }
        File dir2 = new File(dirPath2);
        if (!dir2.exists()) {
            throw new IllegalArgumentException("No directory exists in - " + dirPath2);
        }
        System.out.println("Total number of Files: " + dir2.list().length);
        int i = 0;
        for (File file2 : dir2.listFiles()) {
            if (file2.isDirectory()) {
                continue;
            }

            File targetFile = new File(dir1+"/"+file2.getName());
            String[] dataTypes = { "string", "treemap", "treemap" };
            String destinationFilePath = dirPath1 + "/" + targetFile.getName();

            if (targetFile.exists()) {
    
                GameStateDataFrame DF1 = new GameStateDataFrame(targetFile.getAbsolutePath(), dataTypes);
                GameStateDataFrame DF2 = new GameStateDataFrame(file2.getAbsolutePath(), dataTypes);
                GameStateDataFrame mergedDF = GameStateDataFrame.merge(DF1, DF2);
                
                mergedDF.to_csv_overwrite(destinationFilePath);
                
            } else {
                GameStateDataFrame DF2 = new GameStateDataFrame(file2.getAbsolutePath(), dataTypes);
                DF2.to_csv_overwrite(destinationFilePath);
            }
            file2.delete();
            System.out.println(++i + ". Deleted File: " + file2.getName());
        }
    }

    public static void mergeFiles(String filePath1, String filePath2, String destinationPath) throws IllegalArgumentException{
        File file1 = new File(filePath1);
        if (!file1.exists()) {
            throw new IllegalArgumentException("No File exists in - " + filePath1);
        }
        File file2 = new File(filePath1);
        if (!file2.exists()) {
            throw new IllegalArgumentException("No File exists in - " + filePath2);
        }
        File destFile = new File(destinationPath);
        if (!destFile.getParentFile().exists()) {
            destFile.getParentFile().mkdirs();
        }
        if (!destFile.exists()) {
            try {
                destFile.createNewFile();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }

        String[] dataTypes = { "string", "treemap", "treemap" };

        GameStateDataFrame DF1 = new GameStateDataFrame(filePath1, dataTypes );
        GameStateDataFrame DF2 = new GameStateDataFrame(filePath2, dataTypes );
        GameStateDataFrame mergedDF = GameStateDataFrame.merge(DF1, DF2);

        mergedDF.to_csv_overwrite(destinationPath);

    }

    
    
    public static void removeIllegalGames(String gamesDir, String saveDir) {
        File gamesFile = new File(gamesDir);
        int r = 0;
        int i = 0;

        for (File file : gamesFile.listFiles()) {
            if (file.isDirectory()) {
                continue;
            }

            DataFrame gamesDF = new DataFrame(file.getAbsolutePath(), new String[] { "string", "string", "int", "int", "string", "string", "string", "int", "string" });
            
            i++;
            System.out.println(i +". Processing:...  " + file.getName());
            for (RowWithIndex rowAndIndex : gamesDF) {
                
                String moves = (String) rowAndIndex.row.column("moves");
                ChessSimulator states = new ChessSimulator(moves);
                try {
                    for (ChessSimulator state : states) {
                    }
                } catch (Exception e) {
                    r++;
                    gamesDF.removeRow(rowAndIndex.index);
                    gamesDF.decrementItrationIndex();
                }
            }
            gamesDF.to_csv_overwrite(saveDir + "/" + file.getName());
        }
        System.out.println("removed: " + r);
    }
    
    
    static String saveLocation(String root, String hashHex) {
        root += "\\" + hashHex.substring(0, 4) + ".csv";
        File file = new File(root);
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        return root;
    }
}

