package com.nhom16.studyflow

import java.sql.Connection
import java.sql.DriverManager

/** Experimental direct connection, for isolated development only. */
object DatabaseConnection {
    fun connect(server: String, username: String, password: String): Connection {
        require(server.matches(Regex("[A-Za-z0-9.-]+:[0-9]{1,5}"))) { "Nhập máy chủ:cổng" }
        Class.forName("net.sourceforge.jtds.jdbc.Driver")
        return DriverManager.getConnection(
            "jdbc:jtds:sqlserver://$server/Nhom16_UngDungQLCV;loginTimeout=10;socketTimeout=15;ssl=require",
            username, password
        )
    }
}
