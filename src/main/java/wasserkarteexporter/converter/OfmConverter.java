package wasserkarteexporter.converter;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import wasserkarteexporter.pojo.WasserkarteInfoResponse;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class OfmConverter
{
    public static String INVALID_TYPE = "INVALID";
    public static String OFM_CSV_HEADER = "emergency;ref;longitude;latitude;fire_hydrant:type;fire_hydrant:pressure";

    public static String convertToOpenFireMapCsv(WasserkarteInfoResponse hydrants) throws ParserConfigurationException, IOException, SAXException
    {
        List<String> hydranten = new ArrayList<>();

        for (var hydrant : hydrants.getWaterSources()) {

            String name = "", typ = "", x = "", y = "", pressure = "yes", ref = "";

            name = hydrant.getName();
            ref = hydrant.getIdForUser();

            if (hydrant.getSourceType() == 2) {
                typ = "underground";
            }
            else if (hydrant.getSourceType() == 1) {
                typ = "pillar";
            }
            else if (hydrant.getSourceType() == 3) {
                typ = "pipe";
                pressure = "suction";
            }
            else {
                System.out.println("WARN: Ignoring " + name);
                continue;
            }

            x = hydrant.getLatitude().toString();
            y = hydrant.getLongitude().toString();

            String csvLine = String.join(";", Arrays.asList("fire_hydrant", ref, y, x, typ, pressure));

            if (!csvLine.contains(INVALID_TYPE)) {
                hydranten.add(csvLine);
            }
        }

        return OFM_CSV_HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), hydranten).trim();
    }
}
