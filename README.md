# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

- **Овог нэр:** Д. Баттөмөр
- **Оюутны код:** B242270025
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

`results/versions.txt`:

```
openjdk version "21.0.13" 2026-10-20
OpenJDK Runtime Environment (build 21.0.13+9-1-deb13u2-Debian)
OpenJDK 64-Bit Server VM (build 21.0.13+9-1-deb13u2-Debian, mixed mode, sharing)
[1mApache Maven 3.9.9[m
Maven home: /usr/share/maven
Java version: 21.0.13, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.107+deb13-amd64", arch: "amd64", family: "unix"
```

Кино театрын тасалбарын үнийн логик (`TicketPricing`) — Javadoc дахь спецификациас тест дизайн хийж, нуугдсан алдаануудыг тестээр илрүүлж, засаж, PIT-ээр тестийн чанарыг хэмжсэн. Бүх өөрчлөлт хамгаалагдсан `main` руу PR-аар орсон.

| Урсгал | Хаана |
|---|---|
| Тест дизайн (EP + BVA) | [`test-design.md`](test-design.md) — тестүүдээс өмнө тусдаа commit |
| PR #1 — спецификацийн тестүүд → улаан → засвар → ногоон | https://github.com/Batoa7/lab16/pull/1 |
| PR #2 — PIT mutation score | https://github.com/Batoa7/lab16/pull/2 |
| PR #3 — тайлан | https://github.com/Batoa7/lab16/pull/3 |

---

## Алхам 1: Эхлэлийн хэмжилт

`results/mvn-verify-start.txt` — starter-ийн 8 тест бүгд ногоон:

```
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

`results/jacoco-start.csv` — **LINE_MISSED = 0, LINE_COVERED = 18** (мөрийн хамралт 100%):

```
GROUP,PACKAGE,CLASS,INSTRUCTION_MISSED,INSTRUCTION_COVERED,BRANCH_MISSED,BRANCH_COVERED,LINE_MISSED,LINE_COVERED,COMPLEXITY_MISSED,COMPLEXITY_COVERED,METHOD_MISSED,METHOD_COVERED
lab16-final,mn.edu.must.sqat,TicketPricing,0,61,1,15,0,18,1,10,0,3
```

`results/pit-start.txt`:

```
>> Line Coverage (for mutated classes only): 18/18 (100%)
>> Generated 31 mutations Killed 23 (74%)
>> Mutations with no coverage 0. Test strength 74%
```

Хамралт 100% байхад код **алдаатай** байсан бөгөөд 8 мутант амьд үлдсэн — тестүүд кодыг ажиллуулж байсан ч зааг утгыг шалгаагүй.

---

## Хэсэг 1: Тест дизайн

[`test-design.md`](test-design.md) — `basePrice`-д 6 EP анги (E1–E6), `finalPrice`-д 6 нэмэлт анги (F1–F6), 9 зааг (BVA), 21 мөр тестийн төлөвлөгөө. Хүлээгдэх утгуудыг зөвхөн спецификациас тооцсон. Энэ файлыг PR #1-ийн **эхний commit**-оор, тестүүдээс өмнө оруулсан (`git log` дээр `docs: test design` → `test: ...`).

---

## Хэсэг 2: Хамгаалагдсан main

Ruleset `protect-main` (Target: `main`, Enforcement: **Active**):

- Require a pull request before merging — Required approvals: **0** (ганцаарчилсан ажил)
- Require status checks to pass — **build**, branch up to date байх
- Block force pushes, Restrict deletions
- Bypass list: **хоосон**

`main` руу шууд push хийхэд татгалзсан (`results/direct-push-rejected.txt`):

```
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
error: failed to push some refs to 'https://github.com/Batoa7/lab16.git'
```

---

## Хэсэг 3: PR #1 — тестүүд алдааг илчилнэ

`test-design.md`-ийн төлөвлөгөөг `@ParameterizedTest` + `@CsvSource` / `@ValueSource`-ээр JUnit тест болгосон; эхлэлийн 8 тестийг регресс болгон хадгалсан. Нийт **29** тест.

`results/mvn-test-red.txt`:

```
[ERROR]   TicketPricingTest.basePriceAtBoundaries:85 expected: <5000> but was: <0>
[ERROR]   TicketPricingTest.basePriceAtBoundaries:85 expected: <4000> but was: <10000>
[ERROR]   TicketPricingTest.finalPriceCombinations:110 expected: <12000> but was: <10500>
[ERROR]   TicketPricingTest.finalPriceCombinations:110 expected: <6000> but was: <5250>
[ERROR]   TicketPricingTest.finalPriceCombinations:110 expected: <10200> but was: <8925>
[ERROR]   TicketPricingTest.finalPriceCombinations:110 expected: <4080> but was: <3570>
[ERROR] Tests run: 29, Failures: 6, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

**6 тест унасан, гэхдээ алдаа 3** — нэг алдаа (амралтын өдрийн нэмэгдэл) дөрвөн тестийг унагасан.

### Алдааны хүснэгт

| Алдаа № | Мөр / код | Спецификаци юу гэдэг | Тест яаж барив (`results/mvn-test-red.txt`) | Төрөл | Засварын commit |
|---|---|---|---|---|---|
| 1 | `TicketPricing.java:36` — `if (age <= 6)` | 0–5 нас үнэгүй, 6–17 нас 5000 | `basePriceAtBoundaries` [age = 6]: `expected: <5000> but was: <0>` | Зааг (off-by-one, `<=`) | `fix: bug #1 ...` |
| 2 | `TicketPricing.java:42` — `if (age > 65)` | 65–120 нас 4000 | `basePriceAtBoundaries` [age = 65]: `expected: <4000> but was: <10000>` | Зааг (`>` ↔ `>=`) | `fix: bug #2 ...` |
| 3 | `TicketPricing.java:55` — `price + price / 20` | weekend бол суурь үнэ дээр **20%** нэмэгдэл | `finalPriceCombinations` [30, true, 1]: `expected: <12000> but was: <10500>`; мөн [12, true, 1] `<6000>`/`<5250>`, [30, true, 10] `<10200>`/`<8925>`, [70, true, 10] `<4080>`/`<3570>` | Буруу тогтмол (`/ 20` = 5%, `/ 5` = 20%) | `fix: bug #3 ...` |

Засвар бүрийг **тусдаа commit**-оор, зөвхөн `src/main`-ийг өөрчилж хийсэн; commit бүрийн дараа push хийж PR-ын Checks-д улаан → улаан → улаан → **ногоон** түүх үлдсэн:

```diff
-        if (age <= 6) {
+        if (age <= 5) {
...
-        if (age > 65) {
+        if (age >= 65) {
...
-            price = price + price / 20;
+            price = price + price / 5;
```

`results/mvn-verify-fixed.txt` — бүх тест ногоон, хамралтын хаалга давсан:

```
[INFO] You have 0 Checkstyle violations.
[INFO] Tests run: 29, Failures: 0, Errors: 0, Skipped: 0
[INFO] All coverage checks have been met.
[INFO] BUILD SUCCESS
```

### Self-review (PR #1)

PR #1-ээ `review-checklist.md`-ийн 6 чиглэлээр өөрөө шалгаж **Files changed** дээр мөр бүрт inline сэтгэгдэл бичиж, хариулсан:

| # | Мөр | Олдвор | Checklist-ийн чиглэл | Хариу |
|---|---|---|---|---|
| 1 | `TicketPricingTest.java:62` | `weekendCostsMore` зөвхөн чиглэлийг (`>`) шалгадаг сул assert — 5% нэмэгдэлтэй алдаатай кодыг ч давуулсан | 2. Тестүүд | Регресс болгон хадгалсан (лабын шаардлага); яг хэмжээг `finalPriceCombinations`-д, PR #2-т `weekendSurchargeIsExactlyTwentyPercent`-ээр шалгасан |
| 2 | `TicketPricing.java:55` | `price / 5` бүхэл хуваалт — 5-д хуваагдахгүй үнэд таслагдах уу? | 1. Зөв байдал | Спецификаци "бүх тооцоо int" гэсэн; бүх суурь үнэ (0, 5000, 10000, 4000) 5-д хуваагддаг тул нэмэгдэл яг 20% |
| 3 | `TicketPricing.java:36` | 5000, 10000, 4000 гэх мэт "шидэт тоо" нэргүй | 3. Уншигдах байдал | Няцаасан — PR #1-ийн зорилго зөвхөн алдаа засах (src/main-ийн зөвхөн алдаатай мөрүүд); нэрлэсэн тогтмол болгох нь тусдаа refactor |

---

## Хэсэг 4: PR #2 — mutation score

PR #1 merge хийгдсэний дараа `main` дээрээс:

| Хэмжилт | Файл | Generated | Killed | Score |
|---|---|---|---|---|
| Starter (алдаатай код, 8 тест) | `results/pit-start.txt` | 31 | 23 | **74%** |
| PR #1-ийн дараа (засварласан код) | `results/pit-before.txt` | 31 | 31 | **100%** |
| PR #2-ын дараа | `results/pit-after.txt` | 31 | 31 | **100%** |

```
# results/pit-before.txt
>> Line Coverage (for mutated classes only): 18/18 (100%)
>> Generated 31 mutations Killed 31 (100%)
>> Mutations with no coverage 0. Test strength 100%
>> Ran 137 tests (4.42 tests per mutation)
```

```
# results/pit-after.txt
>> Line Coverage (for mutated classes only): 18/18 (100%)
>> Generated 31 mutations Killed 31 (100%)
>> Mutations with no coverage 0. Test strength 100%
>> Ran 134 tests (4.32 tests per mutation)
```

**Алсан мутантууд:** Starter дээр (`pit-start`) 8 мутант амьд үлдсэн. PR #1-ийн дараа засварласан код дээр яг тэр байрлал, төрлийн мутантуудыг PR #1-ийн тестүүд бүгдийг нь алсан тул PR #2 эхлэхэд амьд мутант үлдээгүй (`pit-before` = 100%; алсан тестийг PIT-ийн XML тайлангийн `killingTests`-ээс авав):

| Мөр | Starter дээр амьд байсан мутант (PIT) | Яагаад starter-т амьд байсан | Засварласан код дээр алсан тест (PR #1) |
|---|---|---|---|
| 33 | `age < 0`, `age > 120` — changed conditional boundary (×2) | 0, 120 насыг тестлээгүй | `basePriceAtBoundaries` |
| 33 | `age > 120` — removed conditional (false) | 121-ийг тестлээгүй | `basePriceOutOfRangeThrows`, `finalPriceInvalidAgeThrows` |
| 36 | багачуудын зааг — changed conditional boundary | 5/6 заагийг тестлээгүй | `basePriceAtBoundaries` |
| 39 | `age <= 17` — changed conditional boundary | 17/18 заагийг тестлээгүй | `basePriceAtBoundaries` |
| 42 | ахмадын зааг — changed conditional boundary | 64/65 заагийг тестлээгүй | `basePriceAtBoundaries` |
| 55 | нэмэгдлийн хуваалт — replaced integer division with multiplication | `weekendCostsMore` зөвхөн `>`-ийг шалгадаг | `finalPriceCombinations` |
| 57 | `groupSize >= 10` — removed conditional (true) | groupSize 1–9-ийн яг үнийг шалгаагүй | `finalPriceCombinations` |

Бүх мутант үхсэн тул алах шинэ мутант байгаагүй. Гэвч starter-ийн `weekendCostsMore` нь зөвхөн чиглэлийг шалгадаг сул тест хэвээр байсан тул PR #2-т амралтын өдрийн нэмэгдлийн **яг хэмжээг** насны гурван ангид (`12 → 6000`, `30 → 12000`, `70 → 4800`) шалгадаг `weekendSurchargeIsExactlyTwentyPercent` тест нэмсэн. Score 100% хэвээр (31/31), харин тест нэг мутантыг илүү олон тестээр барьдаг болсон (`Ran ... tests per mutation` өссөн) — нэмэгдлийн хэмжээ буруу болбол ганц `finalPriceCombinations`-аас хамаарахгүй.

---

## Дүгнэлт

Спецификациас EP + BVA-аар гаргасан зааг тестүүд гурван алдааг бүгдийг нь олсон: 6 ба 65 насны off-by-one хоёр алдааг зааг утгын тест (5/6, 64/65), амралтын өдрийн 5% ↔ 20% тогтмолын алдааг яг утгатай `assertEquals` тест барьсан. Starter-ийн 8 "ногоон" тест юу ч олоогүй, учир нь тэд ангиудын *дундаас* (3, 12, 30, 70 нас) аюулгүй утга авсан бөгөөд алдаа яг заагууд дээр байсан; амралтын өдрийн тест нь зөвхөн "илүү үнэтэй" гэдгийг шалгадаг сул assert байсан тул 5% нэмэгдлийг ч зөв гэж давуулсан. Хамралт 100% (LINE_MISSED = 0) байхад код алдаатай, mutation score 74% байсан нь хамралт зөвхөн "мөр ажилласан уу"-г, харин mutation score "тест алдааг барих уу"-г хэмждэг ялгааг харуулсан. PIT-ийн амьд 8 мутант нь бодит алдаануудын яг байрлалыг (36, 42, 55-р мөр) заасан тул mutation testing нь сул тестийг олох хэрэгсэл болохоос гадна алдаа нуугдсан газрыг ч зааж өгдөг. Тестийг кодоос *өмнө* дизайн хийснээр хүлээгдэх утгыг кодоос биш спецификациас тооцож, кодын алдааг "зөв" гэж түгжихээс сэргийлсэн. Алдаа бүрийг тусдаа commit-оор зассан нь PR-ын Checks дээр улаан → ногоон түүх, алдаа ба засварын нэг-нэгийн холбоосыг үлдээсэн бөгөөд review хийхэд хялбар болгосон. Хамгаалагдсан `main`, PR, ногоон CI-ийн хаалганууд нь улаан тесттэй кодыг санамсаргүй merge хийх боломжийг бүрэн хаасан. Бодит ажилд энэ урсгалыг шинэ функц бүрд хэрэглэнэ: спецификациас EP/BVA хүснэгт гаргаж, тестийг түрүүлж бичин улаан болгоод, кодыг засаж ногоон болгож, PIT-ээр тестийн чанарыг баталгаажуулж, бүгдийг review-тэй PR-аар оруулна. Ингэснээр "тест ногоон" гэдэг нь "код зөв" гэсэн үгтэй аль болох ойртоно.

---

## Нэмэлт даалгавар (б): property-based шалгалт

`finalPrice`-д зургаан шинж чанар (property) томьёолж, тогтмол seed-тэй (`16`) 10 000 санамсаргүй оролтоор (нас 0–120, weekend, groupSize 1–30) шалгадаг жижиг random-search тест бичсэн: [`TicketPricingPropertyTest.java`](src/test/java/mn/edu/must/sqat/TicketPricingPropertyTest.java).

| # | Шинж чанар | Starter (алдаатай) код | Засварласан код |
|---|---|---|---|
| P1 | Үр дүн хэзээ ч сөрөг биш | 0 / 10000 зөрчил | 0 / 10000 зөрчил |
| P2 | Бүлгийн хөнгөлөлттэй үнэ (10) <= хөнгөлөлтгүй (1) | 0 / 10000 зөрчил | 0 / 10000 зөрчил |
| P3 | Амралтын өдрийн үнэ >= ажлын өдрийн | 0 / 10000 зөрчил | 0 / 10000 зөрчил |
| P4 | weekend = false, groupSize = 1 үед finalPrice == basePrice | 0 / 10000 зөрчил | 0 / 10000 зөрчил |
| P5 | Амралтын өдрийн нэмэгдэл яг 20% (`base + base / 5`) | 9404 / 10000 зөрчил | 0 / 10000 зөрчил |
| P6 | 10 ба 50 хүний бүлгийн үнэ ижил | 0 / 10000 зөрчил | 0 / 10000 зөрчил |

Гаралт: `results/property-check-starter.txt` (starter-ийн `TicketPricing.java` дээр түр ажиллуулсан), `results/property-check.txt` (засварласан код).

"Үр дүн сөрөг биш" (P1), "бүлгийн хөнгөлөлттэй үнэ хөнгөлөлтгүйгээс их биш" (P2), "амралтын өдөр үнэтэй биш" (P3) гэх мэт *чиглэлийн* шинж чанарууд алдаатай кодон дээр ч бүгд биелсэн — 5% нэмэгдэл ч "илүү үнэтэй" гэдгийг хангадаг тул тэд starter-ийн `weekendCostsMore` шиг сул байсан. Зөвхөн спецификацийн *яг хэмжээг* илэрхийлсэн P5 (`base + base / 5`) нь bug #3-ыг санамсаргүй оролтын 94% (9404 / 10000)-д барьсан. Харин зааг дээр амьдардаг bug #1 (6 нас), bug #2 (65 нас)-ыг эдгээр шинж чанарууд огт барьсангүй, учир нь тэдгээр нь насны ангиудын хоорондох харьцааг биш, ангийн дотоод нийцлийг шалгадаг. Иймээс property-based тест нь олон оролтоор "яг хэмжээ"-ний алдааг хурдан олдог ч зааг утгын алдааг олоход EP/BVA-ийн зорилтот тестийг орлохгүй — хоёр техник бие биеэ нөхдөг.
