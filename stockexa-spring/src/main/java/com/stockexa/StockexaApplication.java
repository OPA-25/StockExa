//package com.stockexa;
//
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//
//@SpringBootApplication
//public class StockexaApplication {
//    public static void main(String[] args) {
//        SpringApplication.run(StockexaApplication.class, args);
//    }
//} 

package com.stockexa;
 
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
 
@SpringBootApplication 
@EnableScheduling    
public class StockexaApplication {  
    public static void main(String[] args) { 
        SpringApplication.run(StockexaApplication.class, args);
    } 
} 