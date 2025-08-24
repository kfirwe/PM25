package test;

import java.util.concurrent.RecursiveTask;

public class Q2 extends RecursiveTask<Integer> {
    private static final long serialVersionUID = 1L;
    private final int[] data;
    private final int lo, hi; // inclusive-exclusive

    public Q2(int[] data){
        this(data, 0, data.length);
    }

    private Q2(int[] data, int lo, int hi){
        this.data = data;
        this.lo = lo;
        this.hi = hi;
    }

    @Override
    protected Integer compute(){
        int len = hi - lo;
        if(len == 1){
            return data[lo] % 2 != 0 ? 1 : 0;
        }
        int mid = lo + (len / 2);
        // Fork the right half as a new task, compute left locally
        Q2 right = new Q2(data, mid, hi);
        right.fork();
        Q2 left = new Q2(data, lo, mid);
        int leftOdd = left.compute();
        int rightOdd = right.join();
        return leftOdd + rightOdd;
    }
}
