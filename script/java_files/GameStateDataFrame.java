import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class GameStateDataFrame extends DataFrame {
    
    public GameStateDataFrame(GameState gameState) {
        super(gameState);
    }
    public GameStateDataFrame(Row row) {
        super(row);
    }
    public GameStateDataFrame(String path, String[] dataTypes) {
        super(path, dataTypes);
    }
    public GameStateDataFrame(String[] headings, String[] dataTypes) {
        super(headings, dataTypes);
    }
    
    public CustomTreeMap incrementKeyCount(int key, CustomTreeMap map) {
        map.put(key, map.getOrDefault(key, 0) + 1);
        return map;
    }

    public void to_csv_overwrite(String path, int beginIndex, int endIndex) {
        try {
            File file = new File(path);
            File parentDir = file.getParentFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }
            StringBuilder sb = new StringBuilder();
            for (Column column : columns) {
                sb.append(column.heading + ",");
            }
            sb.setLength(sb.length()-1);
            sb.append("\n");
            
            for (int i = beginIndex; i < endIndex; i++) {
                
                for (Column column : columns) {
                    
                    if (column.dataType.equals("[[I") || column.dataType.equals("int[][]")) {

                        sb.append(("["));
                        int[][] array = (int[][]) column.dataRows.get(i);
                        
                        for (int[] row : array) {
                            sb.append("[");
                            for (int val : row) {
                                sb.append(val + " ");
                            }
                            sb.append("]");
                        }
                        sb.append("],");

                    } else {
                        sb.append(column.dataRows.get(i).toString() + ",");
                    }
                }
                sb.setLength(sb.length()-1);
                sb.append("\n");
            }
            BufferedWriter writer = new BufferedWriter(new FileWriter(path));
            writer.write(sb.toString());
            writer.close();

        } catch (IOException e) {
            System.err.println("Error writing to file: "  + e.getMessage());
        }
    }

    public void to_csv_append(String path, int beginIndex, int endIndex) {
        try {
            File file = new File(path);
            
            if (!file.exists()) {
                System.out.println("file created");
                file.createNewFile();
                to_csv_overwrite(path, beginIndex, endIndex);
                return;
            }
            
            BufferedReader reader = new BufferedReader(new FileReader(path));
            String existingLine = reader.readLine();
            
            if (existingLine == null) {
                reader.close();
                to_csv_overwrite(path, beginIndex, endIndex);
                return;
            }
            
            String[] headings = existingLine.split(",");
            if (columns.size() != headings.length) {
                reader.close();
                throw new IllegalArgumentException("DataFrames have different number of columns");
            }
    
            for (int i = 0; i < columns.size(); i++) {
                if (!columns.get(i).heading.equals(headings[i])) {
                    reader.close();
                    throw new IllegalArgumentException("DataFrames have different headings at column " + i);
                }
            }
            reader.close();

            GameStateDataFrame csvDataFrame = new GameStateDataFrame(path, new String[] { "string", "treemap", "treemap" });

            while (beginIndex < endIndex) {
                int index = Collections.binarySearch(
                    (List<String>) (List<?>) csvDataFrame.column("stateHashHex").dataRows, 
                    this.column("stateHashHex").dataRows.get(beginIndex).toString(), 
                    new HexStringComparator()
                );

                if (index < 0) {
                    index = -(index + 1); // Get the insertion point
                    csvDataFrame.addRow(index, this.row(beginIndex));
                } else {
                    csvDataFrame.updateTreeMap(index, this.row(beginIndex));
                }
                beginIndex++;
            }

            csvDataFrame.to_csv_overwrite(path);

        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error writing to file: " + path + " - " + e.getMessage());
        }
    }
    
    int beginIndex = -1;
    int endIndex = 0;
    public synchronized int[] getNextInterval(){
        if (endIndex >= this.length() || this.length() == 0) {
            return null;
        } else {
            beginIndex = endIndex;
            String hash = this.column("stateHashHex").dataRows.get(beginIndex).toString().substring(0, 4);

            while (++endIndex < this.length() && hash.equals(this.column("stateHashHex").dataRows.get(endIndex).toString().substring(0, 4))) {
                //
            }
        }
        return new int[] {beginIndex, endIndex};
    }
    
    public synchronized ArrayList<int[]> getIntervalArray(){
        ArrayList<int[]> list = new ArrayList<>();
        int[] indexes ;

        while ((indexes = this.getNextInterval()) != null) {
            list.add(indexes);
        }
        return list;
    }

    public void clear(){
        super.clear();
        beginIndex = -1;
        endIndex = 0;
    }
    
    public void updateTreeMap(int index, GameState gameState){
        CustomTreeMap movesMap = (CustomTreeMap) this.column("movesMap").dataRows.get(index);
    
        movesMap.merge(gameState.movesMap);
        
        CustomTreeMap promotionsMap = (CustomTreeMap) this.column("promotionsMap").dataRows.get(index);
        
        promotionsMap.merge(gameState.promotionsMap);
        
    }

    public void updateTreeMap(int index, Row row){
        CustomTreeMap movesMap = (CustomTreeMap) this.column("movesMap").dataRows.get(index);
    
        movesMap.merge((CustomTreeMap) row.column("movesMap"));
        
        CustomTreeMap promotionsMap = (CustomTreeMap) this.column("promotionsMap").dataRows.get(index);
        
        promotionsMap.merge((CustomTreeMap) row.column("promotionsMap"));
        
    }

    public static GameStateDataFrame merge(GameStateDataFrame DF1, GameStateDataFrame DF2) throws IllegalArgumentException{
        if (DF1.columns.size() != DF2.columns.size()) {
            throw new IllegalArgumentException("Different number of colums can not be merged");
        }
        String[] headings  = new String[DF1.columns.size()];
        String[] dataTypes = new String[DF1.columns.size()];
        for (int i = 0; i < DF1.columns.size(); i++) {
            if (!DF1.columns.get(i).heading.equals(DF2.columns.get(i).heading)) {
                throw new IllegalArgumentException("Heading mismatch at column index " + i);
            }
            if (!DF1.columns.get(i).dataType.equals(DF2.columns.get(i).dataType)) {
                throw new IllegalArgumentException("Datatype mismatch at column index " + i);
            }
            headings[i] = DF1.columns.get(i).heading;
            dataTypes[i] = DF1.columns.get(i).dataType;
        }
        GameStateDataFrame DF = new GameStateDataFrame(headings, dataTypes);
        int index = 0;
        while (index < DF1.length() && index < DF2.length()) {
            int i = Collections.binarySearch(
                (List<String>) (List<?>) DF.column("stateHashHex").dataRows, 
                DF1.column("stateHashHex").dataRows.get(index).toString(), 
                new HexStringComparator()
            );
            if (i < 0) {
                i = -(i + 1); // Get the insertion point
                DF.addRow(i, DF1.row(index));
            } else {
                DF.updateTreeMap(i, DF1.row(index));
            }
            
            i = Collections.binarySearch(
                (List<String>) (List<?>) DF.column("stateHashHex").dataRows, 
                DF2.column("stateHashHex").dataRows.get(index).toString(), 
                new HexStringComparator()
            );
            if (i < 0) {
                i = -(i + 1); // Get the insertion point
                DF.addRow(i, DF2.row(index));
            } else {
                DF.updateTreeMap(i, DF2.row(index));
            }
            index++;
        }
        while (index < DF1.length()) {
            int i = Collections.binarySearch(
                (List<String>) (List<?>) DF.column("stateHashHex").dataRows, 
                DF1.column("stateHashHex").dataRows.get(index).toString(), 
                new HexStringComparator()
            );
            if (i < 0) {
                i = -(i + 1); // Get the insertion point
                DF.addRow(i, DF1.row(index));
            } else {
                DF.updateTreeMap(i, DF1.row(index));
            }

            index++;
        }
        while ( index < DF2.length()) {
            int i = Collections.binarySearch(
                (List<String>) (List<?>) DF.column("stateHashHex").dataRows, 
                DF2.column("stateHashHex").dataRows.get(index).toString(), 
                new HexStringComparator()
            );
            if (i < 0) {
                i = -(i + 1); // Get the insertion point
                DF.addRow(i, DF2.row(index));
            } else {
                DF.updateTreeMap(i, DF2.row(index));
            }
            index++;
        }
        return DF;
    }
    
}

class HexStringComparator implements Comparator<String> {
    @Override
    public int compare(String hex1, String hex2) {
        if (hex1 == null && hex2 == null) {
            return 0; // Both are null, considered equal
        }
        if (hex1 == null) {
            return -1; // Null is less than any non-null value
        }
        if (hex2 == null) {
            return 1; // Any non-null value is greater than null
        }
        return hex1.compareTo(hex2); // Compare non-null strings lexicographically
    }
}