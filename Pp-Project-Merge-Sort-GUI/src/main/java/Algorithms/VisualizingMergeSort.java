package Algorithms;

import java.util.ArrayList;
import java.util.List;

public class VisualizingMergeSort extends SequentialMergeSort {

    private final List<SortStep> steps = new ArrayList<>();

    private int comparisonCount = 0;

    public List<SortStep> getSteps() {
        return steps;
    }

    public int getComparisonCount() {
        return comparisonCount;
    }

    @Override
    public void sort(int[] array) {

        steps.clear();
        comparisonCount = 0;

        super.sort(array);
    }

    @Override
    protected void onSplit(int[] array, int left, int mid, int right) {

        steps.add(new SortStep(
                array.clone(),
                left,
                mid,
                right,
                "SPLIT",
                comparisonCount
        ));
    }

    @Override
    protected void onComparison() {
        comparisonCount++;
    }

    @Override
    protected void onWrite(
            int[] array, int left, int mid, int right, int k
    ) {

        steps.add(new SortStep(
                array.clone(),
                left,
                mid,
                right,
                "MERGE",
                comparisonCount
        ));
    }

    @Override
    protected void onMerged(int[] array, int left, int mid, int right) {

        steps.add(new SortStep(
                array.clone(),
                left,
                mid,
                right,
                "SORTED",
                comparisonCount
        ));
    }

    public static class SortStep {

        private final int[] array;
        private final int left;
        private final int mid;
        private final int right;
        private final String type;
        private final int comparisonCount;

        public SortStep(
                int[] array,
                int left,
                int mid,
                int right,
                String type,
                int comparisonCount
        ) {
            this.array = array;
            this.left = left;
            this.mid = mid;
            this.right = right;
            this.type = type;
            this.comparisonCount = comparisonCount;
        }

        public int[] getArray() {
            return array;
        }

        public int getLeft() {
            return left;
        }

        public int getMid() {
            return mid;
        }

        public int getRight() {
            return right;
        }

        public String getType() {
            return type;
        }

        public int getComparisonCount() {
            return comparisonCount;
        }
    }
}