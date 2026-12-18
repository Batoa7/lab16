# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Спецификаци — `TicketPricing.java`-гийн Javadoc. Хүлээгдэх үр дүнг бүгдийг нь **спецификациас** тооцсон, кодоос биш.

## 1. Equivalence partitioning — ангиуд

`basePrice(age)`:

| № | Анги | Муж | Хүлээгдэх үр дүн |
|---|------|-----|------------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException |
| E2 | Багачууд | 0 <= age <= 5 | 0 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException |

`finalPrice(age, weekend, groupSize)`-ийн нэмэлт хэмжигдэхүүнүүд:

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F2 | Жижиг бүлэг | 1 <= groupSize <= 9 | хөнгөлөлтгүй |
| F3 | Том бүлэг | groupSize >= 10 | нэмэгдлийн дараах үнээс 15% хөнгөлөлт (`price * 85 / 100`) |
| F4 | Ажлын өдөр | weekend = false | нэмэгдэлгүй |
| F5 | Амралтын өдөр | weekend = true | суурь үнэ дээр 20% нэмэгдэл (`price + price / 5`) |
| F6 | Хүчингүй нас | age E1 эсвэл E6 | basePrice-аас IllegalArgumentException |

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| E1 / E2 | -1, 0 | Хүчингүй / багачуудын зааг |
| E2 / E3 | 5, 6 | Багачууд (0) / хүүхэд (5000) |
| E3 / E4 | 17, 18 | Хүүхэд (5000) / том хүн (10000) |
| E4 / E5 | 64, 65 | Том хүн (10000) / ахмад (4000) |
| E5 / E6 | 120, 121 | Ахмад / хүчингүй дээд |
| F1 / F2 | groupSize 0, 1 | Хүчингүй / хамгийн жижиг хүчинтэй бүлэг |
| F2 / F3 | groupSize 9, 10 | Хөнгөлөлтгүй / 15% хөнгөлөлт |
| F4 / F5 | weekend false, true | Нэмэгдлийн хэмжээ яг 20% эсэх |
| F5 × F3 | weekend true + groupSize 10 | Дараалал: эхлээд +20%, дараа нь −15% |

## 3. Тестийн төлөвлөгөө

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх |
|----|----------|------------------|-----------|
| T1 | basePrice(-1) | IllegalArgumentException | E1, зааг -1/0 |
| T2 | basePrice(0) | 0 | E2 доод зааг |
| T3 | basePrice(5) | 0 | E2 дээд зааг |
| T4 | basePrice(6) | 5000 | E3 доод зааг |
| T5 | basePrice(17) | 5000 | E3 дээд зааг |
| T6 | basePrice(18) | 10000 | E4 доод зааг |
| T7 | basePrice(64) | 10000 | E4 дээд зааг |
| T8 | basePrice(65) | 4000 | E5 доод зааг |
| T9 | basePrice(120) | 4000 | E5 дээд зааг |
| T10 | basePrice(121) | IllegalArgumentException | E6, зааг 120/121 |
| T11 | finalPrice(30, false, 0) | IllegalArgumentException | F1, зааг 0/1 |
| T12 | finalPrice(30, false, 1) | 10000 | F2 доод зааг, F4 |
| T13 | finalPrice(30, false, 9) | 10000 | F2 дээд зааг |
| T14 | finalPrice(30, false, 10) | 8500 | F3 доод зааг |
| T15 | finalPrice(30, true, 1) | 12000 | F5: 10000 + 20% |
| T16 | finalPrice(12, true, 1) | 6000 | F5, хүүхэд: 5000 + 20% |
| T17 | finalPrice(30, true, 10) | 10200 | F5 × F3: 12000 × 85 / 100 |
| T18 | finalPrice(70, true, 10) | 4080 | F5 × F3, ахмад: 4800 × 85 / 100 |
| T19 | finalPrice(3, true, 10) | 0 | E2 × F5 × F3 |
| T20 | finalPrice(121, false, 1) | IllegalArgumentException | F6 |
| T21 | finalPrice(30, false, -1) | IllegalArgumentException | F1 |
