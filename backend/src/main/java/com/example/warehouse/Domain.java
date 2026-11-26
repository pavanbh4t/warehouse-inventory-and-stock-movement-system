package com.example.warehouse;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name="items", uniqueConstraints=@UniqueConstraint(columnNames="itemCode"))
class Item {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long itemId;
 @NotBlank @Column(nullable=false,unique=true) String itemCode;
 @NotBlank @Column(nullable=false) String itemName;
 String category;
 @NotBlank @Column(nullable=false) String unit;
 @NotNull @DecimalMin("0.0") @Column(nullable=false) BigDecimal reorderLevel=BigDecimal.ZERO;
 boolean active=true;
}
@Entity @Table(name="warehouses",uniqueConstraints=@UniqueConstraint(columnNames="warehouseCode"))
class Warehouse {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long warehouseId;
 @NotBlank @Column(nullable=false,unique=true) String warehouseCode;
 @NotBlank @Column(nullable=false) String warehouseName;
 String address; String city; String contactPerson; boolean active=true;
}
@MappedSuperclass
abstract class MovementBase {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @NotBlank @Column(nullable=false,unique=true) String number;
 @ManyToOne(optional=false) Item item;
 @NotNull @Column(nullable=false) LocalDate movementDate;
 @NotNull @DecimalMin(value="0.0",inclusive=false) @Column(nullable=false,precision=14,scale=3) BigDecimal quantity;
}
@Entity @Table(name="stock_receipts")
class StockReceipt extends MovementBase { @ManyToOne(optional=false) Warehouse warehouse; String referenceNumber; String remarks; }
@Entity @Table(name="stock_issues")
class StockIssue extends MovementBase { @ManyToOne(optional=false) Warehouse warehouse; String issuedTo; String purpose; }
@Entity @Table(name="stock_transfers")
class StockTransfer extends MovementBase { @ManyToOne(optional=false) Warehouse fromWarehouse; @ManyToOne(optional=false) Warehouse toWarehouse; @Enumerated(EnumType.STRING) @Column(nullable=false) TransferStatus status=TransferStatus.PENDING; }
enum TransferStatus { PENDING, COMPLETED, CANCELLED }
