package com.kv.lcoptimized;

public class LC0011_ContainerWithMostWater {

    public static void main(String[] args) {
        
    }

    public static int conatinerWithMostWater(int[] height) {

        int maxArea = 0; 
        for(int left=0; left< height.length; left++) {
            for (int right = left + 1; right < height.length; right++) {
                int width = right - left;
                maxArea = Math.max(
                    maxArea, 
                    Math.min(height[left], height[right]) * width
                );
            }
        }
        return maxArea;

    }

    public static  int maxAreaTwoPointers(int[] height) {
        int maxArea = 0;
        int left = 0, right = height.length - 1;
        while(left < right) {
            int width = right - left;
            maxArea = Math.max(
                maxArea,
                Math.min(height[left], height[right]) * width
            );

            if(height[left] < height[right]) {
                left++;
            } else {
                right++;
            }
        }
        return maxArea;
    }
    
}
