package algo;

import model.Parcel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ParcelSorter {

    // Merge Sort - O(n log n) time complexity
    public static List<Parcel> mergeSort(List<Parcel> items, Comparator<Parcel> comparator) {
        if (items == null || items.size() <= 1) {
            return items == null ? new ArrayList<>() : new ArrayList<>(items);
        }
        int mid = items.size() / 2;
        List<Parcel> left = mergeSort(items.subList(0, mid), comparator);
        List<Parcel> right = mergeSort(items.subList(mid, items.size()), comparator);
        return merge(left, right, comparator);
    }

    private static List<Parcel> merge(List<Parcel> left, List<Parcel> right, Comparator<Parcel> comparator) {
        List<Parcel> result = new ArrayList<>(left.size() + right.size());
        int i = 0, j = 0;
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) result.add(left.get(i++));
        while (j < right.size()) result.add(right.get(j++));
        return result;
    }

    // Insertion Sort - useful for nearly sorted lists, O(n^2) worst case
    public static List<Parcel> insertionSort(List<Parcel> items, Comparator<Parcel> comparator) {
        List<Parcel> list = new ArrayList<>(items);
        for (int i = 1; i < list.size(); i++) {
            Parcel key = list.get(i);
            int j = i - 1;
            while (j >= 0 && comparator.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
        return list;
    }
}