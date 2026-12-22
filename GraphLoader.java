import java.io.IOException;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;

public class GraphLoader{

    // reads a zone file and returns the graph
    public static Graph load(Path file) throws IOException{
        // read lines with Files.readAllLines
        List<String> lines = Files.readAllLines(file);
        Graph graph = new Graph();

        for (int i = 0; i < lines.size(); i++){
            String line = lines.get(i);
            int lineNum = i + 1;

            // skip blank lines
            if (line.isBlank()){
                continue;
            }

            // trim the spaces around each part of a line
            // and don't include commas
            String[] parts = line.split(",", -1);
            for (int j = 0; j < parts.length; j++){
                parts[j] = parts[j].trim();
            }

            // now we gotta make sure there's 3 parts in every line
            // and the zone names can't be empty
            if (parts.length != 3 || parts[0].isEmpty() || parts[1].isEmpty()){
                throw new IllegalArgumentException("Line " + lineNum);
            }

            // the third part in each line has to be a whole number
            int miles;
            try{
                miles = Integer.parseInt(parts[2]);
            }
            catch (NumberFormatException e){
                throw new IllegalArgumentException("Line " + lineNum);
            }

            // add the conncection to the graph
            graph.addEdge(parts[0], parts[1], miles);
        }
        return graph;
    }
}