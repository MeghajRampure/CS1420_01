package lab13;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

import org.junit.jupiter.api.Test;

/** 
 * This class contains one test for each method written in Lab 13.  
 * Students should add two more tests for each method.
 * 
 * @author CS 1420 course staff and Meghaj Rampure
 * @version November 24, 2026
 */
public class MapAndSetPracticeTest {
	@Test
	public void testGroupAnagramsNormalCase() {		
		String[] words = { "are", "bat", "ear", "code", "tab", "era" };
		List<List<String>> actual = MapAndSetPractice.groupAnagrams(words);
		
		assertEquals(3, actual.size(), "There should be three groups of anagrams.");
		
		// sort the list of groups by size (more on Comparator next week)
		actual.sort((list1, list2) -> list1.size() - list2.size());
		
		assertEquals(1, actual.get(0).size(), "There should be a group of only \"code\".");
		assertEquals("code", actual.get(0).get(0), "There should be a group of only \"code\".");
		
		assertEquals(2, actual.get(1).size(), "There should be a group of only \"bat\" and \"tab\".");
		actual.get(1).sort(null);  // sorts group lexicographically
		assertEquals("bat", actual.get(1).get(0), "There should be a group of only \"bat\" and \"tab\".");
		assertEquals("tab", actual.get(1).get(1), "There should be a group of only \"bat\" and \"tab\".");

		assertEquals(3, actual.get(2).size(), "There should be a group of only \"are\", \"ear\", and \"era\".");
		actual.get(2).sort(null);  // sorts group lexicographically
		assertEquals("are", actual.get(2).get(0), "There should be a group of only \"are\", \"ear\", and \"era\".");
		assertEquals("ear", actual.get(2).get(1), "There should be a group of only \"are\", \"ear\", and \"era\".");
		assertEquals("era", actual.get(2).get(2), "There should be a group of only \"are\", \"ear\", and \"era\".");
	}

	@Test
	public void testGroupAnagramsSecondNormalCase() {
		String[] words = { "eat", "tea", "tan", "ate", "nat", "bat" };
		List<List<String>> actual = MapAndSetPractice.groupAnagrams(words);

		assertEquals(3, actual.size(), "There should be three groups of anagrams.");

		// Sort the list of groups by size so the order is predictable
		actual.sort((list1, list2) -> list1.size() - list2.size());

		// Group of size 1: ["bat"]
		assertEquals(1, actual.get(0).size());
		assertEquals("bat", actual.get(0).get(0));

		// Group of size 2: ["nat", "tan"]
		assertEquals(2, actual.get(1).size());
		actual.get(1).sort(null);
		assertEquals("nat", actual.get(1).get(0));
		assertEquals("tan", actual.get(1).get(1));

		// Group of size 3: ["ate", "eat", "tea"]
		assertEquals(3, actual.get(2).size());
		actual.get(2).sort(null);
		assertEquals("ate", actual.get(2).get(0));
		assertEquals("eat", actual.get(2).get(1));
		assertEquals("tea", actual.get(2).get(2));
	}

	@Test
	public void testGroupAnagramsEmptyEdgeCase() {
		String[] words = {};
		List<List<String>> actual = MapAndSetPractice.groupAnagrams(words);

		assertEquals(0, actual.size(), "An empty input array should return an empty list.");
	}

	@Test
	public void testUnionNormalCase() {		
		Set<Integer> set1 = Set.of(4, 8, 15, 16, 23, 42);
		Set<Integer> set2 = Set.of(16, 12, 8, 4, 0, -4);
		Set<Integer> actual = MapAndSetPractice.union(set1, set2);
		
		assertEquals(9, actual.size(), "There should be nine elements in the union set.");
		
		assertTrue(actual.contains(-4), "The union set should contain -4.");
		assertTrue(actual.contains(0), "The union set should contain 0.");
		assertTrue(actual.contains(4), "The union set should contain 4.");
		assertTrue(actual.contains(8), "The union set should contain 8.");
		assertTrue(actual.contains(12), "The union set should contain 12.");
		assertTrue(actual.contains(15), "The union set should contain 15.");
		assertTrue(actual.contains(16), "The union set should contain 16.");
		assertTrue(actual.contains(23), "The union set should contain 23.");
		assertTrue(actual.contains(42), "The union set should contain 42.");
	}



	@Test
	public void testGroupAnagramsNormal() {
		String[] words = {"eat", "tea", "tan", "ate", "nat", "bat"};
		List<List<String>> result = MapAndSetPractice.groupAnagrams(words);
		assertEquals(3, result.size());
		assertTrue(result.contains(Arrays.asList("eat", "tea", "ate")));
		assertTrue(result.contains(Arrays.asList("tan", "nat")));
		assertTrue(result.contains(Collections.singletonList("bat")));
	}

	@Test
	public void testUnionNormal() {
		Set<Integer> set1 = new HashSet<>(Arrays.asList(1, 2, 3));
		Set<Integer> set2 = new HashSet<>(Arrays.asList(3, 4, 5));

		Set<Integer> expected = new HashSet<>(Arrays.asList(1, 2, 3, 4, 5));
		Set<Integer> actual = MapAndSetPractice.union(set1, set2);

		assertEquals(expected, actual);
	}

	@Test
	public void testUnionOneEmptySet() {
		Set<Integer> set1 = new HashSet<>(Arrays.asList(10, 20, 30));
		Set<Integer> emptySet = new HashSet<>();

		Set<Integer> expected = new HashSet<>(Arrays.asList(10, 20, 30));
		Set<Integer> actual = MapAndSetPractice.union(set1, emptySet);

		assertEquals(expected, actual);
	}
}