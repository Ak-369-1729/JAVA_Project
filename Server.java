import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.util.*;

public class Server {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);

        server.createContext("/compare", (HttpExchange exchange) -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");

            String query = exchange.getRequestURI().getQuery();
            String[] algos = {"bubble"};

            if (query != null && query.contains("algos=")) {
                algos = query.split("=")[1].split(",");
            }

            String response = runComparison(algos);

            exchange.sendResponseHeaders(200, response.length());
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        });

        server.start();
        System.out.println("🚀 Server running at http://localhost:8000");
    }

    static String runComparison(String[] algos) {
        int[] sizes = {100, 1000, 5000, 10000};
        StringBuilder json = new StringBuilder("{");

        for (String algo : algos) {
            json.append("\"").append(algo).append("\":[");
            long totalTime = 0;

            for (int size : sizes) {
                int[] arr = generate(size);

                long start = System.nanoTime();

                switch (algo) {
                    case "merge":
                        mergeSort(arr, 0, arr.length - 1);
                        break;
                    case "quick":
                        quickSort(arr, 0, arr.length - 1);
                        break;
                    default:
                        bubbleSort(arr);
                }

                long end = System.nanoTime();
                long time = end - start;
                totalTime += time;

                json.append("{\"size\":").append(size)
                    .append(",\"time\":").append(time).append("},");
            }

            json.deleteCharAt(json.length() - 1);
            json.append("],");
        }

        json.deleteCharAt(json.length() - 1);
        json.append("}");
        return json.toString();
    }

    static int[] generate(int size) {
        Random rand = new Random();
        int[] arr = new int[size];
        for(int i=0;i<size;i++) arr[i] = rand.nextInt(100000);
        return arr;
    }

    static void bubbleSort(int[] arr) {
        for(int i=0;i<arr.length;i++) {
            for(int j=0;j<arr.length-i-1;j++) {
                if(arr[j] > arr[j+1]) {
                    int temp = arr[j];
                    arr[j] = arr[j+1];
                    arr[j+1] = temp;
                }
            }
        }
    }

    static void mergeSort(int[] arr, int l, int r) {
        if(l < r) {
            int m = (l + r) / 2;
            mergeSort(arr, l, m);
            mergeSort(arr, m + 1, r);
            merge(arr, l, m, r);
        }
    }

    static void merge(int[] arr, int l, int m, int r) {
        int[] left = Arrays.copyOfRange(arr, l, m+1);
        int[] right = Arrays.copyOfRange(arr, m+1, r+1);

        int i=0,j=0,k=l;
        while(i<left.length && j<right.length) {
            if(left[i] <= right[j]) arr[k++] = left[i++];
            else arr[k++] = right[j++];
        }
        while(i<left.length) arr[k++] = left[i++];
        while(j<right.length) arr[k++] = right[j++];
    }

    static void quickSort(int[] arr, int low, int high) {
        if(low < high) {
            int pi = partition(arr, low, high);
            quickSort(arr, low, pi-1);
            quickSort(arr, pi+1, high);
        }
    }

    static int partition(int[] arr, int low, int high) {
        int pivot = arr[high];
        int i = low - 1;
        for(int j=low;j<high;j++) {
            if(arr[j] < pivot) {
                i++;
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        int temp = arr[i+1];
        arr[i+1] = arr[high];
        arr[high] = temp;
        return i+1;
    }
}