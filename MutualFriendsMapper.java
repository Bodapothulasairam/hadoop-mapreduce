import java.io.IOException;
import java.util.*;

import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Mapper;

public class MutualFriendsMapper extends Mapper<LongWritable, Text, Text, Text> {
    
    @Override
    public void map(LongWritable key, Text value, Context context) 
            throws IOException, InterruptedException {
        
        String line = value.toString();
        String[] parts = line.split("\t");
        
        if (parts.length != 2) {
            return;
        }
        
        String person = parts[0];
        String[] friends = parts[1].split(",");
        
        // Create sorted list of friends for intersection
        Set<String> friendSet = new LinkedHashSet<>();
        for (String friend : friends) {
            friendSet.add(friend.trim());
        }
        
        // Emit (person1, person2) -> friends list for each pair
        String[] friendArray = friendSet.toArray(new String[0]);
        for (int i = 0; i < friendArray.length; i++) {
            for (int j = i + 1; j < friendArray.length; j++) {
                String person1 = friendArray[i];
                String person2 = friendArray[j];
                
                // Emit in sorted order to ensure consistent key pairs
                String keyPair = person1.compareTo(person2) < 0 ? 
                    person1 + "," + person2 : person2 + "," + person1;
                
                // Emit the friends list for this person
                context.write(new Text(keyPair), new Text(person + ":" + parts[1]));
            }
        }
    }
}
