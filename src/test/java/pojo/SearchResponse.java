package pojo;


import java.util.List;

public class SearchResponse {
	private int numFound;
    private int start;
    private boolean numFoundExact;
    private int num_found;
    private String documentation_url;
    private String q;
    private Integer offset; // nullable
    private List<Docs> docs;


    public int getNumFound() {
		return numFound;
	}
	public void setNumFound(int numFound) {
		this.numFound = numFound;
	}
	public int getStart() {
		return start;
	}
	public void setStart(int start) {
		this.start = start;
	}
	public boolean isNumFoundExact() {
		return numFoundExact;
	}
	public void setNumFoundExact(boolean numFoundExact) {
		this.numFoundExact = numFoundExact;
	}
	public int getNum_found() {
		return num_found;
	}
	public void setNum_found(int num_found) {
		this.num_found = num_found;
	}
	public String getDocumentation_url() {
		return documentation_url;
	}
	public void setDocumentation_url(String documentation_url) {
		this.documentation_url = documentation_url;
	}
	public String getQ() {
		return q;
	}
	public void setQ(String q) {
		this.q = q;
	}
	public Integer getOffset() {
		return offset;
	}
	public void setOffset(Integer offset) {
		this.offset = offset;
	}
	public List<Docs> getDocs() {
		return docs;
	}
	public void setDocs(List<Docs> docs) {
		this.docs = docs;
	}
	
   
}