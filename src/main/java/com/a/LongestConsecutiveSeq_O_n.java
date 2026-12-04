package com.a;

import java.util.HashSet;
import java.util.Set;

class LongestConsecutiveSeq_O_n {
    public int longestConsecutive(int[] nums) {
        Set<Integer> numSet = new HashSet<>();
        for (int num : nums) {
            numSet.add(num);
        }

        int longestStreak = 0;

        for (int num : numSet) {
            // Check if 'num' is the start of a sequence
            if (!numSet.contains(num - 1)) {
                // No set deletions, ! here skips the numbers that are not the start of a sequence
                int currentNum = num;
                int currentStreak = 1;
                // Track the sequence forward
                while (numSet.contains(currentNum + 1)) {
                    currentNum += 1;
                    currentStreak += 1;
                }
                longestStreak = Math.max(longestStreak, currentStreak);
            }
        }
        return longestStreak;
    }

    static void main() {
        LongestConsecutiveSeq_O_n sol = new LongestConsecutiveSeq_O_n();
        int[] nums1 = {100, 4, 200, 1, 3, 2};
        System.out.println(sol.longestConsecutive(nums1)); // Output: 4

        int[] nums2 = {0, 3, 7, 2, 5, 8, 4, 6, 0, 1};
        System.out.println(sol.longestConsecutive(nums2)); // Output: 9

        int[] nums3 = {1, 0, 1, 2};
        System.out.println(sol.longestConsecutive(nums3)); // Output: 3
    }
}
       /*
       Cognizant Walmart Interview 11-03 - But my soltion below is N-square actually as per Gemini.

        Given an unsorted array of integers nums, return the length of the longest consecutive elements sequence.
You must write an algorithm that runs in O(n) time.
Example 1:
Input: nums = [100,4,200,1,3,2]

100 1
4 1
200 1 - no key for 199 so just put 1
1 1
3 1
2 1 -> 2 2 (key exists for 1) -> 3 3 (key 4 exists) -> 4 4
Output 4

Output: 4
Explanation: The longest consecutive elements sequence is [1, 2, 3, 4]. Therefore its length is 4.

Example 2:
Input: nums = [0,3,7,2,5,8,4,6,0,1]
Output: 9
0 1 - np key for -1
3 1
7 1 - no key for 6 or 5 (+1 and -1 key checks)
2 1 -> 3 2
5 1
8 1 > 8 2 as key exists for 7
4 1 > 4 3 (as value for key 3 is 2)
6 1 > 6 2
0 1 - no change
1 1 > keys exists for 2 3 4 5 6 7 > final 8 9 - output is 9


Example 3:
Input: nums = [1,0,1,2]
Output: 3
         */

