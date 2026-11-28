package com.kv.lcoptimized;

public class LC0033_SearchRotatedSortedArray_Kv {

    public static void main(String[] args) {
        int[] nums = {4,5,8,9,0,1,2,3};
        int target = 0;
        System.out.println(search(nums, target));
    }

    private static int search(int[] nums, int target) {

        int n = nums.length;
        int left = 0, right = n-1;

        while(left <= right) {
            int mid = (left + right) /2;
            if(nums[mid] > nums[n-1]) {
                left = mid + 1;

            } else {
                right = mid - 1;
            }
        }

        int answer = binarySearch(nums, 0, left-1, target);
        if(answer != -1) {
            return answer;
        }
        return binarySearch(nums, left, n-1, target);
        
    }

    private static int binarySearch(int[] nums, int left, int right, int target) {
        
        while(left <= right) {
            int mid = left + (right-left) / 2;
            if(nums[mid] == target) {
                return mid;
            } else if(nums[mid] > target) {
                right = mid-1;
            } else {
                left = mid + 1;
            }

        }

        return -1;
    }

    public static int search2(int[] nums, int target) {
        int n = nums.length;
        int left = 0, right = n-1;

        while (left <= right) {

            int mid = left + (right - left) / 2;
            if(nums[mid] == target) {
                return mid;
            } else if (nums[mid] >= nums[left]) {
                if(target >= nums[left] && target < nums[mid]) {
                    right = mid - 1;
                } else {
                    left = mid + 1;
                }
            } else {
                if(target > nums[mid] && target <= nums[right]) {
                    left = mid + 1;
                } else {
                    right = mid - 1;
                }
            }

        }

        return  -1;
    }


    
}
