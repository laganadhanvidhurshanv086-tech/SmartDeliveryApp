\# Smart Delivery \& Parcel Dispatch System (Kandy Operations)



\## Overview

A Java Swing desktop application built for \*\*PDSA-I Coursework 1\*\* to manage parcel registration, urgent dispatch scheduling, action undo history, parcel sorting, and shortest-path route planning across delivery locations in \*\*Kandy\*\* (such as `Kandy City Hub`, `Peradeniya`, `Katugastota`, `Ampitiya`, `Mahiyangana Rd`, and `Digana`).



\## Data Structures \& Algorithms Implemented

1\. \*\*Min-Heap Priority Queue (`src/ds/MinHeapPriorityQueue.java`)\*\*

&#x20;  - Dispatches parcels based on urgency (`1 - High`, `2 - Medium`, `3 - Low`) with shortest distance as a tie-breaker.

&#x20;  - Time Complexity: `O(log n)` for `insert` and `extractMin`, `O(1)` for `peek`.

2\. \*\*Weighted Graph \& Dijkstra's Algorithm (`src/ds/DeliveryGraph.java`)\*\*

&#x20;  - Models Kandy stops as vertices and roads with distances (`km`) as weighted edges.

&#x20;  - Computes shortest delivery routes and minimum distances using Dijkstra's shortest-path algorithm (`O((V + E) log V)`).

3\. \*\*Stack (`src/ds/ActionStack.java`)\*\*

&#x20;  - Tracks `ADD` and `DISPATCH` operations in LIFO order to support instant \*\*Undo\*\* (`O(1)` push/pop).

4\. \*\*Sorting Algorithms (`src/algo/ParcelSorter.java`)\*\*

&#x20;  - \*\*Merge Sort\*\*: Divide-and-conquer sorting (`O(n log n)`).

&#x20;  - \*\*Insertion Sort\*\*: In-place comparison sorting (`O(n)` best case, `O(n^2)` worst case).



\## Additional Usability \& UX Features

\- \*\*Dispatched History View\*\*: Inspect parcels that have already been dispatched and restore them if undone.

\- \*\*Algorithm Complexity Guide Tab\*\*: Built-in reference view showing time and space complexities for each data structure and algorithm.



\## Project Structure

```text

SmartDeliveryApp/

├── README.md

└── src/

&#x20;   ├── Main.java

&#x20;   ├── algo/

&#x20;   │   └── ParcelSorter.java

&#x20;   ├── ds/

&#x20;   │   ├── ActionStack.java

&#x20;   │   ├── DeliveryGraph.java

&#x20;   │   └── MinHeapPriorityQueue.java

&#x20;   ├── model/

&#x20;   │   ├── DispatchAction.java

&#x20;   │   └── Parcel.java

&#x20;   └── ui/

&#x20;       └── SmartDeliveryUI.java

