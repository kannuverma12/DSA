package com.kv.lcoptimized;

public class SortArrayInWave {
    

    public static void main(String[] args) {
        int[] arr = {1,2,4,5,6,7};
        sortInWave(arr);  
        
        for(int n : arr) {
            System.out.print(n);
        }
    }

    private static void sortInWave(int[] arr) {
        int n = arr.length;
        for (int i=0; i<n-1; i += 2){
        
            System.out.println(i);
            int temp = arr[i];
            arr[i] = arr[i+1];
            arr[i+1] = temp;
        }
    
    }


}
