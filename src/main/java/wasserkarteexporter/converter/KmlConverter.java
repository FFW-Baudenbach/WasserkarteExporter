package wasserkarteexporter.converter;

import wasserkarteexporter.pojo.WasserkarteInfoResponse;

public class KmlConverter {

    public static String convert(WasserkarteInfoResponse hydrants)
    {
        String kml =
            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
            "<kml xmlns=\"http://www.opengis.net/kml/2.2\" xmlns:gx=\"http://www.google.com/kml/ext/2.2\">\n" +
            "<Document>\n";

        StringBuilder sb = new StringBuilder();
        for (var hydrant : hydrants.getWaterSources())
        {
            String typ = hydrants.getSourceTypes().stream().filter(i -> i.getId().equals(hydrant.getSourceType())).findFirst().get().getName().getDe();

            sb.append("<Placemark>");

            sb.append("<name>").append(escapeXml(hydrant.getName())).append(" (# ").append(hydrant.getIdForUser()).append(")").append("</name>");

            sb.append("<description>")
                    .append("<![CDATA[").append(escapeXml(hydrant.getName()))
                    .append("<br />")
                    .append(typ)
                    .append("<br />")
                    .append(hydrant.getConnections())
                    .append("<br /><a href=\"https://portal.wasserkarte.info/watermap/waterSource/").append(hydrant.getId()).append("\">Details</a>]]>")
                .append("</description>");

            sb.append("<Point>")
                    .append("<coordinates>").append(hydrant.getLongitude()).append(", ").append(hydrant.getLatitude()).append(", 0").append("</coordinates>")
                .append("</Point>");

            sb.append("<Style>")
                    .append("<IconStyle>")
                        .append("<Icon>")
                        .   append("<href>").append(hydrant.getIconUrl()).append("</href>")
                        .append("</Icon>")
                    .append("</IconStyle>")
                .append("</Style>");

            sb.append("</Placemark>");
            sb.append(System.lineSeparator());
        }

        kml += sb.toString();

        kml +=
            "</Document>\n" +
            "</kml>";

        return kml;
    }

    private static String escapeXml(String str) {
        if (str == null) return null;
        return str.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
