package com.clt.order_server.controller;

import com.clt.order_server.dto.OrderResponseDTO;
import com.clt.order_server.dto.ProductDTO;
import com.clt.order_server.entity.Order;
import com.clt.order_server.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;


@RestController
@RequestMapping("/orders")
public class OrderController {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private WebClient.Builder WebClientBuilder;

    //create a method to place order
    @PostMapping("/placeOrder")
    public Mono<ResponseEntity<OrderResponseDTO>> placeOrder(@RequestBody Order order){

        //Fetch product details from product
        return  WebClientBuilder.build().get().uri("http://localhost:8081/products/" + order.getProductId()).retrieve()
                .bodyToMono(ProductDTO.class).map(productDTO -> {
                   OrderResponseDTO responseDTO = new OrderResponseDTO();
                    responseDTO.setOrderId(order.getId());
                    responseDTO.setProductId(order.getProductId());
                    responseDTO.setQuantity(order.getQuantity());


                    responseDTO.setProductName(productDTO.getName());
                    responseDTO.setProductPrice(productDTO.getPrice());
                    responseDTO.setTotalPrice(order.getQuantity() * productDTO.getPrice());

                    orderRepository.save(order);
                    return ResponseEntity.ok(responseDTO);
                });
    }

    //Get All orders
    @GetMapping
    public List<Order> getAllOrders(){
        return orderRepository.findAll();
    }

}
