
package com.tiffinflow.billing.service;

import com.tiffinflow.billing.dto.*;
import com.tiffinflow.billing.entity.Bill;
import com.tiffinflow.billing.entity.BillOrder;
import com.tiffinflow.billing.entity.Payment;
import com.tiffinflow.billing.entity.PaymentAllocation;
import com.tiffinflow.billing.repository.BillOrderRepository;
import com.tiffinflow.billing.repository.BillRepository;
import com.tiffinflow.billing.repository.PaymentAllocationRepository;
import com.tiffinflow.billing.repository.PaymentRepository;
import com.tiffinflow.customer.Customer;
import com.tiffinflow.order.entity.DeliveryStatus;
import com.tiffinflow.order.entity.Order;
import com.tiffinflow.order.repository.OrderRepository;

import java.time.ZoneOffset;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.time.YearMonth;
import java.time.Instant;
import java.time.ZoneId;

@Service
public class BillingService {

    private final BillRepository billRepository;
    private final BillOrderRepository billOrderRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentAllocationRepository paymentAllocationRepository;
    private final EntityManager entityManager;

    public BillingService(
            BillRepository billRepository,
            BillOrderRepository billOrderRepository,
            OrderRepository orderRepository,
            PaymentRepository paymentRepository,
            PaymentAllocationRepository paymentAllocationRepository,
            EntityManager entityManager
    ) {
        this.billRepository = billRepository;
        this.billOrderRepository = billOrderRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.paymentAllocationRepository = paymentAllocationRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public void addDeliveredOrderToBill(Order order) {

        if (order == null || order.getId() == null) {
            throw new IllegalArgumentException("Invalid order");
        }

        if (order.getDeliveryStatus() != DeliveryStatus.DELIVERED) {
            throw new IllegalArgumentException(
                    "Only delivered orders can be added to a bill"
            );
        }

        lockCustomer(order.getCustomer().getId());

        if (billOrderRepository.existsByOrderId(order.getId())) {
            return;
        }

        LocalDate menuDate = order.getMenu().getMenuDate();
        LocalDate periodStart = menuDate.withDayOfMonth(1);
        LocalDate periodEnd = menuDate.withDayOfMonth(
                menuDate.lengthOfMonth()
        );

        Bill bill = findOrCreateBill(
                order.getCustomer(),
                periodStart,
                periodEnd
        );

        BillOrder billOrder = new BillOrder();
        billOrder.setBill(bill);
        billOrder.setOrder(order);

        billOrderRepository.save(billOrder);

        recalculateBillTotal(bill);
    }

    @Transactional
    public Bill generateMonthlyBill(
            Long customerId,
            LocalDate anyDateInMonth
    ) {

        if (customerId == null || anyDateInMonth == null) {
            throw new IllegalArgumentException(
                    "Customer ID and billing month are required"
            );
        }

        lockCustomer(customerId);

        LocalDate periodStart = anyDateInMonth.withDayOfMonth(1);
        LocalDate periodEnd = anyDateInMonth.withDayOfMonth(
                anyDateInMonth.lengthOfMonth()
        );

        Customer customer = entityManager.find(Customer.class, customerId);

        Bill bill = findOrCreateBill(
                customer,
                periodStart,
                periodEnd
        );

        List<Order> deliveredOrders =
                orderRepository
                        .findAllByCustomerIdAndDeliveryStatusAndMenuMenuDateBetween(
                                customerId,
                                DeliveryStatus.DELIVERED,
                                periodStart,
                                periodEnd
                        );

        for (Order order : deliveredOrders) {

            if (billOrderRepository.existsByOrderId(order.getId())) {
                continue;
            }

            BillOrder billOrder = new BillOrder();
            billOrder.setBill(bill);
            billOrder.setOrder(order);

            billOrderRepository.save(billOrder);
        }

        recalculateBillTotal(bill);

        return bill;
    }


    @Transactional(readOnly = true)
    public BillDetailsResponse getBillDetails(Long billId) {

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Bill not found"));

        List<BillDetailsResponse.IncludedOrder> orders =
                billOrderRepository.findAllByBillId(billId)
                        .stream()
                        .map(billOrder -> {
                            var order = billOrder.getOrder();

                            BigDecimal orderAmount = order.getItems().stream()
                                    .filter(item -> item.getParentOrderItem() == null)
                                    .map(item -> item.getLineTotal())
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                            return new BillDetailsResponse.IncludedOrder(
                                    order.getId(),
                                    order.getMenu().getMenuDate(),
                                    orderAmount
                            );
                        })
                        .toList();

        List<PaymentAllocation> billAllocations =
                paymentAllocationRepository.findAllByBillId(billId);

        BigDecimal paidAmount = billAllocations.stream()
                .map(PaymentAllocation::getAllocatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<BillDetailsResponse.PaymentDetails> payments =
                billAllocations.stream()
                        .map(allocation -> {
                            Payment payment = allocation.getPayment();

                            return new BillDetailsResponse.PaymentDetails(
                                    payment.getId(),
                                    allocation.getAllocatedAmount(),
                                    payment.getPaymentMethod(),
                                    payment.getPaymentDate().atOffset(ZoneOffset.UTC),
                                    payment.getReferenceNumber()
                            );
                        })
                        .toList();

        BigDecimal outstandingAmount = bill.getTotalAmount().subtract(paidAmount);

        return new BillDetailsResponse(
                bill.getId(),
                bill.getCustomer().getId(),
                bill.getPeriodStart(),
                bill.getPeriodEnd(),
                bill.getTotalAmount(),
                paidAmount,
                outstandingAmount,
                orders,
                payments
        );
    }


    @Transactional
    public PaymentResponse recordPayment(
            Long customerId,
            RecordPaymentRequest request
    ) {

        if (customerId == null || request == null || request.amount() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Customer ID and payment amount are required"
            );
        }

        BigDecimal amount = request.amount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount must be greater than zero"
            );
        }

        if (amount.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment amount cannot have more than two decimal places"
            );
        }

        // Serialize payment and billing operations for this customer.
        lockCustomer(customerId);

        Customer customer = entityManager.find(Customer.class, customerId);

        // Retrieve bills oldest first and lock them.
        List<Bill> bills =
                billRepository.findAllByCustomerIdOldestFirstForUpdate(
                        customerId
                );

        BigDecimal totalOutstanding = BigDecimal.ZERO;
        List<BigDecimal> outstandingAmounts = new ArrayList<>();

        // Calculate outstanding balance for every bill.
        for (Bill bill : bills) {

            BigDecimal alreadyPaid =
                    paymentAllocationRepository.findAllByBillId(bill.getId())
                            .stream()
                            .map(PaymentAllocation::getAllocatedAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal outstanding =
                    bill.getTotalAmount().subtract(alreadyPaid);

            if (outstanding.compareTo(BigDecimal.ZERO) < 0) {
                outstanding = BigDecimal.ZERO;
            }

            outstandingAmounts.add(outstanding);
            totalOutstanding = totalOutstanding.add(outstanding);
        }

        // Do not accept advance payments or excess payments.
        if (totalOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This customer has no outstanding balance"
            );
        }

        if (amount.compareTo(totalOutstanding) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment exceeds the total outstanding balance of "
                            + totalOutstanding
            );
        }

        // Save the payment only after all validations pass.
        Payment payment = new Payment();
        payment.setCustomer(customer);
        payment.setAmount(amount);
        payment.setPaymentMethod(request.paymentMethod().name());
        payment.setReferenceNumber(request.referenceNumber());
        payment.setNotes(request.notes());

        payment = paymentRepository.save(payment);

        BigDecimal remainingAmount = amount;

        List<PaymentResponse.AllocationDetails> allocationDetails =
                new ArrayList<>();

        // Allocate payment to the oldest bill first.
        for (int i = 0; i < bills.size(); i++) {

            if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            Bill bill = bills.get(i);
            BigDecimal outstanding = outstandingAmounts.get(i);

            if (outstanding.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal allocatedAmount =
                    remainingAmount.min(outstanding);

            PaymentAllocation allocation = new PaymentAllocation();
            allocation.setPayment(payment);
            allocation.setBill(bill);
            allocation.setAllocatedAmount(allocatedAmount);

            paymentAllocationRepository.save(allocation);

            BigDecimal outstandingAfterPayment =
                    outstanding.subtract(allocatedAmount);

            allocationDetails.add(
                    new PaymentResponse.AllocationDetails(
                            bill.getId(),
                            bill.getPeriodStart() + " to " + bill.getPeriodEnd(),
                            allocatedAmount,
                            outstandingAfterPayment
                    )
            );

            remainingAmount = remainingAmount.subtract(allocatedAmount);
        }

        return new PaymentResponse(
                payment.getId(),
                customerId,
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentDate().atOffset(ZoneOffset.UTC),
                allocationDetails
        );
    }


    @Transactional(readOnly = true)
    public List<PaymentHistoryResponse> getCustomerPaymentHistory(Long customerId) {

        List<Payment> payments =
                paymentRepository.findAllByCustomerIdOrderByPaymentDateDesc(customerId);

        return payments.stream()
                .map(payment -> {

                    List<PaymentHistoryResponse.AllocationDetails> allocations =
                            paymentAllocationRepository.findAllByPaymentId(payment.getId())
                                    .stream()
                                    .map(allocation -> new PaymentHistoryResponse.AllocationDetails(
                                            allocation.getBill().getId(),
                                            allocation.getBill().getPeriodStart()
                                                    + " to "
                                                    + allocation.getBill().getPeriodEnd(),
                                            allocation.getAllocatedAmount()
                                    ))
                                    .toList();

                    return new PaymentHistoryResponse(
                            payment.getId(),
                            payment.getAmount(),
                            payment.getPaymentMethod(),
                            payment.getPaymentDate().atOffset(ZoneOffset.UTC),
                            payment.getReferenceNumber(),
                            payment.getNotes(),
                            allocations
                    );
                })
                .toList();
    }


    @Transactional(readOnly = true)
    public MonthlyIncomeReportResponse getMonthlyIncomeReport(
            YearMonth month
    ) {

        if (month == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Report month is required"
            );
        }

        LocalDate periodStart = month.atDay(1);
        LocalDate periodEnd = month.atEndOfMonth();

        // Use Indian calendar dates for payment reporting.
        ZoneId indiaZone = ZoneId.of("Asia/Kolkata");

        Instant startInstant = periodStart
                .atStartOfDay(indiaZone)
                .toInstant();

        Instant endInstant = month.plusMonths(1)
                .atDay(1)
                .atStartOfDay(indiaZone)
                .toInstant();

        // Calculate delivered order value using menu dates.
        List<Order> deliveredOrders =
                orderRepository.findAllByDeliveryStatusAndMenuMenuDateBetween(
                        DeliveryStatus.DELIVERED,
                        periodStart,
                        periodEnd
                );

        BigDecimal deliveredOrderValue = deliveredOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .filter(item -> item.getParentOrderItem() == null)
                .map(item -> item.getLineTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Retrieve payments received during the selected month.
        List<Payment> payments =
                paymentRepository
                        .findAllByPaymentDateGreaterThanEqualAndPaymentDateLessThanOrderByPaymentDateAsc(
                                startInstant,
                                endInstant
                        );

        BigDecimal cashCollected = BigDecimal.ZERO;
        BigDecimal upiCollected = BigDecimal.ZERO;
        BigDecimal otherCollected = BigDecimal.ZERO;

        for (Payment payment : payments) {

            switch (payment.getPaymentMethod()) {
                case "CASH" ->
                        cashCollected = cashCollected.add(payment.getAmount());

                case "UPI" ->
                        upiCollected = upiCollected.add(payment.getAmount());

                case "OTHER" ->
                        otherCollected = otherCollected.add(payment.getAmount());

                default -> throw new IllegalStateException(
                        "Unknown payment method: " + payment.getPaymentMethod()
                );
            }
        }

        BigDecimal totalCollected =
                cashCollected.add(upiCollected).add(otherCollected);

        // Calculate current outstanding across all customer bills.
        BigDecimal totalOutstanding = BigDecimal.ZERO;

        List<Bill> allBills = billRepository.findAll();

        for (Bill bill : allBills) {

            BigDecimal paidAmount =
                    paymentAllocationRepository
                            .getTotalAllocatedAmountByBillId(bill.getId());

            BigDecimal outstanding =
                    bill.getTotalAmount().subtract(paidAmount);

            if (outstanding.compareTo(BigDecimal.ZERO) > 0) {
                totalOutstanding = totalOutstanding.add(outstanding);
            }
        }

        return new MonthlyIncomeReportResponse(
                periodStart,
                periodEnd,
                deliveredOrderValue,
                totalCollected,
                cashCollected,
                upiCollected,
                otherCollected,
                payments.size(),
                totalOutstanding
        );
    }


    private void lockCustomer(Long customerId) {

        Customer customer = entityManager.find(
                Customer.class,
                customerId,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found"
            );
        }
    }

    private Bill findOrCreateBill(
            Customer customer,
            LocalDate periodStart,
            LocalDate periodEnd
    ) {

        return billRepository
                .findByCustomerIdAndPeriodStartAndPeriodEnd(
                        customer.getId(),
                        periodStart,
                        periodEnd
                )
                .orElseGet(() -> {
                    Bill newBill = new Bill();
                    newBill.setCustomer(customer);
                    newBill.setPeriodStart(periodStart);
                    newBill.setPeriodEnd(periodEnd);
                    newBill.setTotalAmount(BigDecimal.ZERO);

                    return billRepository.save(newBill);
                });
    }

    private void recalculateBillTotal(Bill bill) {

        List<BillOrder> billOrders =
                billOrderRepository.findAllByBillId(bill.getId());

        BigDecimal total = billOrders.stream()
                .flatMap(billOrder ->
                        billOrder.getOrder().getItems().stream()
                )
                .filter(item -> item.getParentOrderItem() == null)
                .map(item -> item.getLineTotal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        bill.setTotalAmount(total);

        billRepository.save(bill);
    }
}
