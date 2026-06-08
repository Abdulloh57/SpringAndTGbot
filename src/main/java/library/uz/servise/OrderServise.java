package library.uz.servise;

import library.uz.dao.OrderDatabase;
import library.uz.dto.CartItemDto;
import library.uz.dto.OrderItemDto;
import library.uz.model.CartStatus;
import library.uz.model.Order;
import library.uz.model.OrderItem;
import library.uz.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServise {
    private final OrderDatabase repository;
    private final CartServise cartServise;
    private final ProductServise productServise;


    public List<Order> getOrdersByChatId(Long chatId){
        return repository.getOrdersByChatId(chatId);
    }

    public List<Order> getOrdersByUserId(int userId){
        return repository.gerOrdersByUserId(userId);
    }


    public List<Order> getAll(){
        return repository.getAll();
    }

    public boolean addOrder(int userId, int cartId){
        List<CartItemDto> cartProducts = cartServise.getCartProducts(cartId);

        double totalPrice = 0.0;
        for (CartItemDto item: cartProducts){
            totalPrice+= item.getPrice()*item.getQuantity();
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setStatus(OrderStatus.CREATED);
        order.setCreateAt(LocalDateTime.now());

         repository.addOrder(order);


        List<OrderItem> orderItems = cartProducts.stream()
                .map( item -> new OrderItem(
                        0,
                        order.getId(),
                        item.getProductId(),
                        item.getQuantity()
                )).toList();


        //order itemlarni qo'shish jarayoni
        repository.addOrderItems(orderItems);

        //product quantitylarni kamaytirish
        productServise.changStock(order.getId(), true);
       return cartServise.updateStatusCart(cartId , CartStatus.ORDERED);
    }

    public void updateStatus(Integer id, OrderStatus status) {
        repository.updateStatus(id,status);
        if (status == OrderStatus.CANCELED ){
            productServise.changStock(id ,false);
        }

    }



    public List<OrderItemDto> getOrderProducts(Integer id) {
        return repository.getOrderProducts(id);
    }
}
