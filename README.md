# SS14 Java Web Bai 4 - Gio hang tam va dong bo kho

Du an minh hoa co che giu hang tam 15 phut cho checkout:
- Tao reservation (ACTIVE) va tru ton kho kha dung ngay lap tuc.
- Thanh toan thanh cong thi chot don (CONFIRMED).
- Qua han/huy don thi hoan kho (EXPIRED/CANCELED).
- Scheduler chay dinh ky de quet reservation het han, tranh long-running transaction.

## Cac file chinh
- `phan1.txt`: phan tich I/O, 2 giai phap, so sanh va chot lua chon (khong co code)
- `src/main/java/.../cart/service/CartReservationService.java`: nghiep vu reserve/confirm/cancel/expire
- `src/main/java/.../cart/scheduler/ReservationExpirationScheduler.java`: job hoan kho tu dong
- `src/main/resources/schema.sql`: tao bang products/reservations/items
- `src/main/resources/data.sql`: du lieu mau

## API chinh
- `POST /api/reservations/reserve`
- `POST /api/reservations/{reservationId}/confirm`
- `POST /api/reservations/{reservationId}/cancel`

Reserve request:
```json
{
  "userId": "u01",
  "sessionId": "s01",
  "items": [
    { "productId": 1, "quantity": 2 }
  ]
}
```

## Test
Da co test tich hop cho 2 luong:
- Reserve -> Confirm
- Reserve -> Het han -> Auto release

Chay test bang Gradle wrapper.

