package foodmanagementsystem.fileio;

import foodmanagementsystem.entity.Food;
import java.io.*;
import java.net.URISyntaxException;

public class FoodFileIO {

    private static final String FILE_NAME = resolveDataFilePath("foods.txt");
    private static final String TEMP_FILE = resolveDataFilePath("temp.txt");

    private static String resolveDataFilePath(String fileName) {
        String relPath = "foodmanagementsystem" + File.separator
                       + "fileio"               + File.separator + fileName;

        try {
            File codeSource = new File(
                FoodFileIO.class.getProtectionDomain()
                                .getCodeSource()
                                .getLocation()
                                .toURI());

            File dir = codeSource.isDirectory() ? codeSource : codeSource.getParentFile();

            for (int i = 0; i < 8 && dir != null; i++) {
                File plain = new File(dir, relPath);
                if (plain.getParentFile().isDirectory()) return plain.getAbsolutePath();

                File underSrc = new File(dir, "src" + File.separator + relPath);
                if (underSrc.getParentFile().isDirectory()) return underSrc.getAbsolutePath();

                dir = dir.getParentFile();
            }
        } catch (URISyntaxException ignored) {}

        File cwd = new File(System.getProperty("user.dir"));
        for (int i = 0; i < 8 && cwd != null; i++) {
            File plain    = new File(cwd, relPath);
            if (plain.getParentFile().isDirectory()) return plain.getAbsolutePath();

            File underSrc = new File(cwd, "src" + File.separator + relPath);
            if (underSrc.getParentFile().isDirectory()) return underSrc.getAbsolutePath();

            cwd = cwd.getParentFile();
        }

        return System.getProperty("user.dir") + File.separator + fileName;
    }

    public static void createFileIfNotExists() throws IOException {
        File file = new File(FILE_NAME);
        if (!file.exists()) file.createNewFile();
    }

    public static boolean idExists(String id) {
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                Food f = Food.fromLine(line);
                if (f != null && f.getId().equals(id)) return true;
            }
        } catch (IOException ignored) {}
        return false;
    }

    public static int countRecords() {
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (Food.fromLine(line) != null) count++;
            }
        } catch (IOException ignored) {}
        return count;
    }

    public static void addFood(Food f) throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new BufferedWriter(new FileWriter(FILE_NAME, true)))) {
            pw.println(f.toLine());
        }
    }

    public static boolean updateFood(Food f) throws IOException {
        File inputFile = new File(FILE_NAME);
        File tempFile  = new File(TEMP_FILE);
        boolean found  = false;

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
             BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                Food existing = Food.fromLine(line);
                if (existing != null && existing.getId().equals(f.getId())) {
                    bw.write(f.toLine());
                    found = true;
                } else {
                    bw.write(line);
                }
                bw.newLine();
            }
        }

        if (found) {
            if (!inputFile.delete() || !tempFile.renameTo(inputFile))
                throw new IOException("Could not finalize update.");
        } else {
            tempFile.delete();
        }
        return found;
    }

    public static boolean deleteFood(String id) throws IOException {
        File inputFile = new File(FILE_NAME);
        File tempFile  = new File(TEMP_FILE);
        boolean found  = false;

        try (BufferedReader br = new BufferedReader(new FileReader(inputFile));
             BufferedWriter bw = new BufferedWriter(new FileWriter(tempFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                Food existing = Food.fromLine(line);
                if (existing != null && existing.getId().equals(id)) {
                    found = true;
                    continue;
                }
                bw.write(line);
                bw.newLine();
            }
        }

        if (found) {
            if (!inputFile.delete() || !tempFile.renameTo(inputFile))
                throw new IOException("Could not finalize delete.");
        } else {
            tempFile.delete();
        }
        return found;
    }

    public static Object[][] getAllFoods() {
        int total       = countRecords();
        Object[][] rows = new Object[total][4];
        int idx         = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null && idx < total) {
                Food f = Food.fromLine(line);
                if (f != null) {
                    Object[] row = f.toRow();
                    rows[idx][0] = row[0];
                    rows[idx][1] = row[1];
                    rows[idx][2] = row[2];
                    rows[idx][3] = row[3];
                    idx++;
                }
            }
        } catch (IOException ignored) {}
        return rows;
    }

    public static Object[][] searchFoods(String keyword) {
        String kw = keyword.toLowerCase();

        int matchCount = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null) {
                Food f = Food.fromLine(line);
                if (f != null && (f.getId().toLowerCase().contains(kw)
                        || f.getName().toLowerCase().contains(kw))) matchCount++;
            }
        } catch (IOException ignored) {}

        Object[][] results = new Object[matchCount][4];
        int idx = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = br.readLine()) != null && idx < matchCount) {
                Food f = Food.fromLine(line);
                if (f != null && (f.getId().toLowerCase().contains(kw)
                        || f.getName().toLowerCase().contains(kw))) {
                    Object[] row    = f.toRow();
                    results[idx][0] = row[0];
                    results[idx][1] = row[1];
                    results[idx][2] = row[2];
                    results[idx][3] = row[3];
                    idx++;
                }
            }
        } catch (IOException ignored) {}
        return results;
    }
}