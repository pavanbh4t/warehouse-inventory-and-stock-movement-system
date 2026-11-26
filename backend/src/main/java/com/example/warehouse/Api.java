package com.example.warehouse;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@RestController @RequestMapping("/api") @CrossOrigin(origins="http://localhost:4200")
class Api {
 private final ItemRepo items; private final WarehouseRepo warehouses; private final ReceiptRepo receipts; private final IssueRepo issues; private final TransferRepo transfers;
 Api(ItemRepo i, WarehouseRepo w, ReceiptRepo r, IssueRepo s, TransferRepo t){items=i;warehouses=w;receipts=r;issues=s;transfers=t;}
 private Item item(Long id){return items.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Item not found"));}
 private Warehouse wh(Long id){return warehouses.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Warehouse not found"));}
 @GetMapping("/items") List<Item> items(){return items.findAll();} @GetMapping("/items/{id}") Item itemGet(@PathVariable Long id){return item(id);}
 @PostMapping("/items") @ResponseStatus(HttpStatus.CREATED) Item createItem(@Valid @RequestBody Item x){x.itemId=null;return items.save(x);}
 @PutMapping("/items/{id}") Item updateItem(@PathVariable Long id,@Valid @RequestBody Item x){x.itemId=id;return items.save(x);}
 @DeleteMapping("/items/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteItem(@PathVariable Long id){items.delete(item(id));}
 @GetMapping("/warehouses") List<Warehouse> warehouses(){return warehouses.findAll();} @GetMapping("/warehouses/{id}") Warehouse whGet(@PathVariable Long id){return wh(id);}
 @PostMapping("/warehouses") @ResponseStatus(HttpStatus.CREATED) Warehouse createWh(@Valid @RequestBody Warehouse x){x.warehouseId=null;return warehouses.save(x);}
 @PutMapping("/warehouses/{id}") Warehouse updateWh(@PathVariable Long id,@Valid @RequestBody Warehouse x){x.warehouseId=id;return warehouses.save(x);}
 @DeleteMapping("/warehouses/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteWh(@PathVariable Long id){warehouses.delete(wh(id));}
 private BigDecimal balance(Long itemId,Long whId){BigDecimal b=BigDecimal.ZERO;for(var r:receipts.findAll())if(r.item.itemId.equals(itemId)&&r.warehouse.warehouseId.equals(whId))b=b.add(r.quantity);for(var s:issues.findAll())if(s.item.itemId.equals(itemId)&&s.warehouse.warehouseId.equals(whId))b=b.subtract(s.quantity);for(var t:transfers.findAll())if(t.status==TransferStatus.COMPLETED&&t.item.itemId.equals(itemId)){if(t.fromWarehouse.warehouseId.equals(whId))b=b.subtract(t.quantity);if(t.toWarehouse.warehouseId.equals(whId))b=b.add(t.quantity);}return b;}
 @GetMapping("/inventory/balances") List<Map<String,Object>> balances(@RequestParam(required=false) Long warehouseId){List<Map<String,Object>> out=new ArrayList<>();for(Item i:items.findAll())for(Warehouse w:warehouses.findAll())if(warehouseId==null||warehouseId.equals(w.warehouseId)){BigDecimal q=balance(i.itemId,w.warehouseId);out.add(Map.of("itemId",i.itemId,"itemCode",i.itemCode,"itemName",i.itemName,"warehouseId",w.warehouseId,"warehouseName",w.warehouseName,"quantity",q,"reorderLevel",i.reorderLevel,"lowStock",q.compareTo(i.reorderLevel)<=0));}return out;}
 @GetMapping("/stock-receipts") List<StockReceipt> receipts(){return receipts.findAll();}
 @PostMapping("/stock-receipts") @ResponseStatus(HttpStatus.CREATED) @Transactional StockReceipt createReceipt(@RequestBody MovementRequest x){StockReceipt r=new StockReceipt();r.number=x.number;r.item=item(x.itemId);r.warehouse=wh(x.warehouseId);r.movementDate=x.date;r.quantity=x.quantity;r.referenceNumber=x.reference;r.remarks=x.notes;return receipts.save(r);}
 @DeleteMapping("/stock-receipts/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @Transactional void deleteReceipt(@PathVariable Long id){StockReceipt r=receipts.findById(id).orElseThrow();if(balance(r.item.itemId,r.warehouse.warehouseId).subtract(r.quantity).signum()<0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Receipt is already consumed and cannot be removed");receipts.delete(r);}
 @GetMapping("/stock-issues") List<StockIssue> issues(){return issues.findAll();}
 @PostMapping("/stock-issues") @ResponseStatus(HttpStatus.CREATED) @Transactional StockIssue createIssue(@RequestBody MovementRequest x){Item i=item(x.itemId);Warehouse w=wh(x.warehouseId);if(balance(i.itemId,w.warehouseId).compareTo(x.quantity)<0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient stock");StockIssue s=new StockIssue();s.number=x.number;s.item=i;s.warehouse=w;s.movementDate=x.date;s.quantity=x.quantity;s.issuedTo=x.reference;s.purpose=x.notes;return issues.save(s);}
 @DeleteMapping("/stock-issues/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteIssue(@PathVariable Long id){issues.deleteById(id);}
 @GetMapping("/stock-transfers") List<StockTransfer> transfers(){return transfers.findAll();}
 @PostMapping("/stock-transfers") @ResponseStatus(HttpStatus.CREATED) @Transactional StockTransfer createTransfer(@RequestBody TransferRequest x){Item i=item(x.itemId);Warehouse from=wh(x.fromWarehouseId),to=wh(x.toWarehouseId);if(from.warehouseId.equals(to.warehouseId))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Source and destination must differ");if(balance(i.itemId,from.warehouseId).compareTo(x.quantity)<0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient source stock");StockTransfer t=new StockTransfer();t.number=x.number;t.item=i;t.fromWarehouse=from;t.toWarehouse=to;t.movementDate=x.date;t.quantity=x.quantity;t.status=x.status==null?TransferStatus.PENDING:x.status;if(t.status==TransferStatus.COMPLETED&&balance(i.itemId,from.warehouseId).compareTo(x.quantity)<0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient source stock");return transfers.save(t);}
 @PutMapping("/stock-transfers/{id}/status") @Transactional StockTransfer transferStatus(@PathVariable Long id,@RequestParam TransferStatus status){StockTransfer t=transfers.findById(id).orElseThrow();if(t.status==TransferStatus.COMPLETED&&status!=TransferStatus.COMPLETED&&balance(t.item.itemId,t.fromWarehouse.warehouseId).add(t.quantity).signum()<0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Transfer stock has already been consumed");if(status==TransferStatus.COMPLETED&&t.status!=TransferStatus.COMPLETED&&balance(t.item.itemId,t.fromWarehouse.warehouseId).compareTo(t.quantity)<0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient source stock");t.status=status;return transfers.save(t);}
 @DeleteMapping("/stock-transfers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void deleteTransfer(@PathVariable Long id){StockTransfer t=transfers.findById(id).orElseThrow();if(t.status==TransferStatus.COMPLETED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Cancel a completed transfer through status workflow");transfers.delete(t);}
 @GetMapping("/dashboard") Map<String,Object> dashboard(){long low=balances(null).stream().filter(x->Boolean.TRUE.equals(x.get("lowStock"))).count();return Map.of("itemCount",items.count(),"warehouseCount",warehouses.count(),"lowStockCount",low,"receiptCount",receipts.count(),"issueCount",issues.count(),"transferCount",transfers.count());}
 static class MovementRequest {public String number;public Long itemId,warehouseId;public LocalDate date=LocalDate.now();public BigDecimal quantity;public String reference,notes;}
 static class TransferRequest {public String number;public Long itemId,fromWarehouseId,toWarehouseId;public LocalDate date=LocalDate.now();public BigDecimal quantity;public TransferStatus status;}
}
