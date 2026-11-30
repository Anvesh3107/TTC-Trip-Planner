import java.util.Comparator;

public final class Sorter {

    private Sorter() {
    }

    public static <T extends Comparable<? super T>> void mergeSort(T[] array) {
        mergeSort(array, Comparator.naturalOrder());
    }

    public static <T> void mergeSort(T[] array, Comparator<? super T> comparator) {
        if (array.length < 2) {
            return;
        }
        T[] temp = array.clone();
        mergeSortRange(array, temp, 0, array.length - 1, comparator);
    }

    private static <T> void mergeSortRange(T[] array, T[] temp, int low, int high, Comparator<? super T> comparator) {
        if (low >= high) {
            return;
        }
        int middle = (low + high) / 2;
        mergeSortRange(array, temp, low, middle, comparator);
        mergeSortRange(array, temp, middle + 1, high, comparator);
        merge(array, temp, low, middle, high, comparator);
    }

    private static <T> void merge(T[] array, T[] temp, int low, int middle, int high, Comparator<? super T> comparator) {
        for (int i = low; i <= high; i++) {
            temp[i] = array[i];
        }
        int left = low;
        int right = middle + 1;
        int index = low;
        while (left <= middle && right <= high) {
            if (comparator.compare(temp[left], temp[right]) <= 0) {
                array[index++] = temp[left++];
            } else {
                array[index++] = temp[right++];
            }
        }
        while (left <= middle) {
            array[index++] = temp[left++];
        }
        while (right <= high) {
            array[index++] = temp[right++];
        }
    }

    public static <T> void quickSort(T[] array, Comparator<? super T> comparator) {
        quickSortRange(array, 0, array.length - 1, comparator);
    }

    private static <T> void quickSortRange(T[] array, int low, int high, Comparator<? super T> comparator) {
        if (low >= high) {
            return;
        }
        int pivotIndex = partition(array, low, high, comparator);
        quickSortRange(array, low, pivotIndex - 1, comparator);
        quickSortRange(array, pivotIndex + 1, high, comparator);
    }

    private static <T> int partition(T[] array, int low, int high, Comparator<? super T> comparator) {
        int middle = (low + high) / 2;
        swap(array, middle, high);
        T pivot = array[high];
        int smaller = low - 1;
        for (int i = low; i < high; i++) {
            if (comparator.compare(array[i], pivot) <= 0) {
                smaller++;
                swap(array, smaller, i);
            }
        }
        swap(array, smaller + 1, high);
        return smaller + 1;
    }

    private static <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}
