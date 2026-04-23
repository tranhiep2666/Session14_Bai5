Case 1: Vendor hết hàng giữa chừng
Vendor A OK
Vendor B fail
-> rollback toàn bộ

Case 2: Mất kết nối DB giữa transaction

-> transaction rollback tự động

Case 3: User nhập số âm / chữ
-> validate input, không thực hiện transaction

Case 4: Race condition (2 user mua cùng lúc)
-> dùng:
@Version (Optimistic Lock)
hoặc SELECT FOR UPDATE