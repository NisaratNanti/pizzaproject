package com.example.pizzaproject;

/**
 * คลาส Pizza ทำหน้าที่เป็น "พิมพ์เขียว" (Blueprint) หรือ "โมเดล" (Model)
 * สำหรับเก็บข้อมูลพื้นฐานของพิซซ่า 1 หน้าในเมนู
 * เช่น "ฮาวายเอี้ยน", "ซีฟู้ดเดอลุกซ์"
 */
public class Pizza {

    // --- 1. คุณสมบัติ (Instance Variables / Fields) ---
    // ตัวแปร private คือ "ช่องเก็บข้อมูล" ส่วนตัวของ Pizza แต่ละ Object

    private String name;        // เก็บชื่อหน้าพิซซ่า
    private String description; // เก็บคำอธิบายของหน้านั้นๆ
    private double price;       // เก็บ "ราคาเริ่มต้น" (Base Price) ของพิซซ่าขนาดเล็ก (S)

    // บรรทัดนี้คือคอมเมนต์ที่นักพัฒนาเขียนทิ้งไว้
    // เพื่อเป็นไอเดียในอนาคตว่าอาจจะเพิ่มคุณสมบัติสำหรับเก็บที่อยู่ของไฟล์รูปภาพได้
    // private String imagePath;


    // --- 2. ตัวสร้าง (Constructor) ---

    /**
     * Constructor คือเมธอดพิเศษที่จะถูกเรียก "อัตโนมัติ" ทุกครั้งที่มีการสร้าง Object ใหม่ด้วยคำสั่ง `new Pizza(...)`
     * ทำหน้าที่รับค่าเริ่มต้น (ชื่อ, คำอธิบาย, ราคา) มากำหนดให้กับ Object ที่กำลังจะถูกสร้าง
     */
    public Pizza(String name, String description, double price) {
        // this.name หมายถึง ตัวแปร name ของ "คลาสนี้"
        // name (ที่ไม่มี this) หมายถึง พารามิเตอร์ที่ถูกส่งเข้ามา
        this.name = name;
        this.description = description;
        this.price = price;
    }


    // --- 3. เมธอด Getters and Setters ---
    // เป็นเมธอดมาตรฐานสำหรับการเข้าถึงและแก้ไขข้อมูลในตัวแปร private
    // เพื่อควบคุมการเข้าถึงข้อมูลให้เป็นระเบียบและปลอดภัย (หลักการ Encapsulation)

    /**
     * Getter: สำหรับ "อ่าน" หรือ "ดึง" ค่าของ name ออกไป
     */
    public String getName() {
        return name;
    }

    /**
     * Setter: สำหรับ "แก้ไข" หรือ "ตั้งค่าใหม่" ให้กับ name
     */
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}