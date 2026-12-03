package data_access;

import use_case.map.MapDataAccessInterface;
import use_case.map.TruckMapInfo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for food truck data stored in a CSV file.
 */
public class FileTruckDataAccessObject implements MapDataAccessInterface {
    private static final String HEADER = "id,Name,Latitude,Longitude";
    private static final int ID_COLUMN = 0;
    private static final int NAME_COLUMN = 1;
    private static final int LATITUDE_COLUMN = 2;
    private static final int LONGITUDE_COLUMN = 3;
    private static final int COLUMN_COUNT = 4;
    private static final Path resourcePath = Path.of("./src/main/resources/");
    private final Path csvPath;

    /**
     * Creates a DAO that reads truck locations from a CSV file.
     *
     * @param csvPath the path of the CSV file, e.g. "locations.csv"
     */
    public FileTruckDataAccessObject(String csvPath) {
        this.csvPath = resourcePath.resolve(csvPath);
    }

    @Override
    public List<TruckMapInfo> getAllTruckMapInfo() {
        final List<TruckMapInfo> result = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8)) {
            final String header = reader.readLine();
            if (!HEADER.equals(header)) {
                throw new IllegalStateException(
                        "Expected header '" + HEADER + "' but was '" + header + "'");
            }

            int lineNumber = 1;
            String row;
            while ((row = reader.readLine()) != null) {
                lineNumber++;
                if (!row.isBlank()) {
                    result.add(parseRow(row, lineNumber));
                }
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return result;
    }

    private static TruckMapInfo parseRow(String row, int lineNumber) {
        final String[] col = row.split(",", -1);
        if (col.length != COLUMN_COUNT) {
            throw new IllegalStateException(
                    "Expected " + COLUMN_COUNT + " columns on line " + lineNumber);
        }
        try {
            return new TruckMapInfo(
                    col[ID_COLUMN].trim(),
                    col[NAME_COLUMN].trim(),
                    Double.parseDouble(col[LATITUDE_COLUMN].trim()),
                    Double.parseDouble(col[LONGITUDE_COLUMN].trim()));
        } catch (NumberFormatException ex) {
            throw new IllegalStateException("Invalid coordinates on line " + lineNumber, ex);
        }
    }
}
