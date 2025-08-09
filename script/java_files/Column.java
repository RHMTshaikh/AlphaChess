import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Column {
    String heading;
    String dataType;
    List<Object> dataRows = new ArrayList<Object>();

    Column(){};

    Column(String heading) {
        this.heading = heading;
    }
    Column(String heading, String dataType, Object data) {
        this.heading = heading;
        this.dataType = dataType;
        this.dataRows = arrayListOfType(dataType);
        this.dataRows.add(data);
    }
    Column(String heading, String dataType) {
        this.heading = heading;
        this.dataType = dataType;
        this.dataRows = arrayListOfType(dataType);
    }
    Column(String heading, Object object) {
        this.heading = heading;
        this.dataType = object.getClass().getSimpleName();
        this.dataRows = arrayListOfType(object.getClass().getSimpleName());
        this.dataRows.add(object);
    }

    public void addData(Object data) {
        this.dataRows.add(data);
    }

    public void addData(int index, Object data) {
        this.dataRows.add(index, data);
    }

    static ArrayList arrayListOfType(String type) {
        switch (type.toLowerCase()) {
            case "int":
                return new ArrayList<Integer>();
            case "integer":
                return new ArrayList<Integer>();
            case "[[i":
                return new ArrayList<int[][]>();
            case "int[][]":
                return new ArrayList<int[][]>();
            case "float":
                return new ArrayList<Float>();
            case "string":
                return new ArrayList<String>();
            case "boolean":
                return new ArrayList<Boolean>();
            case "bool":
                return new ArrayList<Boolean>();
            case "treemap":
                return new ArrayList<CustomTreeMap>();
            case "customtreemap":
                return new ArrayList<CustomTreeMap>();
            default:
                throw new IllegalArgumentException("Invalid data type");
        }
    }


    public long calculateSize() {
        long size = 0;

        size += Agent.getObjectSize(this);

        size += Agent.getObjectSize(this.heading);
        size += Agent.getObjectSize(this.dataType);

        for (Object data : this.dataRows) {
            if (data instanceof TreeMap) {
                size += calculateTreeMapSize((TreeMap<?, ?>) data);
            } else if (data instanceof int[][]) {
                size += calculate2DArraySize((int[][]) data);
            } else {
                size += Agent.getObjectSize(data); // For other objects
            }
        }

        return size;
    }

    private long calculateTreeMapSize(TreeMap<?, ?> treeMap) {
        long size = Agent.getObjectSize(treeMap); // Shallow size of the TreeMap

        for (Map.Entry<?, ?> entry : treeMap.entrySet()) {
            size += Agent.getObjectSize(entry); // Shallow size of the entry
            size += Agent.getObjectSize(entry.getKey()); // Size of the key
            size += Agent.getObjectSize(entry.getValue()); // Size of the value
        }

        return size;
    }

    private long calculate2DArraySize(int[][] array) {
        long size = Agent.getObjectSize(array); // Shallow size of the outer array
    
        for (int[] innerArray : array) {
            size += Agent.getObjectSize(innerArray); // Shallow size of each inner array
        }
    
        return size;
    }
}
