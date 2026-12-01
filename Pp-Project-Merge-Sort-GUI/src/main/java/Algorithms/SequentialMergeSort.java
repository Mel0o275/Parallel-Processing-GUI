package Algorithms;

import Intrfaces.SortAlgorithm;

public class SequentialMergeSort implements SortAlgorithm {

    @Override
    public void sort(int[] array) {
        if (array == null || array.length <= 1) {
            return;
        }

        mergeSort(array, 0, array.length - 1);
    }

    // Optional hooks used by the visualizer.
    protected void onSplit(int[] array, int left, int mid, int right) {}

    protected void onComparison() {}

    protected void onWrite(
            int[] array, int left, int mid, int right, int k
    ) {}

    protected void onMerged(int[] array, int left, int mid, int right) {}

    protected void mergeSort(int[] array, int left, int right) {

        if (left == right) return;

        int mid = left + (right - left) / 2;

        onSplit(array, left, mid, right);

        mergeSort(array, left, mid);

        mergeSort(array, mid + 1, right);

        merge(array, left, mid, right);
    }

    protected void merge(int[] array, int left, int mid, int right) {

        int n1 = mid - left + 1;
        int n2 = right - mid;

        int[] leftArray = new int[n1];
        int[] rightArray = new int[n2];

        for (int i = 0; i < n1; i++) {
            leftArray[i] = array[left + i];
        }

        for (int j = 0; j < n2; j++) {
            rightArray[j] = array[mid + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < n1 && j < n2) {

            onComparison();

            if (leftArray[i] <= rightArray[j]) {
                array[k] = leftArray[i];
                i++;
            } else {
                array[k] = rightArray[j];
                j++;
            }

            onWrite(array, left, mid, right, k);
            k++;
        }

        while (i < n1) {
            array[k] = leftArray[i];
            i++;
            onWrite(array, left, mid, right, k);
            k++;
        }

        while (j < n2) {
            array[k] = rightArray[j];
            j++;
            onWrite(array, left, mid, right, k);
            k++;
        }

        onMerged(array, left, mid, right);
    }
}