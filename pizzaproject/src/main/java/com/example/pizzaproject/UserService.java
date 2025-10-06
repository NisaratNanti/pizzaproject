package com.example.pizzaproject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * คลาส UserService ทำหน้าที่เหมือน "ฐานข้อมูลจำลอง" สำหรับเก็บข้อมูลผู้ใช้ (User) ทั้งหมด
 * ข้อดีของการแยกคลาสนี้ออกมาคือ ทำให้การจัดการข้อมูล User อยู่ที่เดียว ไม่กระจัดกระจาย
 * ทำให้โค้ดส่วนอื่นๆ เรียกใช้งานง่าย และแก้ไขเรื่องข้อมูลได้จากไฟล์นี้ไฟล์เดียว
 */
public class UserService {

    // --- ส่วนเก็บข้อมูล ---

    // 'private' หมายความว่า list นี้จะถูกแก้ไขได้จากภายในคลาส UserService เท่านั้น
    // 'static' หมายความว่า list นี้เป็นของ "ส่วนกลาง" ไม่ว่าจะสร้าง Object กี่อัน ก็จะใช้ list นี้ร่วมกันเสมอ
    // 'final' หมายความว่า เราไม่สามารถชี้ตัวแปร users ไปยัง List อื่นได้อีก (แต่ยังเพิ่ม/ลบข้อมูลใน List ได้)
    // สรุป: users คือ "ตู้เซฟเก็บ User ส่วนกลาง" ของโปรแกรมเรา
    private static final List<User> users = new ArrayList<>();


    // --- ส่วนการตั้งค่าเริ่มต้น ---

    // 'static block' คือโค้ดพิเศษที่จะทำงาน "เพียงครั้งเดียว" ตอนที่คลาสนี้ถูกเรียกใช้ครั้งแรกสุด
    // เหมาะสำหรับการใส่ข้อมูลเริ่มต้นที่ต้องมีในโปรแกรมเสมอ
    static {
        // สร้าง User สำหรับทดสอบขึ้นมา 1 คนชื่อ 'test' รหัส '1234'
        User testUser = new User("test", "1234", LocalDate.of(2000, 1, 1));

        // กำหนดสถานะสมาชิกเริ่มต้นให้กับ user ที่ใช้ทดสอบ
        testUser.setMembershipExpiryDate(LocalDate.now().plusYears(1));
        testUser.setConsecutiveYearsPaid(1);

        // เพิ่ม user คนนี้เข้าไปในฐานข้อมูลจำลองของเรา
        users.add(testUser);
    }


    // --- ส่วนการทำงานกับข้อมูล (เมธอด) ---

    /**
     * ค้นหาผู้ใช้ในฐานข้อมูลด้วย username และ password ที่ตรงกัน
     * @param username ชื่อผู้ใช้ที่ต้องการค้นหา
     * @param password รหัสผ่านที่ต้องการตรวจสอบ
     * @return คืนค่าเป็น object ของ User ที่เจอ, แต่ถ้าไม่เจอใครเลยจะคืนค่าเป็น null
     */
    public static User findUser(String username, String password) {
        // วน loop เพื่อตรวจสอบ user ทีละคนใน list 'users'
        for (User user : users) {
            // ตรวจสอบเงื่อนไขว่า "ชื่อผู้ใช้" และ "รหัสผ่าน" ตรงกับที่ส่งมาหรือไม่
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                // ถ้าตรงกันทั้งสองอย่าง แสดงว่าเจอ user ที่ถูกต้อง
                return user; // ส่ง user คนนั้นกลับไป และจบการทำงานของเมธอดทันที
            }
        }

        // ถ้าวน loop จนครบทุกคนแล้วยังไม่เจอใครที่ตรงเงื่อนไขเลย
        return null; // ส่งค่า null กลับไปเพื่อบอกว่า "หาไม่เจอ"
    }

    /**
     * เพิ่มผู้ใช้ใหม่ลงในฐานข้อมูล
     * @param newUser object ของ User คนใหม่ที่ต้องการจะเพิ่ม
     * @return คืนค่า true ถ้าเพิ่มสำเร็จ, แต่ถ้ามี username นี้อยู่แล้วจะคืนค่าเป็น false
     */
    public static boolean addUser(User newUser) {
        // --- ขั้นตอนป้องกันข้อมูลซ้ำซ้อน ---
        // วน loop เพื่อตรวจสอบ user ทีละคนใน list 'users'
        for (User user : users) {
            // ตรวจสอบว่ามี username ของ user ใหม่ ตรงกับ username ของคนที่มีอยู่แล้วหรือไม่
            if (user.getUsername().equals(newUser.getUsername())) {
                // ถ้าเจอว่ามีชื่อซ้ำ
                return false; // คืนค่า false เพื่อบอกว่า "เพิ่มไม่สำเร็จเพราะชื่อซ้ำ" และจบการทำงาน
            }
        }

        // --- ขั้นตอนการเพิ่มข้อมูล ---
        // ถ้าโปรแกรมทำงานมาถึงตรงนี้ได้ แสดงว่าไม่เจอชื่อที่ซ้ำกัน
        users.add(newUser); // เพิ่ม user ใหม่เข้าไปใน list
        return true;      // คืนค่า true เพื่อบอกว่า "เพิ่มข้อมูลสำเร็จ"
    }
}