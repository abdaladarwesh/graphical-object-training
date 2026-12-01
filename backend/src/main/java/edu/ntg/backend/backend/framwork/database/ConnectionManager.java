package edu.ntg.backend.backend.framwork.database;

import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ConnectionManager {

    private List<NTGConnection> connectionPool = new ArrayList<>();

    public NTGConnection getConnection() {
        synchronized (connectionPool) {
            if (!connectionPool.isEmpty()) {
                NTGConnection ntgConnection = connectionPool.get(0);
                connectionPool.remove(0);
                return ntgConnection;
            }
        }
        try {
            Connection connection = DriverManager.getConnection("jdbc:postgresql://localhost:5432/postgres", "postgres", "postgres123");
            return new NTGConnection().setConnection(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void freeResources(NTGConnection conn) {
        try {
            if (conn != null) {
                if (conn.getStatement() != null) {
                    conn.getStatement().close();
                    connectionPool.add(conn);
            }
        }
        } catch (SQLException e) {
            System.out.println("Exception happened " + e.getMessage());
        }
    }

}
