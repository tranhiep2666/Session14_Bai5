Các entity chính:
User
Wallet
Vendor
Product
Order
OrderDetail

Quan hệ:
User 1–1 Wallet
Vendor 1–n Product
Order 1–n OrderDetail
OrderDetail n–1 Product
Product n–1 Vendor

FLOW:
Console Menu
Controller
OrderService (Transaction chính)
VendorPaymentService (transaction con)
DAO / Repository
Database