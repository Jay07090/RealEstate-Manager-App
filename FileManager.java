import java.io.*;
import java.util.*;

public class FileManager {
    private static final String FILE = "listings.csv";
    private static final String FAVS = "favourites.csv";

    public static void saveListings(List<House> houses) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE))) {
            pw.println("id,type,location,price,bedrooms,area,parking");
            for (House h : houses) pw.println(h.toCSV());
        }
    }

    public static List<House> loadListings() throws IOException, InvalidPropertyException {
        List<House> list = new ArrayList<>();
        File f = new File(FILE);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line; br.readLine();
            while ((line = br.readLine()) != null)
                if (!line.trim().isEmpty()) list.add(House.fromCSV(line));
        }
        return list;
    }

    public static void saveFavourite(House h) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FAVS, true))) {
            pw.println(h.toCSV());
        }
    }

    public static List<House> loadFavourites() throws IOException, InvalidPropertyException {
        List<House> list = new ArrayList<>();
        File f = new File(FAVS);
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null)
                if (!line.trim().isEmpty()) list.add(House.fromCSV(line));
        }
        return list;
    }
}
