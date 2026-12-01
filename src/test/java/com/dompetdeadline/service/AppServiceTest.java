package com.dompetdeadline.service;
import com.dompetdeadline.model.*; import org.junit.jupiter.api.Test; import java.time.*; import static org.junit.jupiter.api.Assertions.*;
class AppServiceTest {
 @Test void urgentTaskDetection(){Task t=new Task(1,"PBO","PBO",LocalDateTime.now().plusHours(5),Priority.TINGGI,false);assertTrue(AppService.isUrgent(t,LocalDateTime.now()));}
 @Test void completedTaskIsNotUrgent(){Task t=new Task(1,"PBO","PBO",LocalDateTime.now().plusHours(5),Priority.TINGGI,true);assertFalse(AppService.isUrgent(t,LocalDateTime.now()));}
 @Test void farTaskIsNotUrgent(){Task t=new Task(1,"PBO","PBO",LocalDateTime.now().plusDays(3),Priority.TINGGI,false);assertFalse(AppService.isUrgent(t,LocalDateTime.now()));}
}
