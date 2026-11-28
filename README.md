# Лаб 11 — Mutation testing: PIT-ээр тестийн чанараа хэмжих

- **Овог нэр: Б. Аззаяа
- **Оюутны код: B242270803

### Орчин

`java -version`:

```
openjdk version "25.0.1" 2025-10-21 LTS
OpenJDK Runtime Environment Temurin-25.0.1+8 (build 25.0.1+8-LTS)
OpenJDK 64-Bit Server VM Temurin-25.0.1+8 (build 25.0.1+8-LTS, mixed mode, sharing)

```

`mvn -version`:

```
Apache Maven 3.10.2 (61b8bc355f4c4325463c22aa9afe4e7811a290f8)
Maven home: C:\Users\dell\AppData\Roaming\Code\User\globalStorage\pleiades.java-extension-pack-jdk\maven\latest
Java version: 25.0.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-25.0.1.8-hotspot
Default locale: en_US, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"

```

---

## 1. Эхний хэмжилт

Starter төслийн `src/main` кодыг өөрчлөөгүй, зөвхөн хоёр хэмжилт хийсэн.

### 1.1 JaCoCo (код хамралт)

Гаралт: `results/mvn-verify-start.txt`, `results/jacoco-start.csv`

- Line Coverage: **100% (25/25)**
- Branch Coverage: **38/41**

![JaCoCo starter](img/jacoco-start.png)

### 1.2 PIT (mutation testing)

Гаралт: `results/pit-start.txt`

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 17 (27%)
>> Mutations with no coverage 0. Test strength 27%
```

- Нийт мутант: **63**
- Баригдсан (killed): **17 (27%)**
- Амьд үлдсэн (survived): **46**

### 1.3 Ажиглалт: Line Coverage ба Mutation Coverage-ийн зөрүү

Line Coverage 100% байхад Mutation Coverage ердөө 27% байна. Энэ нь тестүүд кодын бүх мөрийг *ажиллуулж* байгаа ч гарсан үр дүнг нарийн *шалгадаггүй* гэдгийг харуулна: `assertNotNull`, `assertTrue(муж)` зэрэг сул шалгалтууд кодыг буруу болгоход ч тэнцсээр байна. Хамралт нь "код ажилласан уу" гэдгийг, mutation score нь "тест алдааг мэдэрдэг үү" гэдгийг хэмждэг.

---

## A. Амьд мутантуудыг ангилах

PIT тайлангийн (`target/pit-reports/.../index.html`) SURVIVED мутант нийт **46**. Жагсаалтыг PIT-ийн `mutations.csv`-ээс гаргасан (`results/survived-start.txt`). Ижил шалтгаантай мутантуудыг нэг мөрөнд нэгтгэсэн.

| Мөр | Мутаци (PIT-ийн тайлбар) | Тоо | Ангилал ба үндэслэл | Арга хэмжээ |
| --- | --- | --- | --- | --- |
| 20 | changed conditional boundary (`score < 0` → `<= 0`, `score > 100` → `>= 100`) | 2 | **Тест дутуу** — 0 ба 100 хүчинтэй оноо боловч мутантад алдаа шидэх тул зан төлөв өөрчлөгддөг, гэтэл ямар ч тест 0 эсвэл 100-г дуудаагүй. | 0 → "F", 100 → "A" тест нэмнэ |
| 23, 24, 25, 26 | changed conditional boundary (`>= 90/80/70/60` → `>`) | 4 | **Тест дутуу** — яг заагт үсэг өөрчлөгдөх тул зан төлөв өөр болно, тест зөвхөн 95/85/75/65-г шалгадаг. | 90/89.99, 80/79.99, 70/69.99, 60/59.99 зааг тест |
| 23, 24, 25, 26 | removed conditional - replaced comparison check with true / false | 8 | **Тест дутуу** — шалгалтыг тойрвол өөр үсэг буцах боловч `assertNotNull` аль ч үсгийг хүлээн авдаг. | `assertEquals("A", ...)` гэх мэт яг утга |
| 23, 24, 25, 26, 27 | replaced return value with "" for letterGrade | 5 | **Тест дутуу** — хоосон мөр буцвал үсэг алдагдах ч `assertNotNull` хоосон мөрийг зөвшөөрнө. | Үсэг бүрийг `assertEquals`-оор шалгана |
| 36 | switch мутаци (`gpa` дахь switch)  | 1 | **Тест дутуу** — switch-ийн салаа бүрийн нэмэх утга өөр, гэтэл голчийг зөвхөн 0..4 мужаар шалгасан. | A, B, C, D, F тус бүрийг тусад нь голчоор шалгана |
| 38, 40 | Replaced double addition with subtraction (`+= 3`, `+= 1`) | 2 | **Тест дутуу** — голч буруу гарах боловч үр дүн 0..4 мужид хэвээр үлддэг. | Яг голчийн `assertEquals` |
| 44 | replaced double return with 0.0 for gpa | 1 | **Тест дутуу** — 0.0 нь 0..4 мужид багтдаг тул `assertTrue(муж)` анзаардаггүй. | `assertEquals(3.5, ..., eps)` гэх мэт |
| 48 | changed conditional boundary (`gpa < 0` → `<= 0`, `credits < 0` → `<= 0`) | 2 | **Тест дутуу** — gpa = 0, credits = 0 хүчинтэй оролт мутантад алдаа шидэх ч тийм оролт тест хийгээгүй. | gpa 0 ба credits 0 тест |
| 48 | removed conditional - replaced comparison check  | 1 | **Тест дутуу** — оролтын шалгалтын нэгийг тойрвол буруу оролт алдаа өгөхгүй, гэтэл тест үүнийг барьдаггүй. | `scholarship(-0.01, ...)` алдаа шидэх тест |
| 51 | removed conditional - replaced equality check with true / false (`hasViolation`) | 2 | **Тест дутуу** — зөрчлийг үл тоох эсвэл үргэлж зөрчилтэй гэвэл хувь өөрчлөгдөх ч бүх үр дүн 0..100 мужид багтдаг. | Зөрчилтэй (0) ба зөрчилгүй (100) оролтыг яг утгаар шалгана |
| 52, 53, 54 | changed conditional boundary (3.8 / 15, 3.4 / 12, 3.0) | 5 | **Тест дутуу** — яг заагт хувь 100/70/50-аас өөр болох ч тестийн оролтууд заагаас хол. | 3.8/15, 3.79/15, 3.8/14, 3.4/12, 3.39/12, 3.4/11, 3.0, 2.99 |
| 52, 53, 54 | removed conditional - replaced comparison check with true / false | 10 | **Тест дутуу** — нөхцөлийг тойрвол буруу хувь гарах боловч `assertTrue(0..100)` бүх хувийг зөвшөөрнө. | `assertEquals(100/70/50/0, ...)` |
| 52, 53, 54 | replaced int return with 0 for scholarship | 3 | **Тест дутуу** — 0 нь 0..100 мужид багтдаг тул муж шалгалт үүнийг анзаардаггүй. | Яг хувийн `assertEquals` |
| | **Нийт** | **46** | | |

**Equivalent мутант:** жагсаалтад equivalent гэж ангилах мутант олдсонгүй. Бүх 46 мутант тодорхой хүчинтэй оролтод үр дүнг өөрчилдөг тул "Тест дутуу" гэж ангилав.

---

## B. Тестүүдээ хүчтэй болгох

### B1 — Assertion-уудыг яг утгын болгосон

`assertNotNull` болон `assertTrue(муж)` шалгалтуудыг яг утгын `assertEquals`-оор сольсон
(тестийн оролтууд starter-тэй ижил):

- `letterGrade`: 95 → "A", 85 → "B", 75 → "C", 65 → "D", 30 → "F"
- `gpa`: `{95,85}` → 3.5, `{75,65}` → 1.5, `{40}` → 0.0
- `scholarship`: (3.9, 16) → 100, (3.5, 13) → 70, (3.1, 5) → 50, (2.0, 1) → 0, (4.0, 20, зөрчилтэй) → 0

Гаралт: `results/pit-B1.txt`

    >> Generated 63 mutations Killed 45 (71%)

Баригдсан мутант 17-оос 45 болж өссөн (27% → 71%). Return value, арифметик, switch болон equality
мутантууд бүгд баригдсан. Амьд үлдсэн 18 мутант нь boundary (13) ба comparison-ийн 5 мутант —
яг заагийн утгыг ямар ч тест шалгадаггүй. Үүнийг B2-оор шийднэ.

### B2 — Зааг утгын тестүүд

B1-ийн дараа амьд үлдсэн мутантууд бүгд заагтай холбоотой байсан тул яг заагийн утгуудыг шалгадаг тест нэмсэн (нийт 36 тест):

letterGrade: 90/89.99, 80/79.99, 70/69.99, 60/59.99 (заагийн хоёр тал). Оролтын хязгаар: 0 ба 100 хүчинтэй, -0.01 ба 100.01 алдаа шидэнэ.
gpa: A, B, C, D, F дүн бүрийг тусад нь (4, 3, 2, 1, 0), олон оноотой дундаж ({90,80,70,60,0} → 2.0), массив доторх буруу оноо.
scholarship: 3.8/15, 3.79/15, 3.8/14 (100%-ийн зааг); 3.4/12, 3.39/12, 3.4/11, 3.8/12, 3.8/11 (70%-ийн зааг); gpa 3.0 (credits 0) ба 2.99 (50%-ийн зааг); сахилгын зөрчил; gpa 0 ба 4, credits 0 хүчинтэй; 4.01, -0.01, credits -1 алдаа; буруу оролт сахилгын зөрчлөөс түрүүлж шалгагдах.

Гаралт: results/pit-B2.txt

>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 63 (100%)
>> Mutations with no coverage 0. Test strength 100%

Бүх mutator-ын мутант 100% баригдсан (ConditionalsBoundary 14/14, RemoveConditional ORDER_IF 14/14, ORDER_ELSE 14/14, EQUAL_IF 3/3, EQUAL_ELSE 3/3, Math 5/5, PrimitiveReturns 4/4, EmptyObjectReturns 5/5, Switch 1/1).

Хэмжилтийн харьцуулалт
|Хэмжилт | Файл | Нийт мутант | Баригдсан | Амьд | Mutation score |
|---|---|---|---|---|---|
|Эхлэл | results/pit-start.txt | 63 | 17 | 46 | 27% |
|B1 (яг утгын assertEquals) | results/pit-B1.txt | 63 | 45 | 18 | 71% |
|B2 (зааг утгын тест) | results/pit-B2.txt | 63 | 63 | 0 | 100% |

Эцсийн PIT тайлан:

PIT final

Line coverage гурван хэмжилтэд бүгд 100% хэвээр байсан бол mutation score 27% → 71% → 100% болж өссөн. Энэ нь код хамралт ба тестийн чанар хоёр өөр хэмжүүр гэдгийг харуулна.

