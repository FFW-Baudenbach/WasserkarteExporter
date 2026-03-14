package wasserkarteexporter.converter;

import org.xml.sax.SAXException;
import wasserkarteexporter.pojo.WasserkarteInfoResponse;

import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class ExcelConverter {
    public static String INVALID_TYPE = "INVALID";
    public static String EXCEL_CSV_HEADER = "Nr;Name;Typ";


    public static String convert(WasserkarteInfoResponse hydrants) throws ParserConfigurationException, IOException, SAXException
    {
        // Pattern to extract
        final String regex_ref = ".*\\(#\\s(\\d+)\\)";
        final Pattern pattern_ref = Pattern.compile(regex_ref);

        List<String> hydranten = new ArrayList<>();
        for (var hydrant : hydrants.getWaterSources()) {

            String name = "", typ = "", ref = "";

            name = hydrant.getName();
            typ = hydrants.getSourceTypes().stream().filter(i -> i.getId().equals(hydrant.getSourceType())).findFirst().get().getName().getDe();
            ref = hydrant.getIdForUser();

            String csvLine = String.join(";", Arrays.asList(ref, name, typ));
            hydranten.add(csvLine);

        }

        return EXCEL_CSV_HEADER + System.lineSeparator()
                + String.join(System.lineSeparator(), hydranten).trim();
    }



}
