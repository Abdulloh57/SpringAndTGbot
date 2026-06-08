package library.uz.dao;

import jakarta.transaction.Transactional;
import library.uz.dto.CartItemDto;
import library.uz.model.Cart;
import library.uz.model.CartItem;
import library.uz.model.CartStatus;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class CartDatabase {
    private final JdbcTemplate jdbcTemplate;
    private final SessionFactory sessionFactory;

    @Transactional
    public void createCart(Cart cart){
        sessionFactory.getCurrentSession().persist(cart);
    }
    @Transactional
    public Cart getCartByChatId(Long chatId) {
       return sessionFactory.getCurrentSession().createQuery("from Cart where chatId =: chatId", Cart.class)
               .setParameter("chatId",chatId).uniqueResult();
    }


    @Transactional
    public void addCartItem(CartItem cartItem) {
        sessionFactory.getCurrentSession().persist(cartItem);
    }


    @Transactional
    public List<CartItem> getCartItemsByCartId(int cartId) {
        return sessionFactory.getCurrentSession().createQuery("from CartItem where cartId =: cartId",CartItem.class)
                .setParameter("cartId",cartId).list();
    }

    public List<CartItemDto> getCartProducts(int cartId){
        String sql = "select * from getCartProducts(?)";
        return jdbcTemplate.query(sql ,(res, rowNum) -> new CartItemDto(
                res.getInt("id"),
                res.getInt("product_id"),
                res.getString("name"),
                res.getDouble("price"),
                res.getInt("quantity"),
                res.getInt("product_quantity")
        ),cartId);
    }
    @Transactional
    public void deleteCartItem(int cartItemId) {
        Session session = sessionFactory.getCurrentSession();
        CartItem cartItem = session.find(CartItem.class, cartItemId);
        session.remove(cartItem);
    }
    @Transactional
    public boolean updateStatusCart(int cartId , CartStatus status) {
        Cart cart = sessionFactory.getCurrentSession().find(Cart.class, cartId);
        cart.setStatus(status);
        return true;
    }
}
