package com.gaurav.warmAdDeliver.utils;

import java.sql.Array;
import java.sql.Connection;
import java.sql.SQLException;

public class ArraysPg {
    public static Array toSqlArray(Connection conn, int[] vals) throws SQLException {
        Integer[] boxed = new Integer[vals.length];
        for (int i = 0; i < vals.length; i++) boxed[i] = vals[i];
        return conn.createArrayOf("int4", boxed);
    }
}