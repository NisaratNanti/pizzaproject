package com.example.pizzaproject;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * คลาส MembershipController ทำหน้าที่เป็น "สมอง" ควบคุมการทำงานของหน้าต่างจัดการสมาชิก (membership-view.fxml)
 * รับผิดชอบการแสดงข้อมูลสมาชิก และจัดการ Logic การต่ออายุ
 */
public class MembershipController {

    // --- ส่วนเชื่อมต่อกับ UI (FXML) ---

    // @FXML เชื่อมตัวแปร Java เข้ากับ Label ที่มี fx:id ชื่อเดียวกันในไฟล์ .fxml
    @FXML private Label usernameLabel;
    @FXML private Label expiryDateLabel;
    @FXML private Label consecutiveYearsLabel;
    @FXML private Label messageLabel;

    // --- ตัวแปรสำหรับเก็บข้อมูล ---

    // ตัวแปรสำหรับเก็บข้อมูล User ที่ถูกส่งมาจาก PizzaController
    private User currentUser;

    // ตัวจัดรูปแบบวันที่ เพื่อให้แสดงผลเป็น "dd MMMM yyyy" เช่น "02 ตุลาคม 2025"
    // Locale.forLanguageTag("th") เพื่อให้แสดงชื่อเดือนเป็นภาษาไทย
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.forLanguageTag("th"));

    /**
     * เมธอดนี้จะถูกเรียกจาก PizzaController เพื่อส่งข้อมูล User ที่กำลังล็อกอินอยู่เข้ามา
     * เป็นขั้นตอนแรกและสำคัญที่สุดสำหรับ Controller นี้
     * @param user คือ User ที่ล็อกอินอยู่
     */
    public void initData(User user) {
        this.currentUser = user; // รับ User มาเก็บไว้ในตัวแปร currentUser
        updateDisplay();         // เรียกเมธอดเพื่ออัปเดตข้อมูลบนหน้าจอทันที
    }

    /**
     * อัปเดตข้อมูลบน Label ต่างๆ ในหน้าจอให้เป็นข้อมูลล่าสุดของ currentUser
     */
    private void updateDisplay() {
        usernameLabel.setText("ชื่อผู้ใช้: " + currentUser.getUsername());

        // .format(formatter) คือการสั่งให้แสดงวันที่ตามรูปแบบที่เรากำหนดไว้
        expiryDateLabel.setText("สมาชิกหมดอายุวันที่: " + currentUser.getMembershipExpiryDate().format(formatter));

        consecutiveYearsLabel.setText("จำนวนปีที่จ่ายต่อเนื่อง: " + currentUser.getConsecutiveYearsPaid() + " ปี");
    }

    /**
     * เมธอดนี้จะทำงานเมื่อผู้ใช้กดปุ่ม "ต่ออายุสมาชิก" (onAction="#handleRenew")
     * เป็นหัวใจหลักของคลาสนี้
     */
    @FXML
    void handleRenew() {
        // ดึงข้อมูลปัจจุบันของ user มาเก็บในตัวแปรเพื่อง่ายต่อการอ่าน
        int yearsPaid = currentUser.getConsecutiveYearsPaid();
        LocalDate currentExpiry = currentUser.getMembershipExpiryDate();

        // --- Logic การตัดสินใจโปรโมชัน ---
        // เงื่อนไข: ถ้าจำนวนปีที่จ่ายต่อเนื่องมีค่า 3 ปีขึ้นไป
        if (yearsPaid >= 3) {
            // *** กรณีได้รับโปรโมชันต่ออายุฟรี ***

            // 1. ต่ออายุสมาชิกออกไปอีก 1 ปี
            currentUser.setMembershipExpiryDate(currentExpiry.plusYears(1));
            // 2. "รีเซ็ต" การนับจำนวนปีที่จ่ายต่อเนื่องกลับไปเป็น 0 เพื่อเริ่มนับใหม่สำหรับโปรโมชันรอบหน้า
            currentUser.setConsecutiveYearsPaid(0);
            // 3. แสดงข้อความตอบกลับบนหน้าจอ
            messageLabel.setText("ต่ออายุสมาชิกฟรี 1 ปีสำเร็จ!");
            showAlert("ต่ออายุฟรี!", "ยินดีด้วย! คุณได้รับสิทธิ์ต่ออายุสมาชิกฟรี 1 ปี");

        } else {
            // *** กรณีต่ออายุแบบปกติ (ยังไม่ครบเงื่อนไข) ***

            // 1. ต่ออายุสมาชิกออกไปอีก 1 ปี
            currentUser.setMembershipExpiryDate(currentExpiry.plusYears(0));
            // 2. "บวกเพิ่ม" จำนวนปีที่จ่ายต่อเนื่องขึ้นอีก 1
            currentUser.incrementConsecutiveYearsPaid();
            // 3. แสดงข้อความตอบกลับบนหน้าจอ
            messageLabel.setText("ไม่สามารถต่ออายุได้ เนื่องจากยังไม่หมดอายุ");
            showAlert("เรียบร้อย", "กลับไปยังน้าหลัก");
        }

        // ไม่ว่าจะเข้าเงื่อนไขไหน สุดท้ายให้เรียกเมธอด updateDisplay() เสมอ
        // เพื่อให้ข้อมูลที่แสดงบนหน้าจอเป็นข้อมูลล่าสุดที่เพิ่งเปลี่ยนแปลงไป
        updateDisplay();
    }

    /**
     * เมธอดช่วยเหลือ (Helper Method) สำหรับสร้างและแสดงหน้าต่าง Pop-up (Alert)
     * ช่วยลดการเขียนโค้ดซ้ำซ้อน
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null); // ไม่แสดงหัวข้อใหญ่
        alert.setContentText(message);
        alert.showAndWait(); // แสดงหน้าต่างและรอจนกว่าผู้ใช้จะกดปิด
    }
}