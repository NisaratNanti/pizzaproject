package com.example.pizzaproject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * คลาส CartItem ทำหน้าที่เป็น "พิมพ์เขียว" (Blueprint) สำหรับเก็บข้อมูลของ "สินค้า 1 รายการ" ในตะกร้า
 * เช่น "พิซซ่าฮาวายเอี้ยน ขนาด M เพิ่มชีส จำนวน 2 ถาด" จะถูกเก็บเป็น CartItem object 1 ชิ้น
 * มีความซับซ้อนกว่า Pizza เพราะต้องเก็บข้อมูลตัวเลือก (ขนาด, ท็อปปิ้ง) และมี Logic คำนวณราคาของตัวเอง
 */
public class CartItem {

    // --- 1. คุณสมบัติ (Instance Variables / Fields) ---
    private final Pizza pizza;      // Pizza พื้นฐานของรายการนี้
    private final String size;      // ขนาดที่เลือก ("S", "M", "L")
    private final List<String> options; // รายการท็อปปิ้งที่เลือก (เช่น ["เพิ่มชีส", "เพิ่มเบคอน"])
    private int quantity;           // จำนวนที่สั่งสำหรับรายการนี้

    // --- 2. คลังราคากลาง (Constants) ---
    // การรวมราคาไว้ที่นี่ที่เดียว ทำให้ง่ายต่อการแก้ไขในอนาคต
    // 'static final' หมายถึงค่านี้เป็นค่าคงที่ส่วนกลาง ไม่สามารถเปลี่ยนแปลงได้
    private static final double PRICE_EXTRA_CHEESE = 30.0;
    private static final double PRICE_PEPPERONI = 40.0;
    private static final double PRICE_MUSHROOMS = 25.0;
    private static final double PRICE_BACON = 40.0;

    // ตัวคูณราคาตามขนาด
    private static final double PRICE_M_MULTIPLIER = 1.25; // ขนาดกลางแพงขึ้น 25%
    private static final double PRICE_L_MULTIPLIER = 1.50; // ขนาดใหญ่แพงขึ้น 50%


    // --- 3. ตัวสร้าง (Constructor) ---

    /**
     * Constructor สำหรับสร้าง Object CartItem ใหม่
     * @param pizza Pizza พื้นฐาน
     * @param size ขนาดที่เลือก
     * @param options รายการท็อปปิ้งที่เลือก
     * @param quantity จำนวนที่สั่ง
     */
    public CartItem(Pizza pizza, String size, List<String> options, int quantity) {
        this.pizza = pizza;
        this.size = size;
        // สร้าง ArrayList ใหม่จาก options ที่รับมา เป็นการ "คัดลอก" ข้อมูล
        // เพื่อป้องกันไม่ให้ List ภายนอกมาเปลี่ยนแปลงข้อมูลข้างใน Object นี้ได้
        this.options = new ArrayList<>(options);
        this.quantity = quantity;
    }


    // --- 4. เมธอด (Methods) ---

    // Getters สำหรับให้คลาสอื่นอ่านค่า
    public Pizza getPizza() { return pizza; }
    public String getSize() { return size; }
    public List<String> getOptions() { return options; }
    public int getQuantity() { return quantity; }

    // เมธอดสำหรับเพิ่มจำนวนสินค้าของรายการนี้
    public void incrementQuantity() { this.quantity++; }

    /**
     * เมธอดสำหรับลดจำนวนสินค้าลง 1 แต่ไม่ให้น้อยกว่า 0
     */
    public void decrementQuantity() {
        if (this.quantity > 0) {
            this.quantity--;
        }
    }


    /**
     * คำนวณ "ราคาต่อ 1 ชิ้น" ของรายการนี้ โดยคิดตามขนาดและท็อปปิ้งทั้งหมด
     * @return ราคาของพิซซ่า 1 ถาด พร้อมตัวเลือกทั้งหมด
     */
    public double getSingleItemPrice() {
        // เริ่มจากราคาพื้นฐานของพิซซ่า (ขนาด S)
        double currentPrice = pizza.getPrice();

        // 1. คำนวณราคาตามขนาด
        if (size.equals("M")) {
            currentPrice *= PRICE_M_MULTIPLIER;
        } else if (size.equals("L")) {
            currentPrice *= PRICE_L_MULTIPLIER;
        }

        // 2. วน loop บวกราคาท็อปปิ้งเสริมทีละอย่าง
        for (String option : options) {
            switch (option) {
                case "เพิ่มชีส":        currentPrice += PRICE_EXTRA_CHEESE; break;
                case "เพิ่มเปปเปอโรนี":   currentPrice += PRICE_PEPPERONI; break;
                case "เพิ่มเห็ด":       currentPrice += PRICE_MUSHROOMS; break;
                case "เพิ่มเบคอน":      currentPrice += PRICE_BACON; break;

            }
        }
        return currentPrice; // คืนค่าราคาสุดท้าย
    }

    /**
     * คำนวณ "ราคารวม" ของรายการนี้ทั้งหมด (ราคาต่อชิ้น x จำนวน)
     */
    public double getTotalPrice() {
        return getSingleItemPrice() * quantity;
    }


    // --- 5. เมธอด Override ที่สำคัญ ---

    /**
     * เมธอด equals() ถูกเขียนทับ (Override) เพื่อ "นิยามความเท่ากัน" ของ CartItem ขึ้นมาใหม่
     * เราบอกว่า CartItem 2 ชิ้นจะ "เท่ากัน" ก็ต่อเมื่อ "ชื่อพิซซ่า" + "ขนาด" + "รายการท็อปปิ้ง" เหมือนกันทุกประการ
     *
     * เมธอดนี้สำคัญมาก เพราะ PizzaController ใช้เมธอดนี้ในการเช็คว่าสินค้าที่กำลังจะเพิ่มลงตะกร้า
     * มีของที่ "เหมือนกันเป๊ะๆ" อยู่ในตะกร้าแล้วหรือยัง (เพื่อที่จะบวกจำนวนแทนการเพิ่มรายการใหม่)
     * @param o Object ที่จะนำมาเปรียบเทียบ
     * @return true ถ้าเท่ากัน, false ถ้าไม่เท่ากัน
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CartItem cartItem = (CartItem) o;
        return pizza.getName().equals(cartItem.pizza.getName()) &&
                size.equals(cartItem.size) &&
                options.equals(cartItem.options);
    }

    /**
     * เมธอด hashCode() ต้องเขียนทับควบคู่กับ equals() เสมอ
     * เป็นการสร้าง "ลายนิ้วมือ" ที่เป็นตัวเลขจากข้อมูล (ชื่อ, ขนาด, ท็อปปิ้ง)
     * เพื่อให้การค้นหาข้อมูลในโครงสร้างข้อมูลบางชนิด (เช่น HashMap) ทำได้รวดเร็วขึ้น
     */
    @Override
    public int hashCode() {
        return Objects.hash(pizza.getName(), size, options);
    }
}