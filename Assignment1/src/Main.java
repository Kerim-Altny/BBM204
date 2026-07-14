import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;



public class Main {

    public static int[] readVolumes(String filePath, int maxRows) {
        List<Integer> volumes = new ArrayList<>();
        try (Scanner scanner = new Scanner(new File(filePath))) {
            if (scanner.hasNextLine())
                scanner.nextLine();
            while (scanner.hasNextLine() && volumes.size() < maxRows) {
                String[] parts = scanner.nextLine().split(",");
                volumes.add(Integer.parseInt(parts[5].trim()));
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return volumes.stream().mapToInt(Integer::intValue).toArray();
    }

    public static double runAlgorithm(int algoType, int[] originalData) {
        long totalNano = 0;
        for (int i = 0; i < 10; i++) {
            int[] data = Arrays.copyOf(originalData, originalData.length);
            long start = System.nanoTime();

            if (algoType == 0)
                QuickSort.quickSort(data, 0, data.length - 1);
            else if (algoType == 1)
                InsertionSort.insertionSort(data);
            else if (algoType == 2)
                MergeSort.mergeSort(data);
            else if (algoType == 3)
                ShellSort.shellSort(data);
            else if (algoType == 4)
                RadixSort.radixSort(data, RadixSort.getMax(data));

            totalNano += (System.nanoTime() - start);
        }
        return (totalNano / 10.0) / 1_000_000.0;
    }

    public static void printTable(String[] algorithms, int[] sizes, double[][] random, double[][] sorted,
            double[][] reversed) {
        System.out.println("Random Data:");
        for (int a = 0; a < 5; a++) {
            System.out.print(algorithms[a] + " & ");
            for (int i = 0; i < sizes.length; i++) {
                System.out.printf("%.2f", random[a][i]);
            }
        }
        System.out.println("\nSorted Data:");
        for (int a = 0; a < 5; a++) {
            System.out.print(algorithms[a] + " & ");
            for (int i = 0; i < sizes.length; i++) {
                System.out.printf("%.2f", sorted[a][i]);
            }
        }
        System.out.println("\nReversely Sorted Data:");
        for (int a = 0; a < 5; a++) {
            System.out.print(algorithms[a] + " & ");
            for (int i = 0; i < sizes.length; i++) {
                System.out.printf("%.2f", reversed[a][i]);
            }
        }
    }

    public static void drawChart(String title, int[] xInt, String[] seriesNames, double[][] yData) throws IOException {
        XYChart chart = new XYChartBuilder().width(800).height(600).title(title).xAxisTitle("Input Size")
                .yAxisTitle("Time (ms)").build();
        double[] xData = Arrays.stream(xInt).asDoubleStream().toArray();

        for (int i = 0; i < seriesNames.length; i++) {
            chart.addSeries(seriesNames[i], xData, yData[i]);
        }
        BitmapEncoder.saveBitmap(chart, "./" + title.replace(" ", "_"), BitmapEncoder.BitmapFormat.PNG);
    }

    public static void main(String[] args) throws IOException {
        int[] inputSizes = { 500, 1000, 2000, 4000, 8000, 16000, 32000, 64000, 128000, 250000 };
        String csvPath = "all_stocks_5yr.csv";
        int[] fullData = readVolumes(csvPath, 250000);

        double[][] randomTimes = new double[5][inputSizes.length];
        double[][] sortedTimes = new double[5][inputSizes.length];
        double[][] reverseTimes = new double[5][inputSizes.length];
        String[] algorithms = { "Quick Sort", "Insertion Sort", "Merge Sort", "Shell Sort", "Radix Sort" };

        for (int i = 0; i < inputSizes.length; i++) {
            int n = inputSizes[i];
            int[] randomData = Arrays.copyOf(fullData, n);
            for (int a = 0; a < 5; a++)
                randomTimes[a][i] = runAlgorithm(a, randomData);
            int[] sortedData = Arrays.copyOf(randomData, randomData.length);
            Arrays.sort(sortedData);
            int[] reverseData = new int[sortedData.length];
            for (int j = 0; j < sortedData.length; j++) {
                reverseData[j] = sortedData[sortedData.length - 1 - j];
            }
            for (int a = 0; a < 5; a++) {
                sortedTimes[a][i] = runAlgorithm(a, sortedData);
            }
            for (int a = 0; a < 5; a++) {
                reverseTimes[a][i] = runAlgorithm(a, reverseData);
            }
        }
        printTable(algorithms, inputSizes, randomTimes, sortedTimes, reverseTimes);
        drawChart("Random Data Comparison", inputSizes, algorithms, randomTimes);
        drawChart("Sorted Data Comparison", inputSizes, algorithms, sortedTimes);
        drawChart("Reverse Sorted Data Comparison", inputSizes, algorithms, reverseTimes);

        for (int a = 0; a < 5; a++) {
            double[][] algoData = { randomTimes[a], sortedTimes[a], reverseTimes[a] };
            String[] states = { "Random", "Sorted", "Reverse" };
            drawChart(algorithms[a], inputSizes, states, algoData);
        }

    }

}