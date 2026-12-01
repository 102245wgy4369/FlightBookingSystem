package com.example.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBUtil {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=FlightBookingSystem;encrypt=false;";
    
    // SQL的账号密码
    private static final String USER = "sa";       
    //运行项目前，请修改PASSWORD，填入你本地 SQL Server 的真实账号密码。
    private static final String PASSWORD = "YOUR_DATABASE_PASSWORD"; 

    public static Connection getConnection() throws Exception {
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
