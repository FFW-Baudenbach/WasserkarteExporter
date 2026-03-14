package wasserkarteexporter.converter;

import org.xml.sax.SAXException;
import wasserkarteexporter.pojo.WasserkarteInfoResponse;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AlamosConverter
{
    public static String DURCHFLUSSMENGE = "0";
    public static String KATEGORIE_RED = "24";
    public static String KATEGORIE_YELLOW = "48";
    public static String KATEGORIE_GREEN = "96";
    public static String ALAMOS_CSV_HEADER = "Y-Koordinate;X-Koordinaten;Anzeigetext;Typ;Durchfluss;Kategorie";

    public static String convertToAlamosCsv(WasserkarteInfoResponse hydrants) {
        List<String> hydranten = new ArrayList<>();

        for (var hydrant : hydrants.getWaterSources()) {

            String name, typ, x, y;

            name = hydrant.getName() + " (# " + hydrant.getIdForUser() + ")";

            if (hydrant.getSourceType() == 1)
                typ = "O";
            else if (hydrant.getSourceType() == 2)
                typ = "U";
            else {
                System.out.println("WARN: Ignoring " + name);
                continue;
            }

            x = hydrant.getLatitude().toString();
            y = hydrant.getLongitude().toString();

            String csvLine = String.join(";", Arrays.asList(y, x, name, typ, DURCHFLUSSMENGE, KATEGORIE_GREEN));

            csvLine = csvLine.replaceAll("ä", "ae");
            csvLine = csvLine.replaceAll("ö", "oe");
            csvLine = csvLine.replaceAll("ü", "ue");
            csvLine = csvLine.replaceAll("ß", "ss");

            if (!isPureAscii(csvLine)) {
                throw new RuntimeException("ERROR: Found non-ascii in: " + csvLine);
            }

            hydranten.add(csvLine);
        }

        return ALAMOS_CSV_HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), hydranten).trim();
    }

    public static boolean isPureAscii(String v) {
        return StandardCharsets.US_ASCII.newEncoder().canEncode(v);
    }

}
