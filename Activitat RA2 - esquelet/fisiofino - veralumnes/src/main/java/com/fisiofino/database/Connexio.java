package com.fisiofino.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.sql.Connection;
import java.sql.SQLException;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

/****AQUESTA CLASSE DEFINEIX LA CONNEXIÓ I EL DATASOURCE */

public class Connexio {

    /************** S'HA D'IMPLEMENTAR TOT INCLOSES LES FUNCIONS
                  DEFINIDES A SOTA        ********************/
                 private static HikariDataSource dataSource;

        
    public static void iniciaConnexio () throws IOException {
       /************* HAS DE COMPLETAR EL CODI ******************/
       Properties prop = new Properties();

       prop.load(Files.newBufferedReader(
                Path.of("src", "main", "resources", "conn.properties")));

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(prop.getProperty("DB_URL"));
        config.setUsername(prop.getProperty("DB_USER"));
        config.setPassword(prop.getProperty("DB_PASSWORD"));

         config.setMaximumPoolSize(
                Integer.parseInt(prop.getProperty("DB_MAX_POOL")));

        dataSource = new HikariDataSource(config);

        System.out.println("Database connected successfully!");
    }

    public static Connection getConnection() throws SQLException {

        return dataSource.getConnection();
    }
    



    public static void tancaConnexio () {
    /************* HAS DE COMPLETAR EL CODI ******************/

     if (dataSource != null) {
            dataSource.close();

            System.out.println("Database connection closed.");
        }
    }  

}
