import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Grouper {
    List<double[]> data = new ArrayList<>();
    List<String> origLines = new LinkedList<>();
    public Grouper(String path) throws IOException {
        origLines = Files.readAllLines(Paths.get(path));
        data = origLines.stream()
                .map(line ->
                        Arrays.stream(line.split(",")).limit(line.split(",").length-1)
                        .mapToDouble(Double::parseDouble).toArray()
                ).collect(Collectors.toList());
    }

    public static double dist(double[] p, double[] q) {
        double sum = 0;
        for(int i = 0; i < p.length; i++)
            sum += Math.pow(p[i] - q[i], 2);
        return Math.sqrt(sum);
    }

    public void kMeans(int k) {
        List<double[]> centroids = new ArrayList<>();
        int[] labels = new int[data.size()];
        for (int i = 0; i < k; i++) {
            centroids.add(data.get(i));
        }

        boolean labelChange = true;
        int iter = 0;
        while(labelChange) {
            int[] tempLabels = new int[labels.length];
            List<double[]> tempCentroids = new ArrayList<>();

            for(int i = 0; i < data.size(); i++) {
                int nextCentroid;
                Map<Integer, Double> distantions = new HashMap<>();
                for(int j = 0; j < centroids.size(); j++) {
                    distantions.put(j, dist(data.get(i), centroids.get(j)));
                }
                nextCentroid = distantions.entrySet().stream()
                        .min((Map.Entry.comparingByValue()))
                        .get().getKey();
                tempLabels[i] = nextCentroid;
            }

            for(int i = 0; i < centroids.size(); i++) {
                List<double[]> group = new ArrayList<>();
                for(int j = 0; j < tempLabels.length; j++) {
                    if(tempLabels[j] == i)
                        group.add(data.get(j));
                }

                if(!group.isEmpty())
                    tempCentroids.add(
                            IntStream.range(0, group.get(0).length).mapToDouble(
                                    n -> group.stream().mapToDouble(p -> p[n]).sum() / group.size()
                            ).toArray()
                    );
                else
                    tempCentroids.add(centroids.get(i));
            }
            labelChange = !Arrays.equals(labels, tempLabels);

            labels = Arrays.copyOf(tempLabels, tempLabels.length);
            centroids = new ArrayList<>(tempCentroids);

            double totalLength = 0;
            for(int i = 0; i < labels.length; i++) {
                totalLength += dist(data.get(i), centroids.get(labels[i]));
            }
            System.out.println("Iteracja " + ++iter + ": " + totalLength);
        }
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < k; i++) {
            sb.append("Group ").append(i).append("\n");
            for(int j = 0; j < labels.length; j++) {
                if(labels[j] == i) {
                    sb.append("\t").append(origLines.get(j)).append("\n");
                }
            }
        }
        System.out.println(sb);
    }
}
