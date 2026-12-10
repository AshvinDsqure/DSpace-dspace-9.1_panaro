/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */

package org.dspace.app.rest;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.velocity.exception.ResourceNotFoundException;
import org.dspace.app.rest.converter.EPersonConverter;
import org.dspace.app.rest.converter.ItemConverter;
import org.dspace.app.rest.dspaceevent.AnalyticsServerImpl;
import org.dspace.app.rest.dspaceevent.models.DspaceEventInfo;
import org.dspace.app.rest.model.*;
import org.dspace.app.rest.repository.AbstractDSpaceRestRepository;
import org.dspace.app.rest.repository.BundleRestRepository;
import org.dspace.app.rest.utils.CitationExcelExporter;
import org.dspace.app.rest.utils.ContextUtil;
import org.dspace.app.rest.utils.CountryMap;
import org.dspace.app.rest.utils.Utils;
import org.dspace.content.Collection;
import org.dspace.content.*;
import org.dspace.content.dto.DSpaceObjectCountDTO;
import org.dspace.content.service.*;
import org.dspace.core.Constants;
import org.dspace.core.Context;
import org.dspace.eperson.EPerson;
import org.dspace.eperson.service.EPersonService;
import org.dspace.event.Event;
import org.dspace.services.ConfigurationService;
import org.dspace.services.model.Request;
import org.jbibtex.*;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import java.io.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Controller to upload bitstreams to a certain bundle, indicated by a uuid in the request
 * Usage: POST /api/core/bundles/{uuid}/bitstreams (with file and properties of file in request)
 * Example:
 * <pre>
 * {@code
 * curl https://<dspace.server.url>/api/core/bundles/d3599177-0408-403b-9f8d-d300edd79edb/bitstreams
 *  -XPOST -H 'Content-Type: multipart/form-data' \
 *  -H 'Authorization: Bearer eyJhbGciOiJI...' \
 *  -F "file=@Downloads/test.html" \
 *  -F 'properties={ "name": "test.html", "metadata": { "dc.description": [ { "value": "example file", "language": null,
 *          "authority": null, "confidence": -1, "place": 0 } ]}, "bundleName": "ORIGINAL" };type=application/json'
 * }
 * </pre>
 */

@RestController
@RequestMapping("/api/" + ItemRest.CATEGORY + "/" + ItemRest.PLURAL_NAME)
public class ItemRestController extends AbstractDSpaceRestRepository implements InitializingBean {
    private static final Logger log = LogManager.getLogger();
    @Autowired
    protected Utils utils;
    @Autowired
    AnalyticsServerImpl analyticsServerImp;

    @Autowired
    EPersonService ePersonService;


    @Autowired
    EventService eventService;
    @Autowired
    BitstreamService bs;
    @Autowired
    private BundleRestRepository bundleRestRepository;
    @Autowired
    private ItemConverter itemConverter;
    @Autowired
    private ItemService itemService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private EPersonConverter ePersonConverter;
    @Autowired
    private DiscoverableEndpointsService discoverableEndpointsService;
    @Autowired
    private BundleService bundleService;

    @Autowired
    private CommunityService communityService;
    @Autowired
    private CollectionService collectionService;

    @Autowired
    private ConfigurationService configurationService;


    /**
     * Method to upload a Bitstream to a Bundle with the given UUID in the URL. This will create a Bitstream with the
     * file provided in the request and attach this to the Item that matches the UUID in the URL.
     * This will only work for uploading one file, any extra files will silently be ignored
     *
     * @return The created BitstreamResource
     */


    public void afterPropertiesSet() throws Exception {
        this.discoverableEndpointsService.register(this, Arrays.asList(new Link[]{Link.of("/api/" + ItemRest.NAME + "/" + ItemRest.CATEGORY_TEST, ItemRest.CATEGORY_TEST)}));
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getCitationTrack")
    public String getCitation(HttpServletRequest request, @Parameter(value = "itemid", required = true) UUID itemid) throws Exception {
        Context context = getContext();
        Item item = itemService.find(context, itemid);
        try {
            trackDspaceEvent(context, Event.CITATION, item);
        } catch (Exception e) {

        }
        return itemid.toString();
    }





    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getCitationData")
    public Map<String, String> get(HttpServletRequest request, @Parameter(value = "itemid", required = true) String itemid, @Parameter(value = "formate", required = true) String formate) throws Exception {
        Context context = getContext();
        Map<String, String> map = new HashMap<>();
        String titlem = null;
        String dccontributorcorpauthor = null;
        String volume = "";
        String issue = "";
        String pages = "";
        String date = null;
        String journalTitle = "";
        int year = 0;
        int month = 0;
        int day = 0;
        String url = null;
        String editor=null;

        try {
            StringBuffer dc_contributor_author = new StringBuffer();
            StringBuffer dccontributorcorpauthor_ = new StringBuffer();
            StringBuffer dc_contributor_editor = new StringBuffer();

            Item i = itemService.find(context, UUID.fromString(itemid));
            if (i != null) {
                int j = 0;
                for (MetadataValue metadataValue : i.getMetadata()) {
                    String auther = null;
                    if (getMetadataValue(metadataValue, "dc", "title", null) != null) {
                        if (titlem == null) {
                            titlem = metadataValue.getValue();
                        }
                    }
                    if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("date")) {
                        date = metadataValue.getValue();
                        if (date.contains("-") && countCharcter(date) > 0) {
                            String[] ds = date.split("-");
                            year = Integer.parseInt(ds[0]);
                            month = Integer.parseInt(ds[1]);
                        }
                        if (date.contains("-") && countCharcter(date) > 1) {
                            String[] ds = date.split("-");
                            year = Integer.parseInt(ds[0]);
                            month = Integer.parseInt(ds[1]);
                            String dd = ds[2].substring(0, Math.min(ds[2].length(), 2));
                            day = Integer.parseInt(dd);
                        }
                    }
                    if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("identifier")) {
                        url = metadataValue.getValue();
                    }
                    if (getMetadataValue(metadataValue, "dc", "contributor", "author") != null) {
                        auther = metadataValue.getValue();
                        if (j == 0) {
                            dc_contributor_author.append("" + cleanAuthor(auther));
                        } else {
                            dc_contributor_author.append("," + cleanAuthor(auther));
                        }
                    }
                    if (getMetadataValue(metadataValue, "dc", "contributor", "corpauthor") != null) {
                        if (j == 0) {
                            dccontributorcorpauthor_.append("" + metadataValue.getValue());
                        } else {
                            dccontributorcorpauthor_.append("," + metadataValue.getValue());
                        }

                    }
                    if (getMetadataValue(metadataValue, "dc", "contributor", "editor") != null) {
                        if (j == 0) {
                            dc_contributor_editor.append("" + metadataValue.getValue());
                        } else {
                            dc_contributor_editor.append("," + metadataValue.getValue());
                        }

                    }
                    if (getMetadataValue(metadataValue, "dc", "bibliographicCitation", "volume") != null) {
                        volume = metadataValue.getValue() != null ? metadataValue.getValue() : "0";
                    }
                    if (getMetadataValue(metadataValue, "dc", "bibliographicCitation", "issue") != null) {
                        issue = metadataValue.getValue() != null ? metadataValue.getValue() : "0";
                    }
                    if (getMetadataValue(metadataValue, "dc", "bibliographicCitation", "title") != null) {
                        journalTitle = metadataValue.getValue() != null ? metadataValue.getValue() : "-";
                    }
                    if (getMetadataValue(metadataValue, "dc", "format", "pagerange") != null) {
                        pages = metadataValue.getValue() != null ? metadataValue.getValue() : "-";
                    }
                    j++;
                }
            }
            StringBuffer  sb=new StringBuffer();

            if(dc_contributor_author!=null){
               sb.append(dc_contributor_author);
            }
            if(dccontributorcorpauthor_!=null){
                sb.append(dccontributorcorpauthor_);
            }
            if(dc_contributor_editor!=null){
                sb.append(dc_contributor_editor);
            }
            String result = sb.toString().replaceFirst("^,", "");
            //System.out.println("all author :::"+result);
           // String formatted = formatAuthors(sb.toString());
            String Chicago = generateChicagoCitation(result, year + "", titlem, journalTitle, volume, issue, pages, url);//CSL.makeAdhocBibliography("chicago-author-date", "text", itemData).makeString();
            String MLA = generateMLACitation(result, titlem, journalTitle, volume, issue, year + "", pages, url);
            String APA = generateAPACitation(result, year + "", titlem, journalTitle, volume, issue, pages, url);

            String IEeestr = convertAuthorFormatIEEE(result);
            String result1 = IEeestr.replaceFirst("^,", "");
            String IEEE = generateIEEECitation(result1, titlem, journalTitle, volume, issue, pages, year + "", month + "", url);

//            System.out.println("APA::::"+APA);
//            System.out.println("MLA::::"+MLA);
//            System.out.println("IEEE::::"+IEEE);
//            System.out.println("Chicago::::"+Chicago);


            map.put("IEEE", IEEE);
            map.put("MLA", MLA);
            map.put("APA", APA);
            map.put("Chicago", Chicago);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    public static String cleanAuthor(String author) {
        if (author == null) return null;

        // Check if brackets exist
        if (author.contains("[") && author.contains("]")) {
            // Remove bracket content
            return author.replaceAll("\\s*\\[[^]]*\\]", "").trim();
        }

        // If no brackets found, return same string
        return author;
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTotle")
    public Map<String, Long> getTotle(HttpServletRequest request) throws Exception {
        Context context = getContext();

        Map<String, Long> map = new HashMap<>();
        try{
            long total = itemService.countArchivedItems(context);
            long externalEndorsedBycount = itemService.countTotalexternalEndorsedBy(context);
            map.put("count", total);
            map.put("externalby", externalEndorsedBycount);
        } catch (Exception e) {
            map.put("count", 0l);
            e.printStackTrace();
        }
        return map;
    }


    public static String generateMLACitation(String authors, String title, String journal,
                                             String volume, String issue, String year,
                                             String pages, String doi) {
        StringBuilder citation = new StringBuilder();

        if (authors != null && !authors.isBlank()) {
            citation.append(authors).append(". ");
        }

        if (title != null && !title.isBlank()) {
            citation.append("\"").append(title).append(".\" ");
        }

        if (journal != null && !journal.isBlank()) {
            citation.append("").append(journal).append("");
        }

        if (volume != null && !volume.isBlank()) {
            citation.append(", vol. ").append(volume);
        }

        if (issue != null && !issue.isBlank()) {
            citation.append(", no. ").append(issue);
        }

        if (year != null && !year.isBlank()) {
            citation.append(", ").append(year);
        }

        if (pages != null && !pages.isBlank()) {
            citation.append(",  ").append(pages).append(".");
        }

        if (doi != null && !doi.isBlank()) {
            citation.append(" ").append(doi).append(".");
        }

        return citation.toString().trim();
    }

    public static String generateChicagoCitation(String authors, String year, String title,
                                                 String journal, String volume, String issue,
                                                 String pages, String doi) {
        StringBuilder citation = new StringBuilder();

        if (authors != null && !authors.isBlank()) {
            citation.append(authors).append(". ");
        }

        if (year != null && !year.isBlank()) {
            citation.append(year).append(". ");
        }

        if (title != null && !title.isBlank()) {
            citation.append("“").append(title).append(".” ");
        }

        if (journal != null && !journal.isBlank()) {
            citation.append("").append(journal).append("");
        }

        if (volume != null && !volume.isBlank()) {
            citation.append(" ").append(volume);
        }

        if (issue != null && !issue.isBlank()) {
            citation.append(" (").append(issue).append(")");
        }

        if ((pages != null && !pages.isBlank())) {
            citation.append(": ").append(pages).append(".");
        }

        if (doi != null && !doi.isBlank()) {
            citation.append(" ").append(doi).append(".");
        }

        return citation.toString().trim();
    }

    public static String generateIEEECitation(String authors, String title, String journal,
                                              String volume, String issue, String pages,
                                              String year, String month, String doi) {
        // Format the citation string
        String italicJournal="";
        if(journal!=null&&!journal.isEmpty()) {
             italicJournal = "<i>" + journal + "</i>";
        }
        String italicVolume="";
        if(volume!=null&&!volume.isEmpty()) {
            italicVolume = "<i>" + volume + "</i>";
        }
        StringBuilder citation = new StringBuilder();

        if (authors != null && !authors.isBlank()) {
            citation.append(authors);
        }

        if (title != null && !title.isBlank()) {
            citation.append(", “").append(title).append("”");
        }

        if (italicJournal != null && !italicJournal.isBlank()) {
            citation.append(", ").append(italicJournal);
        }

        if (italicVolume != null && !italicVolume.isBlank()) {
            citation.append(", vol. ").append(italicVolume);
        }

        if (issue != null && !issue.isBlank()) {
            citation.append(", no. ").append(issue);
        }

        if (pages != null && !pages.isBlank()) {
            citation.append(",  ").append(pages);
        }

        if ((month != null && !month.isBlank()) || (year != null && !year.isBlank())) {
            citation.append(", ");
            if (month != null && !month.isBlank()) {
                citation.append(month).append(" ");
            }
            if (year != null && !year.isBlank()) {
                citation.append(year);
            }
        }

        if (doi != null && !doi.isBlank()) {
            citation.append(", ").append(doi);
        }

        citation.append(".");

        return citation.toString().trim();
    }

    public static String generateAPACitation(String authors, String year, String title, String journal,
                                             String volume, String issue, String pages, String doi) {
        String italicJournal="";
        if(journal!=null&&!journal.isEmpty()) {
             italicJournal = "<i>" + journal + "</i>";
        }
        String italicVolume="";
        if(volume!=null&&!volume.isEmpty()) {
            italicVolume = "<i>" + volume + "</i>";
        }
        StringBuilder citation = new StringBuilder();

        if (authors != null && !authors.isBlank()) {
            citation.append(authors);
        }

        if (year != null && !year.isBlank()) {
            citation.append(" (").append(year).append(").");
        }

        if (title != null && !title.isBlank()) {
            citation.append(" ").append(title).append(".");
        }

        if (italicJournal != null && !italicJournal.isBlank()) {
            citation.append(" ").append(italicJournal);
        }

        if (italicVolume != null && !italicVolume.isBlank()) {
            citation.append(", ").append(italicVolume);
        }

        if (issue != null && !issue.isBlank()) {
            citation.append("(").append(issue).append(")");
        }

        if ((italicVolume != null && !italicVolume.isBlank()) || (issue != null && !issue.isBlank())) {
            citation.append(",");
        }

        if (pages != null && !pages.isBlank()) {
            citation.append(" ").append(pages).append(".");
        }

        if (doi != null && !doi.isBlank()) {
            citation.append(" ").append(doi);
        }
        return citation.toString().trim();

    }

    public static String convertAuthorFormatIEEE(String input) {
        input = input.replace("&", "").trim(); // Remove & for processing
        String[] parts = input.split(",");

        List<String> formattedList = new ArrayList<>();

        for (int i = 0; i < parts.length - 1; i += 2) {
            String lastName = parts[i].trim();
            String initials = parts[i + 1].trim().replaceAll("\\s+", "");
            formattedList.add(initials + " " + lastName);
        }

        // Add "and" before last author
        if (!formattedList.isEmpty()) {
            int lastIdx = formattedList.size() - 1;
            if (lastIdx > 0) {
                formattedList.set(lastIdx, "and " + formattedList.get(lastIdx));
            }
        }
        return String.join(", ", formattedList);
    }


    public static String formatAuthors(String str) {
        // String str = "Chelliah, Alvin J.,Chen, Sue Y.,Yaman, Shahir,Dolorosa, Roger G.";

        if (str.contains(",")) {
            String[] parts = str.split(",");

            List<String> formattedAuthors = new ArrayList<>();

            for (int i = 0; i < parts.length; i += 2) {
                String lastName = parts[i].trim();
                String givenNames = parts[i + 1].trim();

                String[] nameParts = givenNames.split("\\s+");
                StringBuilder initials = new StringBuilder();
                for (String name : nameParts) {
                    if (!name.isEmpty()) {
                        initials.append(name.charAt(0)).append(". ");
                    }
                }

                String fullName = lastName + ", " + initials.toString().trim();
                formattedAuthors.add(fullName);
            }

            // Join authors with comma, and last one with &
            StringBuilder finalOutput = new StringBuilder();
            for (int i = 0; i < formattedAuthors.size(); i++) {
                if (i > 0) {
                    if (i == formattedAuthors.size() - 1) {
                        finalOutput.append(", & ");
                    } else {
                        finalOutput.append(", ");
                    }
                }
                finalOutput.append(formattedAuthors.get(i));
            }

            //System.out.println(finalOutput.toString());
            return finalOutput.toString();
        } else {
            return str;
        }
    }

    public static String getMetadataValue(MetadataValue metadataValue, String schema, String element, String qualifier) {
        if (schema != null && element != null && qualifier != null) {
            if (metadataValue.getMetadataField() != null
                    && metadataValue.getMetadataField().getMetadataSchema() != null
                    && metadataValue.getMetadataField().getMetadataSchema().getName().equalsIgnoreCase(schema)
                    && metadataValue.getMetadataField().getElement() != null
                    && metadataValue.getMetadataField().getElement().equalsIgnoreCase(element)
                    && metadataValue.getMetadataField().getQualifier() != null
                    && metadataValue.getMetadataField().getQualifier().equalsIgnoreCase(qualifier)) {
                return metadataValue.getValue();
            }
        } else if (schema != null && element != null) {
            if (metadataValue.getMetadataField() != null
                    && metadataValue.getMetadataField().getMetadataSchema() != null
                    && metadataValue.getMetadataField().getMetadataSchema().getName().equalsIgnoreCase(schema)
                    && metadataValue.getMetadataField().getElement() != null
                    && metadataValue.getMetadataField().getElement().equalsIgnoreCase(element)) {
                return metadataValue.getValue();
            }
        }
        return null;
    }

    static String[] getAuthors(String s) {

        if (s != null) {
            String[] stra = new String[0];
            if (s.contains(",")) {
                stra = s.split(",");
                return stra;
            } else {
                String arr[] = {s, ""};
                return arr;
            }
        } else {
            String arr[] = {"", ""};
            return arr;
        }

    }

    @RequestMapping(method = RequestMethod.GET, value = "/downloadCitation")
    public ResponseEntity<?> downloadCitation(HttpServletRequest request, @Parameter(value = "itemid", required = true) String itemid, @Parameter(value = "formate", required = true) String formate) {
        final String TEMP_DIRECTORY = System.getProperty("java.io.tmpdir");
        try {
            Context context = ContextUtil.obtainContext(request);
            String titlem = null;
            String auther = null;
            String date = null;
            int year = 0;
            int month = 0;
            int day = 0;
            String url = null;
            Item i = itemService.find(context, UUID.fromString(itemid));
            if (i != null) {
                for (MetadataValue metadataValue : i.getMetadata()) {
                    if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("title")) {
                        titlem = metadataValue.getValue();
                    }
                    if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("date")) {
                        date = metadataValue.getValue();
                        if (date.contains("-") && countCharcter(date) > 0) {
                            String[] ds = date.split("-");
                            year = Integer.parseInt(ds[0]);
                            month = Integer.parseInt(ds[1]);
                        }
                        if (date.contains("-") && countCharcter(date) > 1) {
                            String[] ds = date.split("-");
                            year = Integer.parseInt(ds[0]);
                            month = Integer.parseInt(ds[1]);
                            String dd = ds[2].substring(0, Math.min(ds[2].length(), 2));
                            day = Integer.parseInt(dd);
                        }
                    }
                    if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("identifier")) {
                        url = metadataValue.getValue();
                    }
                    if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase("contributor")) {
                        auther = metadataValue.getValue();
                    }
                }
            }

            //  BibTeX Formate
            if (formate.equalsIgnoreCase("csv") || formate.equalsIgnoreCase("xlsx")) {
                File file = new File(TEMP_DIRECTORY + "cite." + formate);
                List<CiteTionExcelDTO> list = CitationExcelExporter.getFilterMetadata(i);
                CitationExcelExporter.exportCitationsToExcel(list, file.getPath());
                InputStream inputStream = new FileInputStream(file);
                InputStreamResource inputStreamResource = new InputStreamResource(inputStream);
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cite." + formate).contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).body(inputStreamResource);

            } else if (formate.equalsIgnoreCase("BibTeX")) {
                BibTeXEntry entry = new BibTeXEntry(BibTeXEntry.TYPE_ARTICLE, new Key(auther));
                entry.addField(BibTeXEntry.KEY_TITLE, new StringValue(titlem, StringValue.Style.QUOTED));
                entry.addField(BibTeXEntry.KEY_AUTHOR, new StringValue(auther, StringValue.Style.QUOTED));
                entry.addField(BibTeXEntry.KEY_YEAR, new StringValue(date, StringValue.Style.QUOTED));
                BibTeXDatabase database = new BibTeXDatabase();
                database.addObject(entry);
                // Convert to BibTeX format
                BibTeXFormatter formatter = new BibTeXFormatter();
                try (Writer writer = new FileWriter(TEMP_DIRECTORY + "cite.bib")) {
                    formatter.format(database, writer);
                }
                File file = new File(TEMP_DIRECTORY + "cite.bib");
                InputStream inputStream = new FileInputStream(file);
                // Create an InputStreamResource from the InputStream
                InputStreamResource inputStreamResource = new InputStreamResource(inputStream);
                return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cite.bib").contentType(MediaType.APPLICATION_OCTET_STREAM).body(inputStreamResource);


            } else if (formate.equalsIgnoreCase("EndNote")) {
                String endNoteCitation = "%0 Journal Article\n" + "%A " + auther + "\n" + "%T " + titlem + "\n" +
                        //"%J Journal Name\n" +
                        "%D " + year + "\n" + "%V " + month + "\n" + "%N " + day;
                //"%P 123-145\n" +
                //"%O Accession Number";

                // Set up the HTTP headers for the response
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cite.enw");

                // Build the response entity
                return ResponseEntity.ok().headers(headers).contentType(MediaType.TEXT_PLAIN).body(endNoteCitation);

            } else if (formate.equalsIgnoreCase("RefMan")) {
                String refManCitation = "%0 Journal Article\n" + "%A " + auther + "\n" + "%T " + titlem + "\n" +
                        //"%J Journal Name\n" +
                        "%D " + year + "\n" + "%V " + month + "\n" + "%N " + day;
                //"%P 123-145\n" +
                //"%O Accession Number";

                // Set up the HTTP headers for the response
                HttpHeaders headers = new HttpHeaders();
                headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cite.ris");

                // Build the response entity
                return ResponseEntity.ok().headers(headers).contentType(MediaType.TEXT_PLAIN).body(refManCitation);
            } else {
                //System.out.println("Formate invalid " + formate);
            }
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return null;
    }

    public String getMetadatavalueByElement(List<MetadataValue> metadataValues, String metadataelement) {
        String value = null;
        for (MetadataValue metadataValue : metadataValues) {
            if (metadataValue.getMetadataField() != null && metadataValue.getMetadataField().getElement().equalsIgnoreCase(metadataelement)) {
                value = metadataValue.getValue();
            }
        }
        return value;
    }

    public String getMetadatavalueByElementByItem(List<MetadataValue> metadataValues, String schema, String element, String qualifier) {
        String value = null;
        for (MetadataValue metadataValue : metadataValues) {
            value = getMetadataValue(metadataValue, schema, element, qualifier);
        }
        return value;
    }

    public void trackDspaceEvent(Context context, int action, DSpaceObject dso) {
        try {
            HttpServletRequest req = getRequestService().getCurrentRequest().getHttpServletRequest();
            EPerson currentUser =null;
            try {
                currentUser=ePersonService.find(context, context.getCurrentUser().getID());
            }catch (Exception e)
            {
                currentUser=null;
            }
            DspaceEventInfo dspaceEventInfo = analyticsServerImp.getDspaceEventInfo(currentUser,action, dso.getID(), Constants.CITATION);
            if (context.getCurrentUser() != null) {
                dspaceEventInfo.setUserid(context.getCurrentUser().getID());
            }
            dspaceEventInfo.setTitle(dso.getName());
            dspaceEventInfo.setIp(req.getRemoteAddr());
            if (dso instanceof Collection) {
                Collection collection = (Collection) dso;
                if (collection.getCommunities().size() != 0) {
                    Community community = collection.getCommunities().get(0);
                    dspaceEventInfo.setParenCommunity(community.getID());
                }
            }
            if (dso instanceof Community) {
                Community community = (Community) dso;
                if (community.getParentCommunities().size() != 0) {
                    dspaceEventInfo.setParenCommunity(community.getParentCommunities().get(0).getID());
                }
            }
            if (dso instanceof Item) {
                Item item = (Item) dso;
                Collection collection = item.getOwningCollection();
                dspaceEventInfo.setParenCollection(collection.getID());
                if (collection.getCommunities().size() != 0) {
                    dspaceEventInfo.setParenCommunity(collection.getCommunities().get(0).getID());
                }
            }
            analyticsServerImp.storeEvent(dspaceEventInfo);
            //System.out.println("dspaceEventInfo::::" + new Gson().toJson(dspaceEventInfo));

        } catch (Exception e) {
            throw new ResourceNotFoundException("server unavailable");
        }
    }

    private Context getContext() {
        Request currentRequest = requestService.getCurrentRequest();
        if (currentRequest != null) {
            return ContextUtil.obtainContext(currentRequest.getHttpServletRequest());
        }
        return null;
    }

    private int countCharcter(String string) {
        int count = 0;
        for (int i = 0; i < string.length(); i++) {
            if (string.charAt(i) != ' ') if (string.charAt(i) == '-') {
                count++;
            }
        }
        return count;
    }


    //------------------event code start

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getItemCountByDateType")
    public Map<String, String> getItemCountByDateType(HttpServletRequest request,
                                                      @Parameter(value = "dateType", required = true) Integer dateType) throws Exception {
        Context context = getContext();
        Map<String, String> map = new HashMap<>();
        try {
            int totalviewcount = eventService.countItemByType(context, 256, dateType);
            map.put("view", String.valueOf(totalviewcount));
            int totaldownload = eventService.countItemByType(context, 4096, dateType);
            map.put("download", String.valueOf(totaldownload));
            int totalserach = eventService.countItemByType(context, 1024, dateType);
            map.put("search", String.valueOf(totalserach));

        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getCommunityCount")
    public List<Community> getCommunityCount(HttpServletRequest request,
                                             @Parameter(value = "dateType", required = false) Integer dateType,
                                             @Parameter(value = "top", required = false) Integer top,
                                             @Parameter(value = "type", required = false) String type,
                                             @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        Collection c = collectionService.find(context, UUID.fromString(collectionorcommunityid));
        return c.getCommunities().get(0).getParentCommunities();
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewByCommunity")
    public List<TopComunityDTO> getTopViewByCommunity(HttpServletRequest request,
                                                      @Parameter(value = "dateType", required = false) Integer dateType,
                                                      @Parameter(value = "top", required = false) Integer top,
                                                      @Parameter(value = "type", required = false) String type,
                                                      @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        try {
            List<Object[]> list = eventService.getTopViewByCommunity(context, 256, dateType, top, type);
            return list.stream().map(row -> {
                TopComunityDTO responseDTO1 = new TopComunityDTO();
                responseDTO1.setName(row[0] != null ? row[0].toString() : "-");
                responseDTO1.setValue(row[2] != null ? row[2].toString() : "-");
                return responseDTO1;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingSearches")
    public List<TopComunityDTO> getTrendingSearches(HttpServletRequest request,
                                                    @Parameter(value = "dateType", required = false) Integer dateType,
                                                    @Parameter(value = "top", required = false) Integer top,
                                                    @Parameter(value = "type", required = false) String type,
                                                    @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        try {
            List<Object[]> list = eventService.getTrendingSearches(context, 1024, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            return list.stream().filter(d -> d != null && d[0] != null && d[1] != null).map(row -> {
                TopComunityDTO responseDTO1 = new TopComunityDTO();
                String s = (row[0] != null ? row[0].toString() : "Other");
                responseDTO1.setName(s);
                responseDTO1.setValue(row[1] != null ? row[1].toString() : "0");
                return responseDTO1;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingCommunityBarchart")
    public List<TopComunityDTO> getTrendingCommunityBarchart(HttpServletRequest request,
                                                             @Parameter(value = "dateType", required = false) Integer dateType,
                                                             @Parameter(value = "top", required = false) Integer top,
                                                             @Parameter(value = "type", required = false) String type,
                                                             @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        try {
            List<Object[]> list = eventService.getTrendingCommunity(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            return list.stream().map(row -> {
                TopComunityDTO responseDTO1 = new TopComunityDTO();
                if (row[0] != null) {
                    responseDTO1.setName(row[0].toString() != null ? row[0].toString() : "Other");
                    responseDTO1.setValue(row[1] != null ? row[1].toString() : "0");
                    return responseDTO1;
                }
                return null;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getCountries")
    public List<String> getCountries(HttpServletRequest request,
                                     @Parameter(value = "dateType", required = false) Integer dateType,
                                     @Parameter(value = "top", required = false) Integer top,
                                     @Parameter(value = "type", required = false) String type,
                                     @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        try {
            return eventService.getCountries(context, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingTypes")
    public List<String> getAuthorList(HttpServletRequest request,
                                      @Parameter(value = "dateType", required = false) Integer dateType,
                                      @Parameter(value = "top", required = false) Integer top,
                                      @Parameter(value = "type", required = false) String type,
                                      @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();

        try {
            List<Object[]> trendingTypes = eventService.getTrendingTypes(context, top, dateType, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            List<String> trendingTypesString = trendingTypes.stream()
                    .filter(row -> row[0] != null && row[1] != null)
                    .map(row -> {
                        return row[0].toString();
                    })
                    .collect(Collectors.toList());
            return trendingTypesString;
        } catch (Exception e) {
            e.printStackTrace();  // Log the error
            return new ArrayList<>();  // Return an empty list in case of errors
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingTypesLineChart")
    public List<MostViewBarchartDTO> getTrendingTypesLineChart(HttpServletRequest request,
                                                               @Parameter(value = "dateType", required = false) Integer dateType,
                                                               @Parameter(value = "top", required = false) Integer top,
                                                               @Parameter(value = "type", required = false) String type,
                                                               @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        List<MostViewBarchartDTO> mostViewBarchartDTOS = new ArrayList<>();


        try {
            Context context = getContext();
            List<String> uuidList = eventService.getTrendingTypesDaterange(context, top, dateType, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            for (String uuid : uuidList) {
                MostViewBarchartDTO responseDTO = new MostViewBarchartDTO();
                List<Object[]> trendingData = eventService.getTrendingTypesLineChart(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, uuid);
                List<Series> series = trendingData.stream()
                        .filter(row -> row[0] != null && row[1] != null)
                        .map(row -> new Series(row[1].toString(), row[0].toString()))
                        .collect(Collectors.toList());

                if (uuid != null && series != null && series.size() != 0) {
                    responseDTO.setName(uuid);
                    responseDTO.setSeries(series);
                    mostViewBarchartDTOS.add(responseDTO);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching trending types: " + e.getMessage());
        }
        return mostViewBarchartDTOS;
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingTypesLineChartSingle")
    public MostViewBarchartDTO getTrendingTypesLineChartSingle(HttpServletRequest request,
                                                               @Parameter(value = "dateType", required = false) Integer dateType,
                                                               @Parameter(value = "top", required = false) Integer top,
                                                               @Parameter(value = "type", required = false) String type,
                                                               @Parameter(value = "trandingtype", required = false) String trandingtype,
                                                               @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        MostViewBarchartDTO responseDTO = new MostViewBarchartDTO();
        try {
            Context context = getContext();
            responseDTO.setName(trandingtype != null ? trandingtype : "View");
            List<Object[]> trendingData = eventService.getTrendingTypesLineChart(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, trandingtype);
            List<Series> series = trendingData.stream()
                    .filter(row -> row[0] != null && row[1] != null)
                    .map(row -> new Series(row[1].toString(), row[0].toString()))
                    .collect(Collectors.toList());
            responseDTO.setSeries(series);
            return responseDTO;
        } catch (Exception e) {
            System.err.println("Error fetching trending types: " + e.getMessage());
        }
        return responseDTO;
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewDownloadserchByCountry")
    public List<TopViewDownloadSerchDTO> getTopViewDownloadserchByCountry(HttpServletRequest request,
                                                                          @Parameter(value = "dateType", required = false) Integer dateType,
                                                                          @Parameter(value = "top", required = false) Integer top,
                                                                          @Parameter(value = "type", required = false) String type,
                                                                          @Parameter(value = "country", required = false) String country,
                                                                          @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        try {
            final int[] view = {0};
            final int[] download = {0};
            final int[] search = {0};
            List<Object[]> list = eventService.getTopViewandserchCountByCountry(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            topViewDownloadSerchDTOS = list.stream().map(row -> {
                TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
                String v = (row[1] != null ? row[1].toString() : "0");
                String d = (row[2] != null ? row[2].toString() : "0");
                String s = (row[3] != null ? row[3].toString() : "0");
                view[0] = view[0] + Integer.parseInt(v);
                download[0] = download[0] + Integer.parseInt(d);
                search[0] = search[0] + Integer.parseInt(s);
                responseDTO.setContry(row[5] != null ? row[5].toString() : "Other");
                responseDTO.setView(v);
                responseDTO.setDownload(d);
                responseDTO.setSearch(s);
                return responseDTO;
            }).collect(Collectors.toList());

            if (list != null && list.size() != 0) {
                TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
                responseDTO.setContry("Total");
                responseDTO.setView(String.valueOf(view[0]));
                responseDTO.setDownload(String.valueOf(download[0]));
                responseDTO.setSearch(String.valueOf(search[0]));
                topViewDownloadSerchDTOS.add(responseDTO);
            }
            return topViewDownloadSerchDTOS;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingTypesTable")
    public List<TopViewDownloadSerchDTO> getTrendingTypesTable(HttpServletRequest request,
                                                               @Parameter(value = "dateType", required = false) Integer dateType,
                                                               @Parameter(value = "top", required = false) Integer top,
                                                               @Parameter(value = "type", required = false) String type,
                                                               @Parameter(value = "country", required = false) String country,
                                                               @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        try {
            final int[] view = {0};
            final int[] download = {0};
            final int[] search = {0};
            List<Object[]> list = eventService.getTopViewandserchCountByCountry(context, 1024, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"), country);
            topViewDownloadSerchDTOS = list.stream().map(row -> {
                TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
                String v = (row[1] != null ? row[1].toString() : "0");
                String d = (row[2] != null ? row[2].toString() : "0");
                String s = (row[3] != null ? row[3].toString() : "0");
                view[0] = view[0] + Integer.parseInt(v);
                download[0] = download[0] + Integer.parseInt(d);
                search[0] = search[0] + Integer.parseInt(s);
                //setContry means city
                responseDTO.setContry(row[5] != null ? row[5].toString() : "-");
                responseDTO.setView(row[1] != null ? row[1].toString() : "0");
                responseDTO.setDownload(row[2] != null ? row[2].toString() : "0");
                responseDTO.setSearch(row[3] != null ? row[3].toString() : "0");
                return responseDTO;
            }).collect(Collectors.toList());
            TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
            responseDTO.setContry("Total");
            int view1 = eventService.countItemByDateTypeandCountry(context, 256, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            int serch1 = eventService.countItemByDateTypeandCountry(context, 1024, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            int download1 = eventService.countItemByDateTypeandCountry(context, 4096, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            responseDTO.setView(String.valueOf(view1));
            responseDTO.setDownload(String.valueOf(download1));
            responseDTO.setSearch(String.valueOf(serch1));
            topViewDownloadSerchDTOS.add(responseDTO);
            return topViewDownloadSerchDTOS;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingCommunityTable")
    public List<TopViewDownloadSerchDTO> getTrendingCommunityTable(HttpServletRequest request,
                                                                   @Parameter(value = "dateType", required = false) Integer dateType,
                                                                   @Parameter(value = "top", required = false) Integer top,
                                                                   @Parameter(value = "type", required = false) String type,
                                                                   @Parameter(value = "country", required = false) String country,
                                                                   @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        try {
            final int[] view = {0};
            final int[] download = {0};
            final int[] search = {0};
            List<Object[]> list = eventService.getTopViewandserchCountByCountry(context, 256, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"), country);
            topViewDownloadSerchDTOS = list.stream().map(row -> {
                TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
                String v = (row[1] != null ? row[1].toString() : "0");
                String d = (row[2] != null ? row[2].toString() : "0");
                String s = (row[3] != null ? row[3].toString() : "0");
                view[0] = view[0] + Integer.parseInt(v);
                download[0] = download[0] + Integer.parseInt(d);
                search[0] = search[0] + Integer.parseInt(s);
                responseDTO.setContry(row[5] != null ? row[5].toString() : "-");
                responseDTO.setView(row[1] != null ? row[1].toString() : "0");
                responseDTO.setDownload(row[2] != null ? row[2].toString() : "0");
                responseDTO.setSearch(row[3] != null ? row[3].toString() : "0");
                return responseDTO;
            }).collect(Collectors.toList());
            TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
            responseDTO.setContry("Total");
            int view1 = eventService.countItemByDateTypeandCountry(context, 256, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            int serch1 = eventService.countItemByDateTypeandCountry(context, 1024, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            int download1 = eventService.countItemByDateTypeandCountry(context, 4096, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            responseDTO.setView(String.valueOf(view1));
            responseDTO.setDownload(String.valueOf(download1));
            responseDTO.setSearch(String.valueOf(serch1));
            topViewDownloadSerchDTOS.add(responseDTO);
            return topViewDownloadSerchDTOS;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingTypesData")
    public Map<String, Object> getTrendingTypesData(HttpServletRequest request,
                                                    @Parameter(value = "dateType", required = false) Integer dateType,
                                                    @Parameter(value = "top", required = false) Integer top,
                                                    @Parameter(value = "type", required = false) String type,
                                                    @Parameter(value = "trendingtypes", required = false) String trendingtypes,
                                                    @Parameter(value = "itemid", required = false) String itemid,
                                                    @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TradingDataDTO> tradingDataDTOS = new ArrayList<>();
        Map<String, Object> maps = new HashMap<>();
        try {

            Integer totalhint = eventService.getTrendingTypesTotalhint(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, trendingtypes);
            maps.put("totalhits", totalhint != null ? totalhint : 0);
            List<Object[]> list = eventService.getTrendingTypesData(context, 256, dateType, 5, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, trendingtypes);
            tradingDataDTOS = list.stream().map(row -> {
                TradingDataDTO responseDTO = new TradingDataDTO();
                responseDTO.setTitle(row[0] != null ? row[0].toString() : "-");
                String type1 = null;
                if (trendingtypes != null) {
                    type1 = trendingtypes;
                } else {
                    type1 = row[3] != null ? row[3].toString() : "-";
                }
                responseDTO.setType(type1);
                responseDTO.setViewcount(row[1] != null ? row[1].toString() : "0");
                responseDTO.setItemid(row[2] != null ? row[2].toString() : "0");
                return responseDTO;
            }).collect(Collectors.toList());
            maps.put("tradingData", tradingDataDTOS);
            maps.put("tradingLineChart", getTrendingTypesLineChartSingle(request, dateType, top, type, trendingtypes, collectionorcommunityid));
            return maps;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getMostViewBarchart")
    public List<MostViewBarchartDTO> getMostViewBarchartDTO(HttpServletRequest request,
                                                            @Parameter(value = "dateType", required = false) Integer dateType,
                                                            @Parameter(value = "top", required = false) Integer top,
                                                            @Parameter(value = "type", required = false) String type,
                                                            @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        try {
            // Get data from service
            List<DSpaceObjectCountDTO> itemCounts = eventService.getTopMostViewBarchartContry(
                    context, 256, dateType, top, type,
                    UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52")
            );

            // Group by country name and sum view/download counts
            Map<String, DSpaceObjectCountDTO> groupedMap = itemCounts.stream()
                    .collect(Collectors.toMap(
                            row -> row.getContryname() != null ? row.getContryname() : "Other",
                            row -> {
                                DSpaceObjectCountDTO dto = new DSpaceObjectCountDTO();
                                dto.setContryname(row.getContryname() != null ? row.getContryname() : "Other");
                                dto.setView(row.getView());
                                dto.setDownload(row.getDownload());
                                return dto;
                            },
                            (existing, replacement) -> {
                                existing.setView(existing.getView() + replacement.getView());
                                existing.setDownload(existing.getDownload() + replacement.getDownload());
                                return existing;
                            }
                    ));

            // Convert to MostViewBarchartDTO list
            List<MostViewBarchartDTO> topViewDownloadSerchDTOS = groupedMap.values().stream()
                    .map(row -> {
                        MostViewBarchartDTO responseDTO = new MostViewBarchartDTO();
                        responseDTO.setName(row.getContryname());

                        List<Series> series = new ArrayList<>();

                        Series viewSeries = new Series();
                        viewSeries.setName("Item View");
                        viewSeries.setValue(String.valueOf(row.getView()));
                        series.add(viewSeries);

                        Series downloadSeries = new Series();
                        downloadSeries.setName("Attachment Download");
                        downloadSeries.setValue(String.valueOf(row.getDownload()));
                        series.add(downloadSeries);

                        responseDTO.setSeries(series);

                        return responseDTO;
                    })
                    .collect(Collectors.toList());

            return topViewDownloadSerchDTOS;

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getItemAnalytics")
    public List<MostViewBarchartDTO> getItemAnalytics(HttpServletRequest request,
                                                      @Parameter(value = "dateType", required = false) Integer dateType,
                                                      @Parameter(value = "top", required = false) Integer top,
                                                      @Parameter(value = "type", required = false) String type,
                                                      @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<MostViewBarchartDTO> topViewDownloadSerchDTOS = new ArrayList<>();

        try {
            List<Object[]> list = eventService.getItemAnalytics(context, 256, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            MostViewBarchartDTO viewMostViewBarchartDTO = new MostViewBarchartDTO();
            viewMostViewBarchartDTO.setName("Item View");
            List<Series> viewSeries = list.stream()
                    .filter(d -> d != null && d[0] != null && d[1] != null)
                    .map(row -> {
                        Series ss = new Series();
                        ss.setValue(row[1].toString());
                        ss.setName(row[0].toString());
                        return ss;
                    })
                    .sorted(Comparator.comparing(series -> LocalDate.parse(series.getName().trim())))
                    .collect(Collectors.toList());

            viewMostViewBarchartDTO.setSeries(viewSeries);
            topViewDownloadSerchDTOS.add(viewMostViewBarchartDTO);

///////--------------------------------
            MostViewBarchartDTO bitsreamMostViewBarchartDTO = new MostViewBarchartDTO();
            bitsreamMostViewBarchartDTO.setName("Attachment Download");
            List<Series> BitsreamSeries = list.stream().filter(d -> d != null)
                    .filter(d -> d[0] != null && d[2] != null).map(row -> {
                        Series ss = new Series();
                        ss.setValue(row[2] != null ? row[2].toString() : "0");
                        ss.setName(row[0] != null ? row[0].toString() : "0");
                        return ss;
                    })
                    .sorted(Comparator.comparing(series -> LocalDate.parse(series.getName().trim())))
                    .collect(Collectors.toList());
            bitsreamMostViewBarchartDTO.setSeries(BitsreamSeries);
            topViewDownloadSerchDTOS.add(bitsreamMostViewBarchartDTO);
            return topViewDownloadSerchDTOS;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewDownloadserchMap")
    public Map<String, TopViewDownloadSerchMapDTO> getTopViewDownloadserchMap(HttpServletRequest request,
                                                                              @Parameter(value = "dateType", required = false) Integer dateType,
                                                                              @Parameter(value = "top", required = false) Integer top,
                                                                              @Parameter(value = "type", required = false) String type,
                                                                              @Parameter(value = "country", required = false) String country,
                                                                              @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchMapDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        Map<String, TopViewDownloadSerchMapDTO> finalMap = new HashMap<>();
        try {
            List<Object[]> list = null;
            if (country != null) {
                list = eventService.getTopViewandserchCountByCountryMapcountry(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
            } else {
                list = eventService.getTopViewandserchCountByCountryMap(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            }
            topViewDownloadSerchDTOS = list.stream().map(row -> {
                TopViewDownloadSerchMapDTO responseDTO = new TopViewDownloadSerchMapDTO();
                String v = (row[1] != null ? row[1].toString() : "0");
                String d = (row[2] != null ? row[2].toString() : "0");
                String s = (row[3] != null ? row[3].toString() : "0");
                Tooltip tooltip = new Tooltip();
                responseDTO.setTooltip(tooltip);
                String lat = (row[6] != null ? row[6].toString() : "0");
                String lon = (row[7] != null ? row[7].toString() : "0");
                String city = (row[5] != null ? row[5].toString() : "0");
                if (row[5] != null && !city.equalsIgnoreCase("0")) {
                    String content = "<strong class=\"country_name\">" + city + "</strong><br/>\n" +
                            "                    <span class=\"support3lbl\">Views: " + v + "</span><br/>\n" +
                            "                    <span class=\"support3lbl\">Downloads: " + d + "</span><br/>\n" +
                            "                    <span class=\"support3lbl\">Searches: " + s + "</span>";
                    tooltip.setContent(content);
                    responseDTO.setCity(city);
                    responseDTO.setLongitude(lon);
                    responseDTO.setLatitude(lat);
                    responseDTO.setWidth("12");
                    responseDTO.setHeight("40");
                    responseDTO.setType("image");
                    responseDTO.setValue("23");
                    String url = configurationService.getProperty("dspace.ui.url");
                    String url1 = url + "/assets/images/marker.png";
                    responseDTO.setUrl(url1);
                    finalMap.put(city, responseDTO);
                    return responseDTO;
                } else {
                    //System.out.println("in::::::::::row[5] != null && !city.equalsIgnoreCase(\"0\")");
                    return null;
                }
            }).collect(Collectors.toList());
            return finalMap;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrandingSearchMap")
    public Map<String, TopViewDownloadSerchMapDTO> getTrandingSearchMap(HttpServletRequest request,
                                                                        @Parameter(value = "dateType", required = false) Integer dateType,
                                                                        @Parameter(value = "top", required = false) Integer top,
                                                                        @Parameter(value = "type", required = false) String type,
                                                                        @Parameter(value = "title", required = false) String title,
                                                                        @Parameter(value = "country", required = false) String country,
                                                                        @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchMapDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        Map<String, TopViewDownloadSerchMapDTO> finalMap = new HashMap<>();
        try {
            List<Object[]> list = eventService.getTrendingSearcheMap(context, 1024, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, title);
            topViewDownloadSerchDTOS = list.stream().filter(d -> d != null).map(row -> {
                TopViewDownloadSerchMapDTO responseDTO = new TopViewDownloadSerchMapDTO();
                String searchcount = (row[3] != null ? row[3].toString() : "0");
                Tooltip tooltip = new Tooltip();
                responseDTO.setTooltip(tooltip);
                String lat = (row[1] != null ? row[1].toString() : "0");
                String lon = (row[2] != null ? row[2].toString() : "0");
                String city = (row[0] != null ? row[0].toString() : "Other");
                String content = "<strong class=\"country_name\">" + city + "</strong><br/>\n" +
                        "                    <span class=\"support3lbl\">Searches: " + searchcount + "</span>";
                tooltip.setContent(content);
                responseDTO.setCity(city);
                responseDTO.setLongitude(lon);
                responseDTO.setLatitude(lat);
                responseDTO.setWidth("12");
                responseDTO.setHeight("40");
                responseDTO.setType("image");
                responseDTO.setValue("23");
                String url = configurationService.getProperty("dspace.ui.url");
                String url1 = url + "/assets/images/marker.png";
                responseDTO.setUrl(url1);
                finalMap.put(city, responseDTO);
                return responseDTO;
            }).collect(Collectors.toList());
            return finalMap;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrandingCommunityMap")
    public Map<String, TopViewDownloadSerchMapDTO> getTrandingCommunityMap(HttpServletRequest request,
                                                                           @Parameter(value = "dateType", required = false) Integer dateType,
                                                                           @Parameter(value = "top", required = false) Integer top,
                                                                           @Parameter(value = "type", required = false) String type,
                                                                           @Parameter(value = "title", required = false) String title,
                                                                           @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchMapDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        Map<String, TopViewDownloadSerchMapDTO> finalMap = new HashMap<>();
        try {
            List<Object[]> list = eventService.getTrandingCommunityMap(context, 256, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"), title);
            topViewDownloadSerchDTOS = list.stream().filter(d -> d != null).map(row -> {
                TopViewDownloadSerchMapDTO responseDTO = new TopViewDownloadSerchMapDTO();
                String viewcount = (row[3] != null ? row[3].toString() : "0");
                Tooltip tooltip = new Tooltip();
                responseDTO.setTooltip(tooltip);
                String lat = (row[1] != null ? row[1].toString() : "0");
                String lon = (row[2] != null ? row[2].toString() : "0");
                String city = (row[0] != null ? row[0].toString() : "Other");
                String content = "<strong class=\"country_name\">" + city + "</strong><br/>\n" +
                        "                    <span class=\"support3lbl\">Views: " + viewcount + "</span>";
                tooltip.setContent(content);
                responseDTO.setCity(city);
                responseDTO.setLongitude(lon);
                responseDTO.setLatitude(lat);
                responseDTO.setWidth("12");
                responseDTO.setHeight("40");
                responseDTO.setType("image");
                responseDTO.setValue("23");
                String url = configurationService.getProperty("dspace.ui.url");
                String url1 = url + "/assets/images/marker.png";
                responseDTO.setUrl(url1);
                finalMap.put(city, responseDTO);
                return responseDTO;
            }).collect(Collectors.toList());
            return finalMap;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrandingCommunityMapArea")
    public Map<String, TopViewDownloadSerchMapAreaDTO> getTrandingCommunityMapArea(HttpServletRequest request,
                                                                                   @Parameter(value = "dateType", required = false) Integer dateType,
                                                                                   @Parameter(value = "top", required = false) Integer top,
                                                                                   @Parameter(value = "type", required = false) String type,
                                                                                   @Parameter(value = "title", required = false) String title,
                                                                                   @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchMapAreaDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        Map<String, TopViewDownloadSerchMapAreaDTO> map = new HashMap<>();
        try {
            List<Object[]> list = eventService.getTrandingCommunityMapArea(context, 256, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"), title);
            Map<String, TopViewDownloadSerchMapAreaDTO> finalMap = map;
            topViewDownloadSerchDTOS = list.stream().filter(d -> d != null).map(row -> {
                TopViewDownloadSerchMapAreaDTO responseDTO = new TopViewDownloadSerchMapAreaDTO();
                String countrys = (row[0] != null ? row[0].toString() : "Other");
                String viewcount = (row[1] != null ? row[1].toString() : "0");
                Tooltip tooltip = new Tooltip();
                String content = "<strong class=\"country_name\">" + countrys + "</strong><br/>\n" +
                        "                    <span class=\"support3lbl\">Views: " + viewcount + "</span>";
                tooltip.setContent(content);
                responseDTO.setTooltip(tooltip);
                responseDTO.setValue(Integer.parseInt(viewcount));
                finalMap.put(CountryMap.getShortName(countrys), responseDTO);
                return responseDTO;
            }).collect(Collectors.toList());
            return map;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }

    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrandingSearchHites")
    public Map<String, Integer> getTrandingSearchHites(HttpServletRequest request,
                                                       @Parameter(value = "dateType", required = false) Integer dateType,
                                                       @Parameter(value = "top", required = false) Integer top,
                                                       @Parameter(value = "type", required = false) String type,
                                                       @Parameter(value = "title", required = false) String title,
                                                       @Parameter(value = "country", required = false) String country,
                                                       @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        Map<String, Integer> maps = new HashMap<>();
        try {
            Integer totalhint = eventService.getHintByAction(context, 1024, dateType, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, title);
            maps.put("totalhits", totalhint != null ? totalhint : Integer.valueOf(0));
            return maps;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }
    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewDownloadserchMapArea")
    public Map<String, TopViewDownloadSerchMapAreaDTO> getTopViewDownloadserchMapArea(HttpServletRequest request,
                                                                                      @Parameter(value = "dateType", required = false) Integer dateType,
                                                                                      @Parameter(value = "top", required = false) Integer top,
                                                                                      @Parameter(value = "type", required = false) String type,
                                                                                      @Parameter(value = "country", required = false) String country,
                                                                                      @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchMapAreaDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        Map<String, TopViewDownloadSerchMapAreaDTO> map = new HashMap<>();
        try {
            if (country != null) {
                Map<String, TopViewDownloadSerchMapAreaDTO> finalMap = map;
                TopViewDownloadSerchMapAreaDTO responseDTO = new TopViewDownloadSerchMapAreaDTO();
                Integer v = eventService.countItemByDateTypeandCountry(context, 256, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
                Integer d = eventService.countItemByDateTypeandCountry(context, 4096, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
                Integer s = eventService.countItemByDateTypeandCountry(context, 1024, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, country);
                Tooltip tooltip = new Tooltip();
                String content = "<strong class=\"country_name\">" + country + "</strong><br/>\n" +
                        "                    <span class=\"support3lbl\">Views: " + v + "</span><br/>\n" +
                        "                    <span class=\"support3lbl\">Downloads: " + d + "</span><br/>\n" +
                        "                    <span class=\"support3lbl\">Searches: " + s + "</span>";
                tooltip.setContent(content);
                responseDTO.setTooltip(tooltip);
                responseDTO.setValue(v);

                finalMap.put(CountryMap.getShortName(country), responseDTO);
                return finalMap;
            }


            List<String> list = eventService.getTopViewItemCountByCountry(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);


            Map<String, TopViewDownloadSerchMapAreaDTO> finalMap = map;

            topViewDownloadSerchDTOS = list.stream().map(countrys -> {
                TopViewDownloadSerchMapAreaDTO responseDTO = new TopViewDownloadSerchMapAreaDTO();
                if (countrys != null) {
                    try {
                        Integer v = eventService.countItemByDateTypeandCountry(context, 256, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, countrys);
                        Integer d = eventService.countItemByDateTypeandCountry(context, 4096, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, countrys);
                        Integer s = eventService.countItemByDateTypeandCountry(context, 1024, dateType, type, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, countrys);
                        Tooltip tooltip = new Tooltip();
                        String content = "<strong class=\"country_name\">" + countrys + "</strong><br/>\n" +
                                "                    <span class=\"support3lbl\">Views: " + v + "</span><br/>\n" +
                                "                    <span class=\"support3lbl\">Downloads: " + d + "</span><br/>\n" +
                                "                    <span class=\"support3lbl\">Searches: " + s + "</span>";
                        tooltip.setContent(content);
                        responseDTO.setTooltip(tooltip);
                        responseDTO.setValue(v);
                        finalMap.put(CountryMap.getShortName(countrys), responseDTO);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return responseDTO;
                } else {
                    return null;
                }
            }).collect(Collectors.toList());
            return map;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }

    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrandingserchMapArea")
    public Map<String, TopViewDownloadSerchMapAreaDTO> getTrandingserchMapArea(HttpServletRequest request,
                                                                               @Parameter(value = "dateType", required = false) Integer dateType,
                                                                               @Parameter(value = "top", required = false) Integer top,
                                                                               @Parameter(value = "type", required = false) String type,
                                                                               @Parameter(value = "title", required = false) String title,
                                                                               @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchMapAreaDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        Map<String, TopViewDownloadSerchMapAreaDTO> map = new HashMap<>();
        try {
            List<Object[]> list = eventService.getTrandingserchMapArea(context, 1024, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"), title);
            Map<String, TopViewDownloadSerchMapAreaDTO> finalMap = map;
            topViewDownloadSerchDTOS = list.stream().filter(d -> d != null).map(row -> {
                TopViewDownloadSerchMapAreaDTO responseDTO = new TopViewDownloadSerchMapAreaDTO();
                String countrys = (row[0] != null ? row[0].toString() : "Other");
                String searchcount = (row[1] != null ? row[1].toString() : "0");
                Tooltip tooltip = new Tooltip();
                String content = "<strong class=\"country_name\">" + countrys + "</strong><br/>\n" +
                        "                    <span class=\"support3lbl\">Searches: " + searchcount + "</span>";
                tooltip.setContent(content);
                responseDTO.setTooltip(tooltip);
                responseDTO.setValue(Integer.parseInt(searchcount));
                finalMap.put(CountryMap.getShortName(countrys), responseDTO);
                return responseDTO;
            }).collect(Collectors.toList());
            return map;
        } catch (Exception e) {
            e.printStackTrace();
            return new HashMap<>();
        }

    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewDownloadserch")
    public List<TopViewDownloadSerchDTO> getTopViewDownloadserch(HttpServletRequest request,
                                                                 @Parameter(value = "dateType", required = false) Integer dateType,
                                                                 @Parameter(value = "top", required = false) Integer top,
                                                                 @Parameter(value = "type", required = false) String type,
                                                                 @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        List<TopViewDownloadSerchDTO> topViewDownloadSerchDTOS = new ArrayList<>();
        try {
            final int[] view = {0};
            final int[] download = {0};
            final int[] search = {0};
            List<Object[]> list = eventService.getTopViewandserchCountByCountryName(context, 256, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            topViewDownloadSerchDTOS = list.stream().map(row -> {
                TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
                String v = (row[1] != null ? row[1].toString() : "0");
                String d = (row[2] != null ? row[2].toString() : "0");
                String s = (row[3] != null ? row[3].toString() : "0");
                view[0] = view[0] + Integer.parseInt(v);
                download[0] = download[0] + Integer.parseInt(d);
                search[0] = search[0] + Integer.parseInt(s);
                responseDTO.setContry(row[0] != null ? row[0].toString() : "Other");
                responseDTO.setView(row[1] != null ? row[1].toString() : "0");
                responseDTO.setDownload(row[2] != null ? row[2].toString() : "0");
                responseDTO.setSearch(row[3] != null ? row[3].toString() : "0");
                return responseDTO;
            }).collect(Collectors.toList());
            TopViewDownloadSerchDTO responseDTO = new TopViewDownloadSerchDTO();
            responseDTO.setContry("Total");
            responseDTO.setView(String.valueOf(view[0]));
            responseDTO.setDownload(String.valueOf(download[0]));
            responseDTO.setSearch(String.valueOf(search[0]));
            topViewDownloadSerchDTOS.add(responseDTO);
            return topViewDownloadSerchDTOS;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewItemCountByCountry")
    public List<MostViewBarchartDTO> getTopViewItemCountByCountry(HttpServletRequest request,
                                                                  @Parameter(value = "dateType", required = false) Integer dateType,
                                                                  @Parameter(value = "top", required = false) Integer top,
                                                                  @Parameter(value = "type", required = false) String type,
                                                                  @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        MostViewBarchartDTO responseDTO = null;
        List<MostViewBarchartDTO> topTenItemDTOS = new ArrayList<>();
        List<Series> series = null;
        Series serie = null;
        try {
            List<String> topViewItemCountByCountry = eventService.getTopViewItemCountByCountry(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            if (topViewItemCountByCountry != null) {
                for (String contry : topViewItemCountByCountry) {
                    responseDTO = new MostViewBarchartDTO();
                    responseDTO.setName(contry != null ? contry.toString() : "-");
                    List<Object[]> topViewItemCountByCountryName = eventService.getTopViewItemCountByCountryName(context, 256, dateType, top, contry, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
                    if (topViewItemCountByCountryName != null) {
                        series = new ArrayList<>();
                        for (int ii = 0; ii < topViewItemCountByCountryName.size(); ii++) {
                            Object[] rows = (Object[]) topViewItemCountByCountryName.get(ii);
                            if (rows[0] != null && rows[1] != null) {
                                serie = new Series();
                                serie.setName(convertToDate(rows[0].toString()));
                                serie.setValue(rows[1].toString());
                                series.add(serie);
                            }
                        }
                        responseDTO.setSeries(series);
                    }
                }
                topTenItemDTOS.add(responseDTO);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return topTenItemDTOS;
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewItemtrading")
    public List<MostViewBarchartDTO> getTopViewItemtrading(HttpServletRequest request,
                                                           @Parameter(value = "dateType", required = false) Integer dateType,
                                                           @Parameter(value = "top", required = false) Integer top,
                                                           @Parameter(value = "type", required = false) String type,
                                                           @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        List<MostViewBarchartDTO> mostViewBarchartDTOS = new ArrayList<>();
        try {
            Context context = getContext();
            List<String> uuidList = eventService.getTrendingTypesDaterange(context, top, dateType, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            for (String uuid : uuidList) {
                MostViewBarchartDTO responseDTO = new MostViewBarchartDTO();
                List<Object[]> trendingData = eventService.getTrendingTypesLineChart(context, 256, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, uuid);
                List<Series> series = trendingData.stream()
                        .filter(row -> row[0] != null && row[1] != null)
                        .map(row -> new Series(row[1].toString(), row[0].toString()))
                        .collect(Collectors.toList());

                if (uuid != null && series != null && series.size() != 0) {
                    responseDTO.setName(uuid);
                    responseDTO.setSeries(series);
                    mostViewBarchartDTOS.add(responseDTO);
                }
            }
        } catch (Exception e) {
            System.err.println("Error fetching trending types: " + e.getMessage());
        }
        return mostViewBarchartDTOS;

    }


    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTopViewItemCountByItem")
    public List<MostViewBarchartDTO> getTopViewItemCountByItem(HttpServletRequest request,
                                                               @Parameter(value = "dateType", required = false) Integer dateType,
                                                               @Parameter(value = "top", required = false) Integer top,
                                                               @Parameter(value = "type", required = false) String type,
                                                               @Parameter(value = "itemid", required = false) String itemid) throws Exception {
        Context context = getContext();
        MostViewBarchartDTO responseDTO = null;
        List<MostViewBarchartDTO> topTenItemDTOS = new ArrayList<>();
        List<Series> series = null;
        Series serie = null;
        try {
            List<Object[]> topViewItemCountItem = eventService.getTopViewItemCountByItemid(context, 256, dateType, top, UUID.fromString(itemid != null ? itemid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            if (topViewItemCountItem != null) {
                responseDTO = new MostViewBarchartDTO();
                responseDTO.setName("Item View");
                series = new ArrayList<>();
                for (int ii = 0; ii < topViewItemCountItem.size(); ii++) {
                    Object[] rows = (Object[]) topViewItemCountItem.get(ii);
                    if (rows[0] != null && rows[1] != null) {
                        serie = new Series();
                        serie.setName(convertToDate(rows[0].toString()));
                        serie.setValue(rows[1].toString());
                        series.add(serie);
                    }
                }
                responseDTO.setSeries(series);
            }
            topTenItemDTOS.add(responseDTO);
            List<Object[]> download = eventService.getTopViewItemCountByItemid(context, 1024, dateType, top, UUID.fromString(itemid != null ? itemid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"));
            if (download != null) {
                responseDTO = new MostViewBarchartDTO();
                responseDTO.setName("Attachment Download");
                series = new ArrayList<>();
                for (int ii = 0; ii < download.size(); ii++) {
                    Object[] rows = (Object[]) download.get(ii);
                    if (rows[0] != null && rows[1] != null) {
                        serie = new Series();
                        serie.setName(convertToDate(rows[0].toString()));
                        serie.setValue(rows[1].toString());
                        series.add(serie);
                    }
                }
                responseDTO.setSeries(series);
            }
            topTenItemDTOS.add(responseDTO);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return topTenItemDTOS;
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingCommunityLinechart")
    public MostViewBarchartDTO getTrendingCommunityLinechart(HttpServletRequest request,
                                                             @Parameter(value = "dateType", required = false) Integer dateType,
                                                             @Parameter(value = "top", required = false) Integer top,
                                                             @Parameter(value = "type", required = false) String type,
                                                             @Parameter(value = "title", required = false) String title,
                                                             @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        MostViewBarchartDTO responseDTO = new MostViewBarchartDTO();
        try {
            Context context = getContext();
            responseDTO.setName(title != null ? title : "View");
            List<Object[]> trendingCommunitydata = eventService.getTrendingCommunityLineChart(
                    context, 256, dateType, top, type != null ? type : null, title, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null);
            List<Series> series = trendingCommunitydata.stream()
                    .filter(rows -> rows[0] != null && rows[1] != null)
                    .map(rows -> new Series(rows[1].toString(), rows[0].toString()))
                    .collect(Collectors.toList());
            responseDTO.setSeries(series);
        } catch (Exception e) {
            System.err.println("Error processing community with ID  " + e.getMessage());
            // Optionally log or continue, depending on your error handling strategy
        }
        return responseDTO;

    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingCommunityCount")
    public Map<String, Integer> getTrendingCommunityCount(HttpServletRequest request,
                                                          @Parameter(value = "dateType", required = false) Integer dateType,
                                                          @Parameter(value = "top", required = false) Integer top,
                                                          @Parameter(value = "type", required = false) String type,
                                                          @Parameter(value = "title", required = false) String title,
                                                          @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        MostViewBarchartDTO responseDTO = new MostViewBarchartDTO();
        Map<String, Integer> maps = new HashMap<>();
        try {
            Context context = getContext();
            Integer totalhint = eventService.getTrendingCommunityhint(context, 256, dateType, top, type, UUID.fromString(collectionorcommunityid != null ? collectionorcommunityid : "fcfeaed4-d167-41e4-b1ea-ffed2d56df52"), title);
            maps.put("totalhits", totalhint != null ? totalhint : 0);
            return maps;
        } catch (Exception e) {
            System.err.println("Error processing community with ID  " + e.getMessage());
            // Optionally log or continue, depending on your error handling strategy
            return maps;
        }
    }

    @RequestMapping(method = {RequestMethod.GET, RequestMethod.HEAD}, value = "/getTrendingSearchesLinechart")
    public MostViewBarchartDTO getTrendingSearchesLinechart(HttpServletRequest request,
                                                            @Parameter(value = "dateType", required = false) Integer dateType,
                                                            @Parameter(value = "top", required = false) Integer top,
                                                            @Parameter(value = "type", required = false) String type,
                                                            @Parameter(value = "title", required = false) String title,
                                                            @Parameter(value = "collectionorcommunityid", required = false) String collectionorcommunityid) throws Exception {
        Context context = getContext();
        MostViewBarchartDTO responseDTO = new MostViewBarchartDTO();
        List<Series> series = new ArrayList<>();
        Series serie = null;
        responseDTO.setName(title != null ? title : "Search");
        try {
            List<Object[]> topViewItemCountByCountryName = eventService.getTrendingSearcheLineChart(context, 1024, dateType, top, type != null ? type : null, collectionorcommunityid != null ? UUID.fromString(collectionorcommunityid) : null, title);
            if (topViewItemCountByCountryName != null) {
                for (int ii = 0; ii < topViewItemCountByCountryName.size(); ii++) {
                    Object[] rows = (Object[]) topViewItemCountByCountryName.get(ii);
                    if (rows[0] != null && rows[1] != null) {
                        serie = new Series();
                        serie.setName(rows[0].toString());
                        serie.setValue(rows[1].toString());
                        series.add(serie);
                    }
                }
                responseDTO.setSeries(series);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return responseDTO;
    }

    public static String convertToDate(String dateTimeString) {
        // Define the patterns for input (optional milliseconds, two or three digits)
        DateTimeFormatter[] formatters = new DateTimeFormatter[]{
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SS"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS")
        };

        for (DateTimeFormatter formatter : formatters) {
            try {
                // Try parsing with each pattern
                LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, formatter);

                // Define the output format (yyyy-MM-dd - only date)
                DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

                // Format the LocalDateTime to the desired date-only format
                return dateTime.format(outputFormatter);
            } catch (DateTimeParseException ignored) {
                // Continue trying other patterns if parsing fails
            }
        }

        // If all patterns fail, print the error and return the original string
        return dateTimeString;
    }

    ///-------------------------end event code
}
