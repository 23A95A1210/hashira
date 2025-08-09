import java.io.*;
import java.util.*;

public class PolynomialSecretFinder {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java PolynomialSecretFinder <input.json>");
            return;
        }

        String fileName = args[0];
        String jsonText = readFile(fileName);

        if (jsonText == null) {
            System.out.println("Error reading file.");
            return;
        }

        // Remove whitespace for easier parsing
        jsonText = jsonText.replaceAll("\\s+", "");

        // Extract n and k
        int n = extractInt(jsonText, "\"n\"");
        int k = extractInt(jsonText, "\"k\"");
        int m = k - 1;

        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();

        for (int i = 1; i <= n; i++) {
            String keyStr = "\"" + i + "\":{";
            int idx = jsonText.indexOf(keyStr);
            if (idx == -1) continue;

            int base = extractInt(jsonText.substring(idx), "\"base\"");
            String valueStr = extractQuoted(jsonText.substring(idx), "\"value\"");
            if (valueStr == null) {
                System.out.println("Could not find value for x=" + i);
                continue;
            }

            int yDecoded = Integer.parseInt(valueStr, base);
            xs.add((double) i);
            ys.add((double) yDecoded);
        }

        // Use only first k points for solving
        double[][] matrix = new double[k][k + 1];
        for (int row = 0; row < k; row++) {
            double x = xs.get(row);
            double y = ys.get(row);
            for (int col = 0; col < k; col++) {
                matrix[row][col] = Math.pow(x, m - col);
            }
            matrix[row][k] = y;
        }

        double[] coeffs = gaussianElimination(matrix);

        System.out.println("Decoded points: ");
        for (int i = 0; i < xs.size(); i++) {
            System.out.println("x = " + xs.get(i) + ", y = " + ys.get(i));
        }

        System.out.println("\nPolynomial coefficients: " + Arrays.toString(coeffs));
        System.out.println("Constant term c = " + coeffs[coeffs.length - 1]);
    }

    private static String readFile(String fileName) {
        try {
            StringBuilder sb = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(fileName));
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            br.close();
            return sb.toString();
        } catch (IOException e) {
            return null;
        }
    }

    private static int extractInt(String text, String key) {
        int idx = text.indexOf(key);
        if (idx == -1) return -1;
        String num = text.substring(idx + key.length());
        num = num.replaceAll("[^0-9]", " ").trim().split("\\s+")[0];
        return Integer.parseInt(num);
    }

    private static String extractQuoted(String text, String key) {
        int idx = text.indexOf(key);
        if (idx == -1) return null;
        int firstQuote = text.indexOf("\"", idx + key.length());
        int secondQuote = text.indexOf("\"", firstQuote + 1);
        if (firstQuote == -1 || secondQuote == -1) return null;
        return text.substring(firstQuote + 1, secondQuote);
    }

    private static double[] gaussianElimination(double[][] mat) {
        int n = mat.length;

        for (int i = 0; i < n; i++) {
            // Pivot
            int max = i;
            for (int j = i + 1; j < n; j++) {
                if (Math.abs(mat[j][i]) > Math.abs(mat[max][i])) {
                    max = j;
                }
            }
            double[] temp = mat[i];
            mat[i] = mat[max];
            mat[max] = temp;

            // Normalize
            double pivot = mat[i][i];
            for (int j = i; j <= n; j++) {
                mat[i][j] /= pivot;
            }

            // Eliminate
            for (int j = 0; j < n; j++) {
                if (j != i) {
                    double factor = mat[j][i];
                    for (int k = i; k <= n; k++) {
                        mat[j][k] -= factor * mat[i][k];
                    }
                }
            }
        }

        double[] sol = new double[n];
        for (int i = 0; i < n; i++) {
            sol[i] = mat[i][n];
        }
        return sol;
    }
}
