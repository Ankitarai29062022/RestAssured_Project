package pojo;

import java.util.List;

//Each edition entry inside editions.docs
public class EditionDoc {
 private String key;
 private String title;
 private List<String> language; // languages are usually an array in OpenLibrary
 private String ebook_access;



 public String getKey() { return key; }
 public void setKey(String key) { this.key = key; }

 public String getTitle() { return title; }
 public void setTitle(String title) { this.title = title; }
 
 public List<String> getLanguage() { return language; }
 public void setLanguage(List<String> language) { this.language = language; }
 public String getEbook_access() { return ebook_access; }
 public void setEbook_access(String ebook_access) { this.ebook_access = ebook_access; }
}



