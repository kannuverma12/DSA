package com.kv.lcoptimized;

public class LC0560_SubarraySumEqualsK_Kv {

    public static void main(String... args) {

    }

    public static int subArraySum(int[] arr, int k) {

        int count = 0;
        for (int start=0; start<arr.length; start++) {

            for(int end = start +1; end <= arr.length; end++) {
                int sum = 0;

                for(int i = start; i<end; i++) {
                    sum += arr[i];

                }
                if(sum == k) {
                    count++;
                }

            }

        }
        return count;


    }

    public static int subArraySumCommulitive(int[] arr, int k) {
        int count = 0;
        int[] sum = new int[arr.length + 1];
        sum[0] = 0;
        for(int i=0; i <= arr.length; i++) {
            sum[i] = sum[i-1] + arr[i-1];
        }
        for(int start=0; start<arr.length; start++) {
            for(int end= start+1; end<=arr.length; end++) {
                if(sum[end] - sum[start] == k) {
                    count++;
                }
            }
        }
        return count;
    }


}