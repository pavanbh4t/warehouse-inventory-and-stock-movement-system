package com.example.warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
interface ItemRepo extends JpaRepository<Item,Long> { }
interface WarehouseRepo extends JpaRepository<Warehouse,Long> { }
interface ReceiptRepo extends JpaRepository<StockReceipt,Long> { }
interface IssueRepo extends JpaRepository<StockIssue,Long> { }
interface TransferRepo extends JpaRepository<StockTransfer,Long> { }
