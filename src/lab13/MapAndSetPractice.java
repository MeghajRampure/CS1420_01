package lab13;

import java.util.*;

public class MapAndSetPractice {
    public static List<List<String>> groupAnagrams(String[] words) {
        HashMap<String, ArrayList<String>> map = new HashMap<>();
        for(String word : words){
            char[] letters = word.toCharArray();
            Arrays.sort(letters);
            String sortedWord = new String(letters);
            if(map.containsKey(sortedWord)){
                map.get(sortedWord).add(word);
            } else {
                ArrayList<String> group = new ArrayList<>();
                group.add(word);
                map.put(sortedWord, group);
            }
        }
        return new ArrayList<>(map.values());
    }

    public static Set<Integer> union(Set<Integer> set1, Set<Integer> set2) {
        Set<Integer> unionSet = new TreeSet<>(set1);
        unionSet.addAll(set2);
        return unionSet;
    }
}
