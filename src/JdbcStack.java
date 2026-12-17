import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * A database-backed integer stack using standard JDBC.
 *
 * Configure STACK_DB_URL with a MySQL URL such as
 * jdbc:mysql://localhost:3306/stack_db or a PostgreSQL URL such as
 * jdbc:postgresql://localhost:5432/stack_db. The matching JDBC driver
 * must be on the application's classpath. Set STACK_DB_USER and
 * STACK_DB_PASSWORD for databases that require authentication.
 */
public class JdbcStack implements AutoCloseable {

    private static final String TABLE_NAME = "stack_items";
    private final Connection connection;

    public JdbcStack(String url, String user, String password) throws SQLException {
        connection = DriverManager.getConnection(url, user, password);
        try {
            connection.setAutoCommit(false);
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
                    "position INTEGER PRIMARY KEY, " +
                    "stack_value INTEGER NOT NULL)"
                );
            }
            connection.commit();
        } catch (SQLException e) {
            try {
                connection.close();
            } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    /** Adds a value to the persistent stack. */
    public synchronized void push(int value) throws SQLException {
        inTransaction(() -> {
            int position = -1;
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                     "SELECT MAX(position) FROM " + TABLE_NAME)) {
                if (result.next()) {
                    position = result.getInt(1);
                    if (result.wasNull()) {
                        position = -1;
                    }
                }
            }

            int nextPosition = Math.addExact(position, 1);
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO " + TABLE_NAME + " (position, stack_value) VALUES (?, ?)")) {
                statement.setInt(1, nextPosition);
                statement.setInt(2, value);
                statement.executeUpdate();
            }
            return null;
        });
    }

    /** Removes and returns the top value, or throws if the stack is empty. */
    public synchronized int pop() throws SQLException {
        return inTransaction(() -> {
            int position;
            int value;
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                     "SELECT position, stack_value FROM " + TABLE_NAME +
                     " ORDER BY position DESC")) {
                if (!result.next()) {
                    throw new IllegalStateException("Stack underflow: database stack is empty.");
                }
                position = result.getInt("position");
                value = result.getInt("stack_value");
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM " + TABLE_NAME + " WHERE position = ?")) {
                statement.setInt(1, position);
                statement.executeUpdate();
            }
            return value;
        });
    }

    /** Returns the top value without removing it, or throws if empty. */
    public synchronized int peek() throws SQLException {
        return inTransaction(() -> {
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                     "SELECT stack_value FROM " + TABLE_NAME +
                     " ORDER BY position DESC")) {
                if (!result.next()) {
                    throw new IllegalStateException("Stack is empty.");
                }
                return result.getInt("stack_value");
            }
        });
    }

    /** Returns the number of stored values. */
    public synchronized int size() throws SQLException {
        return inTransaction(() -> {
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                     "SELECT COUNT(*) FROM " + TABLE_NAME)) {
                result.next();
                return result.getInt(1);
            }
        });
    }

    /** Returns whether the persistent stack contains no values. */
    public synchronized boolean isEmpty() throws SQLException {
        return size() == 0;
    }

    /** Removes every value from the persistent stack. */
    public synchronized void clear() throws SQLException {
        inTransaction(() -> {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("DELETE FROM " + TABLE_NAME);
            }
            return null;
        });
    }

    private <T> T inTransaction(SqlWork<T> work) throws SQLException {
        try {
            T result = work.execute();
            connection.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            try {
                connection.rollback();
            } catch (SQLException rollbackError) {
                e.addSuppressed(rollbackError);
            }
            throw e;
        }
    }

    @Override
    public synchronized void close() throws SQLException {
        connection.close();
    }

    private interface SqlWork<T> {
        T execute() throws SQLException;
    }
}
