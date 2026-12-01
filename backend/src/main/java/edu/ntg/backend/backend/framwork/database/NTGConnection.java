package edu.ntg.backend.backend.framwork.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class NTGConnection {
    private Connection connection;
    private Statement statement;

    public NTGConnection setConnection(Connection connection) {
        this.connection = connection;
        return this;
    }

    public Connection getConnection() {
        return connection;
    }

    public Statement getStatement() throws SQLException {
        this.statement = connection.createStatement();
        return statement;
    }
}
