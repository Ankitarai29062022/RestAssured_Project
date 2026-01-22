package pojo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true) // ignore extra fields like subtitle, publisher, etc.
public class Docs {

    @JsonProperty("author_key")
    private List<String> authorKey;

    @JsonProperty("author_name")
    private List<String> authorName;

    @JsonProperty("cover_edition_key")
    private String coverEditionKey;

    @JsonProperty("cover_i")
    private int coverI;

    @JsonProperty("ebook_access")
    private String ebookAccess;

    @JsonProperty("edition_count")
    private int editionCount;

    @JsonProperty("first_publish_year")
    private int firstPublishYear;

    @JsonProperty("has_fulltext")
    private boolean hasFulltext;

    private List<String> ia;

    @JsonProperty("ia_collection")
    private List<String> iaCollection;

    private String key;
    private List<String> language;

    @JsonProperty("lending_edition_s")
    private String lendingEditionS;

    @JsonProperty("lending_identifier_s")
    private String lendingIdentifierS;

    @JsonProperty("public_scan_b")
    private boolean publicScanB;

    private String title;
    private Editions editions;


    // Getters and Setters
    public List<String> getAuthorKey() {
        return authorKey;
    }

    public void setAuthorKey(List<String> authorKey) {
        this.authorKey = authorKey;
    }

    public List<String> getAuthorName() {
        return authorName;
    }

    public void setAuthorName(List<String> authorName) {
        this.authorName = authorName;
    }

    public String getCoverEditionKey() {
        return coverEditionKey;
    }

    public void setCoverEditionKey(String coverEditionKey) {
        this.coverEditionKey = coverEditionKey;
    }

    public int getCoverI() {
        return coverI;
    }

    public void setCoverI(int coverI) {
        this.coverI = coverI;
    }

    public String getEbookAccess() {
        return ebookAccess;
    }

    public void setEbookAccess(String ebookAccess) {
        this.ebookAccess = ebookAccess;
    }

    public int getEditionCount() {
        return editionCount;
    }

    public void setEditionCount(int editionCount) {
        this.editionCount = editionCount;
    }

    public int getFirstPublishYear() {
        return firstPublishYear;
    }

    public void setFirstPublishYear(int firstPublishYear) {
        this.firstPublishYear = firstPublishYear;
    }

    public boolean isHasFulltext() {
        return hasFulltext;
    }

    public void setHasFulltext(boolean hasFulltext) {
        this.hasFulltext = hasFulltext;
    }

    public List<String> getIa() {
        return ia;
    }

    public void setIa(List<String> ia) {
        this.ia = ia;
    }

    public List<String> getIaCollection() {
        return iaCollection;
    }

    public void setIaCollection(List<String> iaCollection) {
        this.iaCollection = iaCollection;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public List<String> getLanguage() {
        return language;
    }

    public void setLanguage(List<String> language) {
        this.language = language;
    }

    public String getLendingEditionS() {
        return lendingEditionS;
    }

    public void setLendingEditionS(String lendingEditionS) {
        this.lendingEditionS = lendingEditionS;
    }

    public String getLendingIdentifierS() {
        return lendingIdentifierS;
    }

    public void setLendingIdentifierS(String lendingIdentifierS) {
        this.lendingIdentifierS = lendingIdentifierS;
    }

    public boolean isPublicScanB() {
        return publicScanB;
    }

    public void setPublicScanB(boolean publicScanB) {
        this.publicScanB = publicScanB;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
    public Editions getEditions() { return editions; }
    public void setEditions(Editions editions) { this.editions = editions; }


}