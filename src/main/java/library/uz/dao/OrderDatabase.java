package library.uz.dao;

import jakarta.transaction.Transactional;
import library.uz.dto.OrderItemDto;
import library.uz.model.Order;
import library.uz.model.OrderItem;
import library.uz.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrderDatabase {
    private final JdbcTemplate jdbcTemplate;
    private final SessionFactory sessionFactory;

    @Transactional
    public void addOrder(Order order){
        sessionFactory.getCurrentSession().persist(order);
    }
    @Transactional
    public void addOrderItems(List<OrderItem> orderItems) {
        Session session = sessionFactory.getCurrentSession();
        for (OrderItem item: orderItems){
            session.persist(item);
        }
    }

    public List<Order> getOrdersByChatId(Long chatId) {

        String sql = "select o.id,o.user_id, o.total_price,o.status,o.create_at" +
                " from orders o inner join users u " +
                "on o.user_id = u.id where chat_id = ?";

        return jdbcTemplate.query(sql ,(res , rowNum) ->
                new Order(
                        res.getInt("id"),
                        res.getInt("user_id"),
                        res.getDouble("total_price"),
                        OrderStatus.valueOf(res.getString("status")),
                        res.getTimestamp("create_at").toLocalDateTime()
                ), chatId);
    }
    @Transactional
    public List<Order> gerOrdersByUserId(int userId){
        return sessionFactory.getCurrentSession().createQuery("from Order where userId =: userId",Order.class)
                .setParameter("userId",userId).list();
    }
    @Transactional
    public List<Order> getAll() {
      return sessionFactory.getCurrentSession()
              .createQuery("from Order", Order.class).list();
    }

    @Transactional
    public void updateStatus(Integer id, OrderStatus status) {
        Session session = sessionFactory.getCurrentSession();
        Order order = session.find(Order.class, id);
        order.setStatus(status);
    }

    //Buni joinlar bilan yozish kerak
    public List<OrderItemDto> getOrderProducts(Integer id) {
        String sql ="select p.id ,p.name, p.price , o.quantity from order_item o inner join product p on o.product_id = p.id where o.order_id = ?";
       return jdbcTemplate.query(sql,(res,rowNum) -> new OrderItemDto(
               res.getInt("id"),
               res.getString("name"),
               res.getDouble("price"),
               res.getInt("quantity")
       ), id);
    }
}
