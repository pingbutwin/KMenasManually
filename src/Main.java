import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        Grouper grouper = new Grouper("iris.data");
        grouper.kMeans(3);
    }
}