import java.io.*;
import java.nio.file.*;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class Main {
    private static final Path FILE=Path.of("data","library.txt");
    private static final Scanner in=new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Files.createDirectories(FILE.getParent());
            fileExample();
            menu();
        } catch(IOException e) {
            System.out.println("Ошибка работы с файлом: "+e.getMessage());
        }
    }

    private static void fileExample() throws IOException {
        Path path=Path.of("data","example.txt");
        Files.writeString(path,"Первая строка\nВторая строка\n");
        System.out.println("Содержимое файла:\n"+Files.readString(path));
        Files.writeString(path,"Третья строка\nЧетвертая строка\n",
                StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        System.out.println("Чтение построчно:");
        try(BufferedReader reader=Files.newBufferedReader(path)) {
            String line;
            while((line=reader.readLine())!=null) System.out.println(line);
        }
    }

    private static void menu() throws IOException {
        while(true) {
            System.out.println("\n1. Добавить книгу\n2. Показать книги\n3. Удалить книгу\n4. Поиск по автору\n5. Выход");
            System.out.print("Выберите действие: ");
            String choice=in.nextLine();
            if(choice.equals("1")) addBook();
            else if(choice.equals("2")) showBooks();
            else if(choice.equals("3")) deleteBook();
            else if(choice.equals("4")) searchAuthor();
            else if(choice.equals("5")) return;
            else System.out.println("Неверный пункт.");
        }
    }

    private static void addBook() throws IOException {
        System.out.print("Название: "); String title=in.nextLine().trim();
        System.out.print("Автор: "); String author=in.nextLine().trim();
        System.out.print("Год: "); int year;
        try { year=Integer.parseInt(in.nextLine()); }
        catch(NumberFormatException e) { System.out.println("Некорректный год."); return; }
        System.out.print("Жанр: "); String genre=in.nextLine().trim();
        if(title.isEmpty()||author.isEmpty()||genre.isEmpty()||title.contains(";")||author.contains(";")||genre.contains(";")||year<=0) {
            System.out.println("Проверьте поля. Они не должны быть пустыми или содержать ;"); return;
        }
        Files.writeString(FILE,new Book(title,author,year,genre).toFileString()+System.lineSeparator(),
                StandardOpenOption.CREATE,StandardOpenOption.APPEND);
        System.out.println("Книга добавлена.");
    }

    private static List<Book> readBooks() throws IOException {
        List<Book> list=new ArrayList<>();
        if(!Files.exists(FILE)) return list;
        try(BufferedReader r=Files.newBufferedReader(FILE)) {
            String line;
            while((line=r.readLine())!=null) {
                String[] a=line.split(";",-1);
                if(a.length==4) try { list.add(new Book(a[0],a[1],Integer.parseInt(a[2]),a[3])); }
                catch(NumberFormatException ignored) {}
            }
        }
        return list;
    }

    private static void showBooks() throws IOException {
        List<Book> list=readBooks();
        if(list.isEmpty()) System.out.println("Библиотека пуста.");
        for(Book b:list) b.print();
    }

    private static void deleteBook() throws IOException {
        System.out.print("Название для удаления: "); String title=in.nextLine().trim();
        List<Book> books=readBooks(), kept=new ArrayList<>();
        int count=0;
        for(Book b:books) {
            if(b.getTitle().equals(title)) count++; else kept.add(b);
        }
        if(count==0) { System.out.println("Книга не найдена."); return; }
        System.out.println("Найдено "+count+" совпадений. Удалить все? (да/нет)");
        if(in.nextLine().equalsIgnoreCase("да")) {
            List<String> lines=new ArrayList<>();
            for(Book b:kept) lines.add(b.toFileString());
            Files.write(FILE,lines);
            System.out.println("Удалено: "+count);
        } else System.out.println("Удаление отменено.");
    }

    private static void searchAuthor() throws IOException {
        System.out.print("Автор: "); String author=in.nextLine().trim().toLowerCase();
        int count=0;
        for(Book b:readBooks()) if(b.getAuthor().toLowerCase().contains(author)) { b.print(); count++; }
        if(count==0) System.out.println("Совпадений нет.");
    }
}
