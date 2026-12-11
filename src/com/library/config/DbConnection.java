package com.library.config;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DbConnection
{
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;
    static
    {
        Properties props = new Properties();
        try(InputStream in = new java.io.FileInputStream("important/db.properties"))
        {
            props.load(in);
        }
        catch(IOException e)
        {
            throw new ExceptionInInitializerError("Cannot read db.properties: " + e.getMessage());
        }
        URL = props.getProperty("db.url");
        USER = props.getProperty("db.user");
        PASSWORD = props.getProperty("db.password");
    }

    private DbConnection()
    {
    }

    public static Connection get() throws SQLException
    {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
