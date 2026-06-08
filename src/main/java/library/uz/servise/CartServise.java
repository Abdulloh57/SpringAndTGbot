package library.uz.servise;

import library.uz.dao.CartDatabase;
import library.uz.dto.CartItemDto;
import library.uz.model.Cart;
import library.uz.model.CartItem;
import library.uz.model.CartStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CartServise {
    private final CartDatabase repository;
    public int createCart(Long chatId){
        Cart cart = new Cart();
        cart.setChatId(chatId);
        cart.setStatus(CartStatus.ACTIVE);
        cart.setLocalDateTime(LocalDateTime.now());
        repository.createCart(cart);
        return cart.getId();
    }

    public Cart getCartByChatId(Long chatId){
        return repository.getCartByChatId(chatId);
    }
    public void addCartItem(CartItem cartItem){
        repository.addCartItem(cartItem);
    }

    public List<CartItem> getCartItemsByCartId(int cartId){
        return repository.getCartItemsByCartId(cartId);
    }

    public List<CartItemDto> getCartProducts(int cartId){
        return repository.getCartProducts(cartId);
    }

    public String[][] makeString(List<CartItemDto> cartProducts) {

        String[][] matrix = new String[cartProducts.size()][2];

        int i = 0;

        for (CartItemDto cartItemDao : cartProducts) {

            matrix[i] = new String[]{
                    cartItemDao.getName(),
                    String.valueOf(cartItemDao.getCartItemId())
            };

            i++;
        }

        return matrix;
    }

    public void deleteCartItem(int cartItemId) {
        repository.deleteCartItem(cartItemId);
    }

    public boolean updateStatusCart(int cartId , CartStatus status) {
        return repository.updateStatusCart(cartId, status);
    }
}
