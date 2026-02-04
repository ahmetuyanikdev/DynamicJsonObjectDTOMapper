package org.example;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Util {
    public static String getCurrentDateStrFormat1(){
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
    }
}
