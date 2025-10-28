import java.util.ArrayList;
import java.util.Arrays;

public class StockPriceAnalysis {

    // 1. Calculate the average stock price
    public static double calculateAveragePrice(int[] stockPrices) {
        int sum = 0;
        for (int price : stockPrices) {
            sum += price;
        }
        return (double) sum / stockPrices.length;
    }

    // 2. Find the maximum stock price
    public static int findMaximumPrice(int[] stockPrices) {
        int max = stockPrices[0];
        for (int price : stockPrices) {
            if (price > max) {
                max = price;
            }
        }
        return max;
    }

    // 3. Determine the occurrence count of a specific price
    public static int countOccurrences(int[] stockPrices, int targetPrice) {
        int count = 0;
        for (int price : stockPrices) {
            if (price == targetPrice) {
                count++;
            }
        }
        return count;
    }

    // 4. Compute the cumulative sum of stock prices
    public static ArrayList<Integer> computeCumulativeSum(ArrayList<Integer> stockPrices) {
        ArrayList<Integer> cumulativeSumList = new ArrayList<>();
        int runningSum = 0;
        for (int price : stockPrices) {
            runningSum += price;
            cumulativeSumList.add(runningSum);
        }
        return cumulativeSumList;
    }

    // Main method to test the implementation
    public static void main(String[] args) {
        int[] stockArray = {100, 120, 130, 120, 150};
        ArrayList<Integer> stockList = new ArrayList<>(Arrays.asList(100, 120, 130, 120, 150));

        System.out.println("Average Price: " + calculateAveragePrice(stockArray));
        System.out.println("Maximum Price: " + findMaximumPrice(stockArray));
        System.out.println("Occurrences of 120: " + countOccurrences(stockArray, 120));
        System.out.println("Cumulative Sum: " + computeCumulativeSum(stockList));
    }
}
