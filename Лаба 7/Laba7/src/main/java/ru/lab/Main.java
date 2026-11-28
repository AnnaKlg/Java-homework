package ru.lab;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ru.lab.model.Book;
import ru.lab.model.Visitor;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.List;

public class Main {

    // Подключение к H2 в памяти. DB_CLOSE_DELAY=-1 не дает базе очиститься между запросами
    private static final String DB_URL = "jdbc:h2:mem:study_db;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";

    public static void main(String[] args) {
        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            System.out.println("=== Подключение к СУБД H2 установлено ===");

            // Подготовка схемы и выполнение music-create.sql
            initMusicDatabase(connection);

            // Выполнение заданий 1–8
            task1GetAllMusic(connection);
            task2FilterMusic(connection);
            task3AddFavoriteMusic(connection, "Numb - Linkin Park");
            task4LoadDataFromJson(connection);
            task5SortBooksByYear(connection);
            task6BooksBefore2000(connection);
            task7AddMyselfAndBooks(connection);
            task8DropTables(connection);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Создание схемы study и выполнение скрипта music-create.sql
     */
    private static void initMusicDatabase(Connection conn) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE SCHEMA IF NOT EXISTS study;");

            InputStream is = Main.class.getClassLoader().getResourceAsStream("music-create.sql");
            if (is == null) {
                throw new RuntimeException("Файл music-create.sql не найден в resources!");
            }
            String sqlScript = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            stmt.execute(sqlScript);
        }
    }

    /**
     * № 1. Список музыкальных композиций
     */
    private static void task1GetAllMusic(Connection conn) throws SQLException {
        System.out.println("\n---1 Все музыкальные композиции ---");
        String sql = "SELECT id, name FROM study.music ORDER BY id";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%d. %s%n", rs.getInt("id"), rs.getString("name"));
            }
        }
    }

    /**
     * № 2. Фильтрация композиций (без букв 'm' и 't' без учёта регистра)
     */
    private static void task2FilterMusic(Connection conn) throws SQLException {
        System.out.println("\n---2 Композиции без букв 'm' и 't' ---");
        String sql = "SELECT id, name FROM study.music " +
                "WHERE LOWER(name) NOT LIKE '%m%' AND LOWER(name) NOT LIKE '%t%'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%d. %s%n", rs.getInt("id"), rs.getString("name"));
            }
        }
    }

    /**
     * № 3. Добавление любимой композиции через INSERT
     */
    private static void task3AddFavoriteMusic(Connection conn, String songName) throws SQLException {
        System.out.println("\n---3 Добавление композиции ---");
        int nextId = 1;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COALESCE(MAX(id), 0) + 1 FROM study.music")) {
            if (rs.next()) {
                nextId = rs.getInt(1);
            }
        }

        String insertSql = "INSERT INTO study.music (id, name) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
            pstmt.setInt(1, nextId);
            pstmt.setString(2, songName);
            int rows = pstmt.executeUpdate();
            System.out.printf("Добавлено строк: %d -> [%d. %s]%n", rows, nextId, songName);
        }
    }

    /**
     * № 4. Создание таблиц и загрузка уникальных данных из books.json
     */
    private static void task4LoadDataFromJson(Connection conn) throws Exception {
        System.out.println("\n--- 4 Загрузка данных из books.json ---");

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS visitors (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL,
                    surname VARCHAR(100) NOT NULL,
                    phone VARCHAR(30) NOT NULL,
                    subscribed BOOLEAN NOT NULL,
                    CONSTRAINT uq_visitor UNIQUE (name, surname, phone)
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS books (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(255) NOT NULL,
                    author VARCHAR(255) NOT NULL,
                    publishing_year INT NOT NULL,
                    isbn VARCHAR(20) NOT NULL UNIQUE,
                    publisher VARCHAR(255) NOT NULL
                );
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS visitor_books (
                    visitor_id INT NOT NULL,
                    book_id INT NOT NULL,
                    PRIMARY KEY (visitor_id, book_id),
                    FOREIGN KEY (visitor_id) REFERENCES visitors(id) ON DELETE CASCADE,
                    FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
                );
            """);
        }

        ObjectMapper mapper = new ObjectMapper();
        InputStream is = Main.class.getClassLoader().getResourceAsStream("books.json");
        if (is == null) {
            throw new RuntimeException("Файл books.json не найден в resources!");
        }
        List<Visitor> visitors = mapper.readValue(is, new TypeReference<>() {});

        for (Visitor v : visitors) {
            int visitorId = getOrCreateVisitor(conn, v);
            if (v.getFavoriteBooks() != null) {
                for (Book b : v.getFavoriteBooks()) {
                    int bookId = getOrCreateBook(conn, b);
                    linkVisitorAndBook(conn, visitorId, bookId);
                }
            }
        }

        try (Statement stmt = conn.createStatement()) {
            ResultSet rsV = stmt.executeQuery("SELECT COUNT(*) FROM visitors");
            rsV.next();
            int visitorsCount = rsV.getInt(1);

            ResultSet rsB = stmt.executeQuery("SELECT COUNT(*) FROM books");
            rsB.next();
            int booksCount = rsB.getInt(1);

            System.out.printf("Успешно загружено уникальных посетителей: %d, уникальных книг: %d%n",
                    visitorsCount, booksCount);
        }
    }

    private static int getOrCreateVisitor(Connection conn, Visitor v) throws SQLException {
        String selectSql = "SELECT id FROM visitors WHERE name = ? AND surname = ? AND phone = ?";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, v.getName());
            ps.setString(2, v.getSurname());
            ps.setString(3, v.getPhone());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        String insertSql = "INSERT INTO visitors (name, surname, phone, subscribed) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getName());
            ps.setString(2, v.getSurname());
            ps.setString(3, v.getPhone());
            ps.setBoolean(4, v.isSubscribed());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static int getOrCreateBook(Connection conn, Book b) throws SQLException {
        String selectSql = "SELECT id FROM books WHERE isbn = ?";
        try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
            ps.setString(1, b.getIsbn());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }

        String insertSql = "INSERT INTO books (name, author, publishing_year, isbn, publisher) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getName());
            ps.setString(2, b.getAuthor());
            ps.setInt(3, b.getPublishingYear());
            ps.setString(4, b.getIsbn());
            ps.setString(5, b.getPublisher());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static void linkVisitorAndBook(Connection conn, int visitorId, int bookId) throws SQLException {
        String checkSql = "SELECT 1 FROM visitor_books WHERE visitor_id = ? AND book_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setInt(1, visitorId);
            ps.setInt(2, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return;
            }
        }

        String insertSql = "INSERT INTO visitor_books (visitor_id, book_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
            ps.setInt(1, visitorId);
            ps.setInt(2, bookId);
            ps.executeUpdate();
        }
    }

    /**
     * № 5. Сортировка книг по году издания (ORDER BY на стороне БД)
     */
    private static void task5SortBooksByYear(Connection conn) throws SQLException {
        System.out.println("\n---5 сортировка книг по году издания ---");
        String sql = "SELECT publishing_year, name, author, isbn FROM books ORDER BY publishing_year ASC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("[%d] \"%s\" — %s (ISBN: %s)%n",
                        rs.getInt("publishing_year"),
                        rs.getString("name"),
                        rs.getString("author"),
                        rs.getString("isbn"));
            }
        }
    }

    /**
     * № 6. Книги, изданные до 2000 года (WHERE publishing_year < 2000)
     */
    private static void task6BooksBefore2000(Connection conn) throws SQLException {
        System.out.println("\n--- Задание № 6: Книги, изданные до 2000 года ---");
        String sql = "SELECT publishing_year, name, author FROM books WHERE publishing_year < 2000 ORDER BY publishing_year ASC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("[%d] \"%s\" — %s%n",
                        rs.getInt("publishing_year"),
                        rs.getString("name"),
                        rs.getString("author"));
            }
        }
    }

    /**
     * № 7. Добавление информации о себе и своих любимых книгах, чтение и вывод
     */
    private static void task7AddMyselfAndBooks(Connection conn) throws SQLException {
        System.out.println("\n---7 информации о себе и любимых книгах ---");

        Visitor me = new Visitor();
        me.setName("Анна Евгеньевна");
        me.setSurname("Колегова");
        me.setPhone("83947538475");
        me.setSubscribed(true);

        Book myBook1 = new Book();
        myBook1.setName("Спешить любить");
        myBook1.setAuthor("Николас Спаркс");
        myBook1.setPublishingYear(1999);
        myBook1.setIsbn("9785171183455");
        myBook1.setPublisher("АСТ");

        Book myBook2 = new Book();
        myBook2.setName("1984");
        myBook2.setAuthor("George Orwell");
        myBook2.setPublishingYear(1949);
        myBook2.setIsbn("0451534852");
        myBook2.setPublisher("Signet Classics");

        int myId = getOrCreateVisitor(conn, me);
        int b1Id = getOrCreateBook(conn, myBook1);
        int b2Id = getOrCreateBook(conn, myBook2);

        linkVisitorAndBook(conn, myId, b1Id);
        linkVisitorAndBook(conn, myId, b2Id);

        String query = """
            SELECT v.name AS v_name, v.surname, v.phone, v.subscribed,
                   b.name AS b_name, b.author, b.publishing_year, b.isbn
            FROM visitors v
            JOIN visitor_books vb ON v.id = vb.visitor_id
            JOIN books b ON vb.book_id = b.id
            WHERE v.id = ?
        """;

        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, myId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean headerPrinted = false;
                while (rs.next()) {
                    if (!headerPrinted) {
                        System.out.printf("Посетитель: %s %s (тел: %s, подписка: %b)%nЛюбимые книги:%n",
                                rs.getString("v_name"),
                                rs.getString("surname"),
                                rs.getString("phone"),
                                rs.getBoolean("subscribed"));
                        headerPrinted = true;
                    }
                    System.out.printf("  - \"%s\" (%s, %d г., ISBN: %s)%n",
                            rs.getString("b_name"),
                            rs.getString("author"),
                            rs.getInt("publishing_year"),
                            rs.getString("isbn"));
                }
            }
        }
    }

    /**
     * № 8. Удаление созданных таблиц посетителей и книг с помощью DROP TABLE
     */
    private static void task8DropTables(Connection conn) throws SQLException {
        System.out.println("\n---8 Удаление таблиц ---");
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS visitor_books;");
            stmt.execute("DROP TABLE IF EXISTS books;");
            stmt.execute("DROP TABLE IF EXISTS visitors;");
            System.out.println("Таблицы visitor_books, books и visitors успешно удалены.");
        }
    }
}
