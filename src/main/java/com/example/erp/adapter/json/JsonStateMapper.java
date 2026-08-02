package com.example.erp.adapter.json;

import com.example.erp.application.ErpState;
import com.example.erp.domain.CustomerId;
import com.example.erp.domain.Name;
import com.example.erp.domain.OrderId;
import com.example.erp.domain.OrderState;
import com.example.erp.domain.ProductId;
import com.example.erp.domain.Quantity;

final class JsonStateMapper {
  JsonState toJson(ErpState state) {
    return new JsonState(
        state.products().stream()
            .map(product -> new JsonState.JsonProduct(product.id().value(), product.name().value()))
            .toList(),
        state.customers().stream()
            .map(
                customer ->
                    new JsonState.JsonCustomer(customer.id().value(), customer.name().value()))
            .toList(),
        state.stock().stream()
            .map(stock -> new JsonState.JsonStock(stock.productId().value(), stock.quantity()))
            .toList(),
        state.orders().stream()
            .map(
                order ->
                    new JsonState.JsonOrder(
                        order.id().value(),
                        order.customerId().value(),
                        order.lines().stream()
                            .map(
                                line ->
                                    new JsonState.JsonLine(
                                        line.productId().value(), line.quantity().value()))
                            .toList(),
                        order.state().name()))
            .toList());
  }

  ErpState toCore(JsonState state) {
    return new ErpState(
        state.products().stream()
            .map(
                product ->
                    new ErpState.ProductSnapshot(
                        new ProductId(product.id()), new Name(product.name())))
            .toList(),
        state.customers().stream()
            .map(
                customer ->
                    new ErpState.CustomerSnapshot(
                        new CustomerId(customer.id()), new Name(customer.name())))
            .toList(),
        state.stock().stream()
            .map(
                stock ->
                    new ErpState.StockSnapshot(new ProductId(stock.productId()), stock.quantity()))
            .toList(),
        state.orders().stream()
            .map(
                order ->
                    new ErpState.OrderSnapshot(
                        new OrderId(order.id()),
                        new CustomerId(order.customerId()),
                        order.lines().stream()
                            .map(
                                line ->
                                    new ErpState.LineSnapshot(
                                        new ProductId(line.productId()),
                                        new Quantity(line.quantity())))
                            .toList(),
                        OrderState.valueOf(order.state())))
            .toList());
  }
}
