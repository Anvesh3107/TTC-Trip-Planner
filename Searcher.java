import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

public final class Searcher {

    private Searcher() {
    }

    public static <T> int binarySearch(T[] sortedArray, T key, Comparator<? super T> comparator) {
        int low = 0;
        int high = sortedArray.length - 1;
        while (low <= high) {
            int middle = (low + high) / 2;
            int result = comparator.compare(sortedArray[middle], key);
            if (result == 0) {
                return middle;
            }
            if (result < 0) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return -1;
    }

    public static <T> List<T> linearSearch(Iterable<T> items, Predicate<? super T> condition) {
        List<T> matches = new ArrayList<>();
        for (T item : items) {
            if (condition.test(item)) {
                matches.add(item);
            }
        }
        return matches;
    }
}
