package wasserkarteexporter;

import wasserkarteexporter.converter.ExcelConverter;
import wasserkarteexporter.helper.ConfigLoader;
import wasserkarteexporter.service.HydrantService;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

public class Main
{
    public static void main(String[] args)
    {
        try {
            Properties config = ConfigLoader.load("config.properties");

            String token = config.getProperty("token");
            double latitude = Double.parseDouble(config.getProperty("lat"));
            double longitude = Double.parseDouble(config.getProperty("lng"));
            int numItems = Integer.parseInt(config.getProperty("numItems"));
            double range = Double.parseDouble(config.getProperty("range"));

            HydrantService hydrantService = new HydrantService();
            var hydrants = hydrantService.GetHydrants(latitude, longitude, numItems, range, token);

            if (hydrants.isEmpty()) {
                throw new RuntimeException("No Hydrants found");
            }

            System.out.println("Generating Excel CSV...");
            String content = ExcelConverter.convert(hydrants.get());
            writeFile("WasserkarteExport_Excel.csv", content, StandardCharsets.UTF_8);

            System.out.println("Done");
        }
        catch (Exception ex)
        {
            System.err.println(ex.getMessage());
        }
    }

    private static void writeFile(final String csvFileName, final String content, final Charset charset) throws IOException
    {
        try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                Files.newOutputStream(Paths.get(csvFileName)), charset))) {
            writer.write(content);
        }
    }
}
