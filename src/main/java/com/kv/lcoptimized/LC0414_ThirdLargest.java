package com.kv.lcoptimized;

import java.util.Arrays;

public class LC0414_ThirdLargest {

  static int thirdLargest(int[] arr) {
    int n = arr.length;

    // If the array has less than 3 elements, return -1
    if (n < 3) {
      return -1;
    }

    // Sort the array
    Arrays.sort(arr);

    // Return the third largest element
    return arr[n - 3];
  }

  static int thirdLargest3Pass(int[] arr) {
    int n = arr.length;

    // If the array has less than 3 elements, return -1
    if (n < 3) {
      return -1;
    }

    // Pass 1: Find the first maximum element and remember its index
    int first = -1;
    int first_idx = -1;
    for (int i = 0; i < n; i++) {
      if (arr[i] > first) {
        first = arr[i];
        first_idx = i;
      }
    }

    // Pass 2: Find the second max element by skipping the EXACT index of the first
    int second = -1;
    int second_idx = -1;
    for (int i = 0; i < n; i++) {
      if (i == first_idx) continue;

      if (arr[i] > second) {
        second = arr[i];
        second_idx = i;
      }
    }

    // Pass 3: Find the third largest element by skipping the indices of first and second
    int third = -1;
    for (int i = 0; i < n; i++) {
      if (i == first_idx || i == second_idx) continue;

      if (arr[i] > third) {
        third = arr[i];
      }
    }

    // Return the third largest element
    return third;
  }

  static int thirdLargestSinglePass(int[] arr) {
    int n = arr.length;

    int first = Integer.MIN_VALUE, second = Integer.MIN_VALUE,
            third = Integer.MIN_VALUE;

    // If length of array is less than 3, return -1
    if( n < 3 ) {
      return -1;
    }

    for (int i = 0; i < n; i++) {

      // If arr[i] is greater than first,
      // set third to second, second to
      // first and first to arr[i].
      if (arr[i] > first) {
        third = second;
        second = first;
        first = arr[i];
      }

      // If arr[i] is greater than second,
      // set third to second and second
      // to arr[i].
      else if (arr[i] > second) {
        third = second;
        second = arr[i];
      }

      // If arr[i] is greater than third,
      // set third to arr[i].
      else if (arr[i] > third) {
        third = arr[i];
      }
    }

    // Return the third largest element
    return third;
  }

  public static void main(String[] args) {
    int[] arr = {2, 4, 1, 3, 5};
    System.out.println(thirdLargest(arr));
  }
}
