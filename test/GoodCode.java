package test;

import java.util.*;

public class GoodCode {

    public static int getMaxLength(List<Integer> nums) {
        if (nums == null || nums.size() == 0) return 0;

        int maxCount = 1;
        int currentCount = 1;

        for (int i = 1; i < nums.size(); i++) {
            if (nums.get(i).equals(nums.get(i - 1))) {
                currentCount++;
            } else {
                maxCount = Math.max(maxCount, currentCount);
                currentCount = 1;
            }
        }
        return Math.max(maxCount, currentCount);
    }
}
