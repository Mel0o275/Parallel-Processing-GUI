package Algorithms;

import java.util.Comparator;

public class GenericMergeSort {

    public static <T> void sort(T[] array, Comparator<? super T> comparator) {

        if (array == null || array.length <= 1) {
            return;
        }

        mergeSort(array, 0, array.length - 1, comparator);
    }

    private static <T> void mergeSort(
            T[] array,
            int left,
            int right,
            Comparator<? super T> comparator) {

        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        mergeSort(array, left, middle, comparator);
        mergeSort(array, middle + 1, right, comparator);

        merge(array, left, middle, right, comparator);
    }

    private static <T> void merge(
            T[] array,
            int left,
            int middle,
            int right,
            Comparator<? super T> comparator) {

        int leftSize = middle - left + 1;
        int rightSize = right - middle;

        Object[] leftArray = new Object[leftSize];
        Object[] rightArray = new Object[rightSize];

        for (int i = 0; i < leftSize; i++) {
            leftArray[i] = array[left + i];
        }

        for (int j = 0; j < rightSize; j++) {
            rightArray[j] = array[middle + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftSize && j < rightSize) {

            @SuppressWarnings("unchecked")
            T leftValue = (T) leftArray[i];

            @SuppressWarnings("unchecked")
            T rightValue = (T) rightArray[j];

            if (comparator.compare(leftValue, rightValue) <= 0) {
                array[k] = leftValue;
                i++;
            } else {
                array[k] = rightValue;
                j++;
            }

            k++;
        }

        while (i < leftSize) {
            @SuppressWarnings("unchecked")
            T value = (T) leftArray[i];

            array[k++] = value;
            i++;
        }

        while (j < rightSize) {
            @SuppressWarnings("unchecked")
            T value = (T) rightArray[j];

            array[k++] = value;
            j++;
        }
    }
}