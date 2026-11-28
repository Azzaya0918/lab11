package mn.edu.must.sqat;

// ЛАБ 11 — B2 (эцсийн): B1 + зааг утгын тестүүд.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    private static final double EPS = 1e-9;

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ================= letterGrade =================

    @Test
    void letterGrade_exactLetterForEachRange() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    // --- зааг утгууд: доод заагт дээд үсэг, түүнээс бага зэрэг доор нь доод үсэг ---
    @Test void letterGrade_90_isA()       { assertEquals("A", calc.letterGrade(90)); }
    @Test void letterGrade_89_99_isB()    { assertEquals("B", calc.letterGrade(89.99)); }
    @Test void letterGrade_80_isB()       { assertEquals("B", calc.letterGrade(80)); }
    @Test void letterGrade_79_99_isC()    { assertEquals("C", calc.letterGrade(79.99)); }
    @Test void letterGrade_70_isC()       { assertEquals("C", calc.letterGrade(70)); }
    @Test void letterGrade_69_99_isD()    { assertEquals("D", calc.letterGrade(69.99)); }
    @Test void letterGrade_60_isD()       { assertEquals("D", calc.letterGrade(60)); }
    @Test void letterGrade_59_99_isF()    { assertEquals("F", calc.letterGrade(59.99)); }

    // --- оролтын хязгаар: 0 ба 100 хүчинтэй, түүнээс гадуур нь алдаа ---
    @Test void letterGrade_0_isF_notException()  { assertEquals("F", calc.letterGrade(0)); }
    @Test void letterGrade_100_isA_notException(){ assertEquals("A", calc.letterGrade(100)); }

    @Test
    void letterGrade_justOutsideRange_throws() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-0.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(100.01));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ================= gpa =================

    // switch-ийн үсэг бүр тусдаа: A=4, B=3, C=2, D=1, F=0
    @Test void gpa_singleA_is4() { assertEquals(4.0, calc.gpa(new double[]{95}), EPS); }
    @Test void gpa_singleB_is3() { assertEquals(3.0, calc.gpa(new double[]{85}), EPS); }
    @Test void gpa_singleC_is2() { assertEquals(2.0, calc.gpa(new double[]{75}), EPS); }
    @Test void gpa_singleD_is1() { assertEquals(1.0, calc.gpa(new double[]{65}), EPS); }
    @Test void gpa_singleF_is0() { assertEquals(0.0, calc.gpa(new double[]{30}), EPS); }

    @Test
    void gpa_averagesOverAllScores() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), EPS);
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), EPS);
        assertEquals(2.0, calc.gpa(new double[]{90, 80, 70, 60, 0}), EPS); // (4+3+2+1+0)/5
        assertEquals(2.0, calc.gpa(new double[]{100, 0}), EPS);            // (4+0)/2
    }

    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    @Test
    void gpa_invalidScoreInsideArray_throws() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{90, 101}));
    }

    // ================= scholarship =================

    @Test
    void scholarship_exactPercent() {
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70,  calc.scholarship(3.5, 13, false));
        assertEquals(50,  calc.scholarship(3.1, 5, false));
        assertEquals(0,   calc.scholarship(2.0, 1, false));
        assertEquals(0,   calc.scholarship(4.0, 20, true));
    }

    // --- 100%-ийн заагууд: gpa 3.8, credits 15 ---
    @Test void scholarship_3_8_and_15_is100()  { assertEquals(100, calc.scholarship(3.8, 15, false)); }
    @Test void scholarship_3_79_and_15_is70()  { assertEquals(70,  calc.scholarship(3.79, 15, false)); }
    @Test void scholarship_3_8_and_14_is70()   { assertEquals(70,  calc.scholarship(3.8, 14, false)); }

    // --- 70%-ийн заагууд: gpa 3.4, credits 12 ---
    @Test void scholarship_3_4_and_12_is70()   { assertEquals(70,  calc.scholarship(3.4, 12, false)); }
    @Test void scholarship_3_39_and_12_is50()  { assertEquals(50,  calc.scholarship(3.39, 12, false)); }
    @Test void scholarship_3_4_and_11_is50()   { assertEquals(50,  calc.scholarship(3.4, 11, false)); }
    @Test void scholarship_3_8_and_12_is70()   { assertEquals(70,  calc.scholarship(3.8, 12, false)); }
    @Test void scholarship_3_8_and_11_is50()   { assertEquals(50,  calc.scholarship(3.8, 11, false)); }

    // --- 50%-ийн заагууд: gpa 3.0 ---
    @Test void scholarship_3_0_is50_evenWithZeroCredits() { assertEquals(50, calc.scholarship(3.0, 0, false)); }
    @Test void scholarship_2_99_is0()          { assertEquals(0,   calc.scholarship(2.99, 20, false)); }

    // --- сахилгын зөрчил ---
    @Test void scholarship_violation_alwaysZero() {
        assertEquals(0, calc.scholarship(4.0, 15, true));
        assertEquals(0, calc.scholarship(3.4, 12, true));
        assertEquals(0, calc.scholarship(3.0, 0, true));
    }

    // --- оролтын хязгаар: gpa 0 ба 4, credits 0 хүчинтэй ---
    @Test void scholarship_gpa0_credits0_isValidAndZero() { assertEquals(0,   calc.scholarship(0.0, 0, false)); }
    @Test void scholarship_gpa4_credits15_is100()         { assertEquals(100, calc.scholarship(4.0, 15, false)); }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.01, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.01, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }

    @Test
    void scholarship_invalidInput_throwsEvenWithViolation() {
        // баталгаажуулалт сахилгын шалгалтаас ӨМНӨ хийгддэг
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, true));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, true));
    }
}