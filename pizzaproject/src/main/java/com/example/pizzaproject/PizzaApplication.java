package com.example.pizzaproject;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * คลาส PizzaApplication คือ "จุดเริ่มต้น" และ "ประตูหลัก" ของโปรแกรมทั้งหมด
 * มีหน้าที่รับผิดชอบในการเปิดหน้าต่างแรกสุดของแอปพลิเคชันขึ้นมา
 */
public class PizzaApplication extends Application {

    /**
     * เมธอด start() เป็นหัวใจของแอปพลิเคชัน JavaFX
     * จะถูกเรียกทำงานอัตโนมัติหลังจากที่โปรแกรมเริ่มรัน
     * @param stage คือ "หน้าต่าง" (Window) เปล่าๆ ที่ JavaFX เตรียมไว้ให้เรา
     */
    @Override
    public void start(Stage stage) throws IOException {

        // 1. เตรียมโหลดหน้าตา (UI) จากไฟล์ FXML
        // FXMLLoader ทำหน้าที่เหมือน "ตัวเชื่อม" ระหว่างโค้ด Java กับไฟล์ดีไซน์ (.fxml)
        FXMLLoader fxmlLoader = new FXMLLoader(PizzaApplication.class.getResource("login-view.fxml"));

        // 2. สร้าง "ฉาก" (Scene) ขึ้นมาจากไฟล์ดีไซน์ที่โหลด
        // Scene คือ "เนื้อหา" ทั้งหมดที่จะแสดงอยู่ข้างในหน้าต่าง
        // เรากำหนดขนาดเริ่มต้นของเนื้อหาเป็น 400x300 pixels
        Scene scene = new Scene(fxmlLoader.load(), 400, 300);

        // 3. ตั้งชื่อให้กับหน้าต่าง
        // .setTitle() คือการกำหนดข้อความที่จะแสดงบน Title Bar ของหน้าต่าง
        stage.setTitle("Login");

        // 4. นำ "ฉาก" ที่สร้างไว้ไปใส่ใน "หน้าต่าง"
        // เหมือนการนำฉากละครไปติดตั้งบนเวที
        stage.setScene(scene);

        // 5. แสดงหน้าต่างขึ้นมาบนจอ
        // คำสั่งสุดท้ายที่บอกว่า "พร้อมแล้ว, เปิดม่านได้!"
        stage.show();
    }

    /**
     * เมธอด main() คือ "จุดสตาร์ทสากล" ของโปรแกรมภาษา Java ทุกตัว
     * เมื่อเรารันโปรแกรม เมธอดนี้จะถูกเรียกเป็นอันดับแรกเสมอ
     */
    public static void main(String[] args) {
        // launch() เป็นคำสั่งพิเศษของ JavaFX ที่จะไปเตรียมการทุกอย่าง
        // และสุดท้ายจะไปเรียกเมธอด start() ที่เราเขียนไว้ข้างบนให้ทำงาน
        launch();
    }
}