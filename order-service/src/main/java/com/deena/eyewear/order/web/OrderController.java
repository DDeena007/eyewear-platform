package com.deena.eyewear.order.web;

import com.deena.eyewear.order.domain.PurchaseOrder;
import com.deena.eyewear.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Deena
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public PurchaseOrder place(@Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(request.customerName(), request.sku(), request.quantity());
    }

    @GetMapping
    public List<PurchaseOrder> list() {
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    public PurchaseOrder get(@PathVariable String id) {
        return orderService.findById(id);
    }
}
