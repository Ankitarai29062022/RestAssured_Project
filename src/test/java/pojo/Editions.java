package pojo;

import java.util.List;
//Editions object inside each doc
public class Editions {
 private int numFound;
 private int start;
 private boolean numFoundExact;
 private List<EditionDoc> docs;

 public int getNumFound() { return numFound; }
 public void setNumFound(int numFound) { this.numFound = numFound; }

 public int getStart() { return start; }
 public void setStart(int start) { this.start = start; }

 public boolean isNumFoundExact() { return numFoundExact; }
 public void setNumFoundExact(boolean numFoundExact) { this.numFoundExact = numFoundExact; }

 public List<EditionDoc> getDocs() { return docs; }
 public void setDocs(List<EditionDoc> docs) { this.docs = docs; }
}