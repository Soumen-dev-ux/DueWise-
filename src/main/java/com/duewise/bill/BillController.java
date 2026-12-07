package com.duewise.bill;

import com.duewise.bill.dto.BillResponse;
import com.duewise.bill.dto.CreateBillRequest;
import com.duewise.bill.dto.UpdateBillRequest;
import jakarta.servlet.Servlet;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;


@RestController
@RequestMapping("/api/v1/bills")
public class BillController {
    private final BillService billService;
    public BillController(BillService billService){
        this.billService = billService;
    }
    @PostMapping
    public ResponseEntity<BillResponse> create(
            @Valid @RequestBody CreateBillRequest request
            )
    {
        BillResponse created = billService.create(request);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public List<BillResponse> findAll(){
        return billService.findAll();
    }
    @GetMapping("/{id}")
    public BillResponse findById(@PathVariable Long id){
        return billService.findById(id);
    }

    @PutMapping("/{id}")
    public BillResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBillRequest request
            ){
        return billService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        billService.delete(id);
    }
}
