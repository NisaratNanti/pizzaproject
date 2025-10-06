package com.example.pizzaproject;

import java.time.LocalDate;

/**
 * คลาส User ทำหน้าที่เป็น "พิมพ์เขียว" (Blueprint) หรือ "โมเดล" (Model)
 * สำหรับเก็บข้อมูลทั้งหมดที่เกี่ยวข้องกับผู้ใช้ 1 คน
 * การสร้างคลาสแบบนี้ช่วยให้เราจัดการข้อมูลเป็นสัดส่วนและเรียกใช้ง่าย
 */
public class User {

    // --- 1. คุณสมบัติ (Instance Variables / Fields) ---
    // ตัวแปรเหล่านี้คือ "ช่องเก็บข้อมูล" ส่วนตัวของ User แต่ละคน

    private String username;                // เก็บชื่อผู้ใช้
    private String password;                // เก็บรรหัสผ่าน
    private LocalDate birthDate;            // เก็บวันเกิด (ใช้ LocalDate ซึ่งเหมาะกับการเก็บวันที่โดยเฉพาะ)
    private LocalDate membershipExpiryDate; // เก็บวันหมดอายุสมาชิก
    private int consecutiveYearsPaid;     // เก็บจำนวนปีที่จ่ายค่าสมาชิกต่อเนื่อง


    // --- 2. ตัวสร้าง (Constructor) ---

    /**
     * Constructor คือเมธอดพิเศษที่จะถูกเรียก "อัตโนมัติ" ทุกครั้งที่มีการสร้าง Object ใหม่ด้วยคำสั่ง `new User(...)`
     * หน้าที่ของมันคือการรับค่าเริ่มต้นและกำหนดให้กับตัวแปรต่างๆ ของ Object ที่กำลังจะถูกสร้างขึ้น
     */
    public User(String username, String password, LocalDate birthDate) {
        // this.username หมายถึง ตัวแปร username ของ "คลาสนี้"
        // username (ที่ไม่มี this) หมายถึง พารามิเตอร์ที่ถูกส่งเข้ามา
        this.username = username;
        this.password = password;
        this.birthDate = birthDate;

        // กำหนดค่าเริ่มต้นให้กับข้อมูลสมาชิก ตอนที่สร้าง User ใหม่ๆ จะยังไม่มีข้อมูลนี้
        this.membershipExpiryDate = null;
        this.consecutiveYearsPaid = 0;
    }


    // --- 3. เมธอด (Methods) ---
    // คือ "พฤติกรรม" หรือ "คำสั่ง" ที่เราสามารถเรียกใช้กับ Object ของ User ได้

    // --- Getters ---
    // Getters ทำหน้าที่ "อ่าน" หรือ "ดึง" ข้อมูลจากตัวแปร private ออกไปให้คลาสอื่นใช้งาน
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public LocalDate getBirthDate() { return birthDate; }
    public LocalDate getMembershipExpiryDate() { return membershipExpiryDate; }
    public int getConsecutiveYearsPaid() { return consecutiveYearsPaid; }

    // --- Setters ---
    // Setters ทำหน้าที่ "แก้ไข" หรือ "ตั้งค่าใหม่" ให้กับตัวแปร private
    public void setPassword(String password) { this.password = password; }
    public void setMembershipExpiryDate(LocalDate membershipExpiryDate) { this.membershipExpiryDate = membershipExpiryDate; }
    public void setConsecutiveYearsPaid(int consecutiveYearsPaid) { this.consecutiveYearsPaid = consecutiveYearsPaid; }

    /**
     * เป็นเมธอดที่เราเขียนขึ้นมาเองเพื่อเพิ่มความสะดวก
     * ทำหน้าที่บวกค่า consecutiveYearsPaid เพิ่มขึ้น 1
     * การเขียนแบบนี้ช่วยให้โค้ดที่เรียกใช้ (เช่นใน MembershipController) อ่านเข้าใจง่ายขึ้น
     */
    public void incrementConsecutiveYearsPaid() {
        this.consecutiveYearsPaid++;
    }
}