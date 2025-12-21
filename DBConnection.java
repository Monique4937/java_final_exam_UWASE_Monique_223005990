package com.form;

import java.sql.*;

public class DBConnection {
	public static Connection getConnection() throws Exception {
        
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/transport_assistant_system","root","");
   
}
}
