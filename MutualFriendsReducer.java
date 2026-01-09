import java.io.IOException;
import java.util.*;

import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Reducer;

public class MutualFriendsReducer extends Reducer<Text, Text, Text, Text> {
    
    @Override
    public void reduce(Text key, Iterable<Text> values, Context context) 
            throws IOException, InterruptedException {
        
        Map<String, Set<String>> personFriendsMap = new HashMap<>();
        
        // Collect friends lists for each person in the pair
        for (Text value : values) {
            String[] parts = value.toString().split(":", 2);
            if (parts.length == 2) {
                String person = parts[0];
                String[] friends = parts[1].split(",");
                
                Set<String> friendSet = new LinkedHashSet<>();
                for (String friend : friends) {
                    friendSet.add(friend.trim());
                }
                personFriendsMap.put(person, friendSet);
            }
        }
        
        // Find mutual friends by intersection
        if (personFriendsMap.size() == 2) {
            List<Set<String>> friendLists = new ArrayList<>(personFriendsMap.values());
            Set<String> mutualFriends = new LinkedHashSet<>(friendLists.get(0));
            mutualFriends.retainAll(friendLists.get(1));
            
            // Remove the pair members themselves from mutual friends
            String[] keyPair = key.toString().split(",");
            mutualFriends.remove(keyPair[0]);
            mutualFriends.remove(keyPair[1]);
            
            if (!mutualFriends.isEmpty()) {
                StringBuilder result = new StringBuilder();
                for (String friend : mutualFriends) {
                    if (result.length() > 0) {
                        result.append(",");
                    }
                    result.append(friend);
                }
                context.write(key, new Text(result.toString()));
            }
        }
    }
}
