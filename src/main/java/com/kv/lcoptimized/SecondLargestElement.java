package com.kv.lcoptimized;

import java.util.Arrays;

public class SecondLargestElement {

  public static void main(String[] args) {

    int[] nums = {1,4, 9, 14, 19, 20, 43, 35};

    System.out.println(findSecondLargest(nums));

    System.out.println(findSecondLargestTwoPass(nums));
    System.out.println(findSecondLargestSinglePass(nums));
  }

  private static int findSecondLargestSinglePass(int[] nums) {
    int largest = -1, secondLargest = -1;

    for(int i=0; i < nums.length; i++) {
      if(nums[i] > largest) {
        secondLargest = largest;
        largest = nums[i];
      }
      else if (nums[i] < largest && nums[i] > secondLargest) {
        secondLargest = nums[i];
      }
    }
    return secondLargest;

  }

  private static int findSecondLargestTwoPass(int[] nums) {
    int max = Integer.MIN_VALUE;
    int largest = -1;
    int secondLargest = -1;
    for (int i=0; i< nums.length; i++) {
      if(nums[i] > largest)
          largest = nums[i];
    }

    for(int i=0; i<nums.length;i++){
      if (nums[i] > secondLargest && nums[i] != largest)
        secondLargest = nums[i];
    }
    return secondLargest;
  }




  private static int findSecondLargest(int[] nums) {

    Arrays.sort(nums);

    for(int i = nums.length-2; i>0; i--) {
      if(nums[i] != nums[i-1]) {
        return nums[i];
      }
    }
    return -1;
  }


}
