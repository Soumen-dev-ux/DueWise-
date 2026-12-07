
package com.duewise.bill;

import com.duewise.bill.dto.BillResponse;
import com.duewise.bill.dto.CreateBillRequest;
import com.duewise.bill.dto.UpdateBillRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BillService {

    private final BillRepository billRepository;

    public BillService(BillRepository billRepository) {
        this.billRepository = billRepository;
    }

    @Transactional
    public BillResponse create(CreateBillRequest request) {
        Bill bill = new Bill(
                request.title().trim(),
                request.amount(),
                request.dueDate(),
                request.category().trim()
        );

        return BillResponse.from(billRepository.save(bill));
    }

    public List<BillResponse> findAll() {
        return billRepository.findAll()
                .stream()
                .map(BillResponse::from)
                .toList();
    }

    public BillResponse findById(Long id) {
        return BillResponse.from(getBillOrThrow(id));
    }

    @Transactional
    public BillResponse update(Long id, UpdateBillRequest request) {
        Bill bill = getBillOrThrow(id);

        bill.setTitle(request.title().trim());
        bill.setAmount(request.amount());
        bill.setDueDate(request.dueDate());
        bill.setCategory(request.category().trim());
        bill.setPaid(request.paid());

        return BillResponse.from(billRepository.save(bill));
    }

    @Transactional
    public void delete(Long id) {
        Bill bill = getBillOrThrow(id);
        billRepository.delete(bill);
    }

    private Bill getBillOrThrow(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Bill not found: " + id
                ));
    }
}
