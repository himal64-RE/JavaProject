package com.example.pms.dao;

import com.example.pms.util.DatabaseConnection;
import java.sql.Connection;

/**
 * Abstract base class shared by all DAO classes.

 */
public abstract class BaseDAO {

    /**
     * Returns a live database connection.
     * All subclasses call this instead of DatabaseConnection directly.
     */
    protected Connection getConnection() {
        return DatabaseConnection.getConnection();
    }

    /**
     * Quick check used before any DB operation.
     * Returns false if the database is unreachable.
     */
    protected boolean isConnected() {
        return getConnection() != null;
    }
}
