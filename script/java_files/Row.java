import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;

public class Row {
    public static void main(String[] args) {
        
    }
    
    ArrayList<String> headings = new ArrayList<String>();
    ArrayList<String> dataTypes = new ArrayList<String>();
    ArrayList<Object> dataPoints = new ArrayList<Object>();
    // Integer index = null;
    // ArrayList<String, String, Object> a = new ArrayList<>();
    Row(){}
    
    Row(String[] headings, String[] dataTypes, Object[] dataPoints){
        this.headings = new ArrayList<>(Arrays.asList(headings));
        this.dataTypes = new ArrayList<>(Arrays.asList(dataTypes));
        this.dataPoints = new ArrayList<>(Arrays.asList(dataPoints));
        // this.index= index;
    }

    Row(DataFrame dataFrame, int index) {
        for (Column column : dataFrame.columns) {
            headings.add(column.heading);
            dataTypes.add(column.dataType);
            dataPoints.add(column.dataRows.get(index));
        }
    } 

    Row(Object object) {
        for (Field field : object.getClass().getFields()) {
            headings.add(field.getName());
            dataTypes.add(field.getType().getSimpleName());
            try {
                dataPoints.add(field.get(object));
            } catch (IllegalArgumentException | IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }   

    public Object column(String heading){
        for (int i = 0; i < headings.size(); i++) {
            if (headings.get(i).equals(heading)) {
                return dataPoints.get(i);
            }
        }
        throw new IllegalArgumentException("Column not found");
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < dataPoints.size(); i++) {
            if (dataTypes.get(i).equals("[[I") || dataTypes.get(i).equals("int[][]")) {
                sb.append("[");
                for (int[] row :(int[][]) dataPoints.get(i)) {
                    sb.append("[");
                    for (int cell : row) {
                        sb.append(cell).append(' ');
                    }
                    sb.append("]");
                }
                sb.append("], ");
            } else {
                sb.append(dataPoints.get(i).toString()+ ", ");
            }
        }
        return sb.toString();
    }
}
