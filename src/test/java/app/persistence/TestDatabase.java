package app.persistence;

import org.junit.jupiter.api.AfterAll;
import app.services.OrderService;
import app.services.mail.SendGridEmailSender;
import app.services.UserService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.fail;

public class TestDatabase {

    private static final String USER = "postgres";
    private static final String PASSWORD = "postgres";
    private static final String URL = "jdbc:postgresql://localhost:5432/%s?currentSchema=test";
    private static final String DB = "carport";

    protected static final String TEST_PASSWORD = "test1234";

    protected static ConnectionPool connectionPool;
    protected static MaterialMapper materialMapper;
    protected static OrderItemMapper orderItemMapper;
    protected static OrderMapper orderMapper;
    protected static UserMapper userMapper;
    protected static OrderService orderService;
    protected static UserService userService;


    @BeforeAll
    static void setUpClass() {
        connectionPool = new ConnectionPool(USER, PASSWORD, URL, DB);
        materialMapper = new MaterialMapper(connectionPool);
        orderItemMapper = new OrderItemMapper(connectionPool);
        orderMapper = new OrderMapper(connectionPool);
        userMapper = new UserMapper(connectionPool);
        // No test calls the mail methods, so no real mails are sent
        orderService = new OrderService(connectionPool, userMapper, orderMapper,
                materialMapper, orderItemMapper, new SendGridEmailSender());
        userService = new UserService(connectionPool, userMapper);

        createTables();
    }

    // The tables are only created once per test class
    private static void createTables() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            stmt.execute("CREATE SCHEMA IF NOT EXISTS test");
            stmt.execute("DROP TABLE IF EXISTS test.order_item, test.orders, test.material, test.status, test.users CASCADE");

            stmt.execute("""
                    CREATE TABLE users (
                        user_id       serial        PRIMARY KEY,
                        name          varchar(100)  NOT NULL,
                        email         varchar(100)  NOT NULL UNIQUE,
                        phone_number  varchar(20)   NOT NULL,
                        address       varchar(200)  NOT NULL,
                        password_hash varchar(100)  NOT NULL,
                        is_admin      boolean       NOT NULL DEFAULT false
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE status (
                        status_id serial       PRIMARY KEY,
                        name      varchar(30)  NOT NULL UNIQUE
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE material (
                        material_id serial         PRIMARY KEY,
                        item_number varchar(20)    NOT NULL UNIQUE,
                        name        varchar(100)   NOT NULL,
                        unit        varchar(10)    NOT NULL,
                        price       numeric(10,2)  NOT NULL
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE orders (
                        order_id    serial         PRIMARY KEY,
                        user_id     int            NOT NULL REFERENCES users (user_id),
                        width       int            NOT NULL,
                        length      int            NOT NULL,
                        height      int            NOT NULL,
                        shed_width  int,
                        shed_length int,
                        comment     text,
                        status_id   int            NOT NULL REFERENCES status (status_id),
                        cost_price  numeric(10,2),
                        sales_price numeric(10,2),
                        created_at  timestamp      NOT NULL DEFAULT now()
                    )
                    """);
            stmt.execute("""
                    CREATE TABLE order_item (
                        item_id     serial        PRIMARY KEY,
                        order_id    int           NOT NULL REFERENCES orders (order_id) ON DELETE CASCADE,
                        material_id int           NOT NULL REFERENCES material (material_id),
                        length      int,
                        quantity    int           NOT NULL,
                        description varchar(200)
                    )
                    """);


        } catch (SQLException e) {
            fail("Could not create the test tables: " + e.getMessage());
        }
    }

    @BeforeEach
    void setUp() {
        try (Connection connection = connectionPool.getConnection();
             Statement stmt = connection.createStatement()) {

            // Start the ids from 1 again, so the tests know which id a new row gets
            stmt.execute("TRUNCATE test.order_item, test.orders, test.material, test.status, test.users RESTART IDENTITY");

            stmt.execute("""
                    INSERT INTO status (name) VALUES
                        ('Forespørgsel'),
                        ('Tilbud sendt'),
                        ('Betalt')
                    """);

            stmt.execute("""
                    INSERT INTO material (item_number, name, unit, price) VALUES
                        ('1001', '97x97 mm trykimp. stolpe',        'm',   45.00),
                        ('1002', '45x195 mm spærtræ ubh.',          'm',   40.00),
                        ('1003', '25x200 mm trykimp. brædt',        'm',   35.00),
                        ('1004', '25x125 mm trykimp. brædt',        'm',   25.00),
                        ('1005', '19x100 mm trykimp. brædt',        'm',   15.00),
                        ('1006', 'Plastmo Ecolite blåtonet', 'stk', 350.00),
                        ('1007', 'Plastmo Ecolite blåtonet', 'stk', 210.00)
                    """);

            stmt.execute("""
                    INSERT INTO users (name, email, phone_number, address, password_hash, is_admin) VALUES
                        ('Test Kunde',  'kunde@test.dk',   '12345678', 'Testvej 1, 2800 Lyngby',      '$2a$10$39ruK5CW6Z.F.6tokjNCsuv1SfRNZLu4Cjqiw368c9oGE0Gfa3D6a', false),
                        ('Test Sælger', 'saelger@test.dk', '87654321', 'Lyshøjvej 14, 3650 Ølstykke', '$2a$10$39ruK5CW6Z.F.6tokjNCsuv1SfRNZLu4Cjqiw368c9oGE0Gfa3D6a', true)
                    """);

            stmt.execute("""
                    INSERT INTO orders (user_id, width, length, height, shed_width, shed_length, comment, status_id, cost_price, sales_price) VALUES
                        (1, 600, 780, 230, NULL, NULL, 'Skal stå op ad huset', 1, 11148.00, NULL),
                        (1, 360, 540, 220, 300,  210,  NULL,                   2,  6543.50, 9815.25),
                        (1, 300, 480, 220, NULL, NULL, NULL,                   3,  5343.00, 7995.00)
                    """);

        } catch (SQLException e) {
            fail("Database setup failed: " + e.getMessage());
        }
    }

    // Each test class makes its own pool, so we close it again
    @AfterAll
    static void tearDownClass() {
        if (connectionPool != null) {
            connectionPool.close();
        }
    }
}