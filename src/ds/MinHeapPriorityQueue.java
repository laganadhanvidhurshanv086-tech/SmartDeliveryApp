package ds;

import model.Parcel;
import java.util.ArrayList;
import java.util.List;

public class MinHeapPriorityQueue {
    private List<Parcel> heap;

    public MinHeapPriorityQueue() {
        this.heap = new ArrayList<>();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    public Parcel peek() {
        if (isEmpty()) return null;
        return heap.get(0);
    }

    public void insert(Parcel parcel) {
        heap.add(parcel);
        heapifyUp(heap.size() - 1);
    }

    public Parcel extractMin() {
        if (isEmpty()) return null;
        Parcel minParcel = heap.get(0);
        Parcel lastParcel = heap.remove(heap.size() - 1);
        if (!isEmpty()) {
            heap.set(0, lastParcel);
            heapifyDown(0);
        }
        return minParcel;
    }

    public boolean removeById(String parcelId) {
        int index = -1;
        for (int i = 0; i < heap.size(); i++) {
            if (heap.get(i).getParcelId().equalsIgnoreCase(parcelId)) {
                index = i;
                break;
            }
        }
        if (index == -1) return false;

        Parcel lastParcel = heap.remove(heap.size() - 1);
        if (index < heap.size()) {
            heap.set(index, lastParcel);
            heapifyUp(index);
            heapifyDown(index);
        }
        return true;
    }

    public List<Parcel> getAllAsList() {
        return new ArrayList<>(heap);
    }

    private int compareParcels(Parcel a, Parcel b) {
        if (a.getPriority() != b.getPriority()) {
            return Integer.compare(a.getPriority(), b.getPriority());
        }
        return Double.compare(a.getDistanceKm(), b.getDistanceKm());
    }

    private void heapifyUp(int index) {
        while (index > 0) {
            int parentIndex = (index - 1) / 2;
            if (compareParcels(heap.get(index), heap.get(parentIndex)) < 0) {
                swap(index, parentIndex);
                index = parentIndex;
            } else {
                break;
            }
        }
    }

    private void heapifyDown(int index) {
        int n = heap.size();
        while (true) {
            int smallest = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < n && compareParcels(heap.get(left), heap.get(smallest)) < 0) {
                smallest = left;
            }
            if (right < n && compareParcels(heap.get(right), heap.get(smallest)) < 0) {
                smallest = right;
            }
            if (smallest != index) {
                swap(index, smallest);
                index = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        Parcel temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}