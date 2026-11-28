public class Book {
    private String title, author, genre;
    private int year;
    public Book(String title, String author, int year, String genre) {
        this.title=title; this.author=author; this.year=year; this.genre=genre;
    }
    public String getTitle(){ return title; }
    public String getAuthor(){ return author; }
    public String toFileString(){ return title+";"+author+";"+year+";"+genre; }
    public void print(){
        System.out.println(title+" | "+author+" | "+year+" | "+genre);
    }
}
