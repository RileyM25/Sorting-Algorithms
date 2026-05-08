import java.util.Random;

public class SortingBenchmark {

    // Suggested input sizes
    private static final int[] NS = {
            10, 100, 250, 500, 750, 1000, 1250, 2500, 3750, 5000, 6250, 7500, 8750, 10000
    };

    private static final int RUNS = 10;

    // Fixed non-negative value range for Counting Sort (required)
    private static final int K = 10000;

    // Functional interface for sorting methods
    @FunctionalInterface
    interface Sorter {
        void sort(int[] arr);
    }

public static void main(String[] args) {
    String[] algoNames = {"Bubble", "Selection", "Insertion", "Merge", "Counting"};
    Sorter[] sorters = new Sorter[]{
            SortingBenchmark::bubbleSort,
            SortingBenchmark::selectionSort,
            SortingBenchmark::insertionSort,
            SortingBenchmark::mergeSort,
            SortingBenchmark::countingSort
    };

    double[][] resultsSumMs = new double[sorters.length][NS.length];

    System.out.println("Sorting Benchmark (average of " + RUNS + " runs)");
    System.out.println();

    for (int nIndex = 0; nIndex < NS.length; nIndex++) {
        int n = NS[nIndex];
        int timedRuns = 0;

        for (int run = 0; timedRuns < RUNS; run++) {
            int[] base = randomArray(n);

            if (isSorted(base)) continue; // skip sorted inputs

            for (int a = 0; a < sorters.length; a++) {
                int[] copy = base.clone(); // each algo gets same starting array
                long start = System.nanoTime();
                sorters[a].sort(copy);
                long end = System.nanoTime();

                double ms = (end - start) / 1_000_000.0;
                resultsSumMs[a][nIndex] += ms;
            }

            timedRuns++; // only count trials we actually timed
        }
    }

    // Convert sums to averages
    double[][] resultsAvgMs = new double[sorters.length][NS.length];
    for (int a = 0; a < sorters.length; a++) {
        for (int nIndex = 0; nIndex < NS.length; nIndex++) {
            resultsAvgMs[a][nIndex] = resultsSumMs[a][nIndex] / RUNS;
        }
    }

    // Print neatly formatted console table (3 decimals)
    printResultsTable(algoNames, NS, resultsAvgMs);

    // Export to CSV so you can make the report graph easily
    exportToCsv("results.csv", algoNames, NS, resultsAvgMs);

    System.out.println("\nCSV exported to: results.csv");
    System.out.println("Done.");
}

    // ----------------------- Benchmark helpers -----------------------

    private static int[] randomArray(int n) {
        Random rand = new Random();
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = rand.nextInt(K + 1); // fixed range 0..K (non-negative) for Counting Sort
        }
        return arr;
    }

    private static boolean isSorted(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i - 1] > arr[i]) return false;
        }
        return true;
    }

    private static void printResultsTable(String[] algoNames, int[] ns, double[][] avgMs) {
        System.out.print(String.format("%-10s", "Algo"));
        for (int n : ns) {
            System.out.print(String.format("%12d", n));
        }
        System.out.println();

        for (int a = 0; a < algoNames.length; a++) {
            System.out.print(String.format("%-10s", algoNames[a]));
            for (int nIndex = 0; nIndex < ns.length; nIndex++) {
                System.out.print(String.format("%12.3f", avgMs[a][nIndex]));
            }
            System.out.println();
        }
    }

    private static void exportToCsv(String filename, String[] algoNames, int[] ns, double[][] avgMs) {
    StringBuilder sb = new StringBuilder();
    sb.append("Algorithm");
    for (int n : ns) sb.append(",").append(n);
    sb.append("\n");

    for (int a = 0; a < algoNames.length; a++) {
        sb.append(algoNames[a]);
        for (int nIndex = 0; nIndex < ns.length; nIndex++) {
            sb.append(",")
              .append(String.format(java.util.Locale.US, "%.3f", avgMs[a][nIndex]));
        }
        sb.append("\n");
    }

    try (java.io.FileWriter fw = new java.io.FileWriter(filename)) {
        fw.write(sb.toString());
    } catch (Exception e) {
        System.out.println("Warning: Could not write CSV: " + e.getMessage());
    }
}

    // ----------------------- Sorting algorithms -----------------------

    // Bubble Sort (in-place)
    private static void bubbleSort(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (arr[j] > arr[j + 1]) {
                    int tmp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = tmp;
                    swapped = true;
                }
            }
            if (!swapped) return;
        }
    }

    // Selection Sort (in-place)
    private static void selectionSort(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < n; j++) {
                if (arr[j] < arr[minIndex]) minIndex = j;
            }
            if (minIndex != i) {
                int tmp = arr[i];
                arr[i] = arr[minIndex];
                arr[minIndex] = tmp;
            }
        }
    }

    // Insertion Sort (in-place)
    private static void insertionSort(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            int key = arr[i];
            int j = i - 1;

            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    // Merge Sort (stable, comparison-based)
    private static void mergeSort(int[] arr) {
        int[] temp = new int[arr.length];
        mergeSort(arr, temp, 0, arr.length - 1);
    }

    private static void mergeSort(int[] arr, int[] temp, int left, int right) {
        if (left >= right) return;
        int mid = left + (right - left) / 2;
        mergeSort(arr, temp, left, mid);
        mergeSort(arr, temp, mid + 1, right);
        merge(arr, temp, left, mid, right);
    }

    private static void merge(int[] arr, int[] temp, int left, int mid, int right) {
        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (arr[i] <= arr[j]) temp[k++] = arr[i++]; // <= keeps stability
            else temp[k++] = arr[j++];
        }

        while (i <= mid) temp[k++] = arr[i++];
        while (j <= right) temp[k++] = arr[j++];

        for (int p = left; p <= right; p++) {
            arr[p] = temp[p];
        }
    }

    // Counting Sort (non-comparison; fixed range 0..K)
    private static void countingSort(int[] arr) {
        if (arr.length <= 1) return;

        int[] count = new int[K + 1]; // fixed size count array

        for (int v : arr) {
            // generator ensures v is in 0..K
            count[v]++;
        }

        int idx = 0;
        for (int value = 0; value <= K; value++) {
            int c = count[value];
            while (c-- > 0) {
                arr[idx++] = value;
            }
        }
    }
}