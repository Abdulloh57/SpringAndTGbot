package library.uz.TGbot;

import library.uz.TGbot.states.UserDataState;
import library.uz.TGbot.states.UserState;
import library.uz.dto.CartItemDto;
import library.uz.model.*;
import library.uz.model.User;
import library.uz.servise.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MyBot extends TelegramLongPollingBot {
    private final TOKEN token;
    private final CategoryServise categoryServise;
    private final ProductServise productServise;
    private final CartServise cartServise;
    private final UserServise userServise;
    private final OrderServise orderServise;
    HashMap<Long, UserDataState>  chatIdToUserState = new HashMap<>();
    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage()){
            Message message = update.getMessage();
            String text = message.hasText() ? message.getText() : "";
            Long chatId = message.getChatId();
            UserDataState userDataState = chatIdToUserState.get(chatId);
            if (userDataState == null){
                userDataState = new UserDataState(UserState.START);
                chatIdToUserState.put(chatId, userDataState);
                userServise.firstRegistration(chatId);
                execute(chatId,"Welcome!", null);
            }else {
                switch (userDataState.getUserState()){
                    case START -> execute(chatId,"Top categories",BotUtil.ctg(
                            categoryServise.getTopcategories(),4
                    ));
                }
            }
            if (message.hasContact()){
                Contact contact = message.getContact();
                userServise.finalRegistration(chatId, contact);
                List<CartItem> cartItemsByCartId = cartServise.getCartItemsByCartId(userDataState.getCurrentRecordId());
                execute(chatId ,"Muvaffaqiyatli ro'yxatdan o'tildi",
                        BotUtil.createReplyKeyboardMarkup(
                                new String[]{"Orders","Cart ("+cartItemsByCartId.size()+")"},
                                2) );
            }

            if (text.startsWith("Cart")){
                Cart cart = cartServise.getCartByChatId(chatId);
                System.out.println(cart);
                if (cart == null){
                    cartServise.createCart(chatId);
                    execute(chatId,"Savat bo'sh" ,null);
                    return;
                }
                List<CartItemDto> cartProducts = cartServise.getCartProducts(cart.getId());
                String cartText = BotUtil.showCart(cartProducts);
                updateState(chatId,UserState.SHOW_CART,cart.getId());
                execute(chatId, cartText,
                        BotUtil.getInlineRow(
                                new String[][]{
                                        {"Add order","A"+cart.getId()},
                                        {"Delete Product","D"+cart.getId()}})
                );
            }

            if (text.equals("Orders")){
                List<Order> orders = orderServise.getOrdersByChatId(chatId);
                String res = BotUtil.recyleOrder(orders);
                execute(chatId, res, null);
            }


            if (text.equals("/start")){
                updateState(chatId,UserState.START ,0);
                execute(chatId,"Top categories",BotUtil.ctg(
                        categoryServise.getTopcategories(),4
                ));
            }



        } else if (update.hasCallbackQuery()) {
            CallbackQuery callbackQuery = update.getCallbackQuery();
            Long chatId = callbackQuery.getMessage().getChatId();

            UserDataState userDataState = chatIdToUserState.get(chatId);
            callBackHandler(chatId,callbackQuery,userDataState);
        }
    }

    private void callBackHandler(Long chatId ,CallbackQuery callbackQuery,UserDataState userDataState){
        String callbackdata = callbackQuery.getData();
        switch (userDataState.getUserState()){
            case START -> {
                int id = Integer.parseInt(callbackdata);
                List<Category> innerCategories = categoryServise.getInnerCategories(id);
                if (innerCategories.isEmpty()){
                    execute(chatId,"There is no child categories" , BotUtil.ctg(categoryServise.getTopcategories(),4));
                }else {
                    execute(chatId,"Child categories",BotUtil.ctg(innerCategories,4));
                    updateState(chatId,UserState.SHOW_CATEGORY , id);
                }
            }

            case SHOW_CATEGORY -> {
                int id = Integer.parseInt(callbackdata);
                List<Product> products = productServise.getProducts(id);
                if (products.isEmpty())  execute(chatId,"There is no products" , null);
                else {
                    execute(chatId,"Products" ,BotUtil.ctg(products,4));
                    updateState(chatId , UserState.SHOW_PRODUCTS,id);
                }
            }

            case SHOW_PRODUCTS -> {
                int id = Integer.parseInt(callbackdata);
                updateState(chatId, UserState.SHOW_PRODUCT,id);
                sendProduct(id,chatId,null);
            }

            case SHOW_PRODUCT -> {
                String prefix = callbackdata.substring(0,3);


                switch (prefix){
                    case "dec" -> {
                        int quantity = userDataState.getQuantity();
                        if (quantity != 1) userDataState.setQuantity(quantity - 1);
                        Integer messageId = callbackQuery.getMessage().getMessageId();
                        sendProduct(userDataState.getCurrentRecordId(), chatId, messageId);
                    }
                    case "inc" -> {
                        Integer messageId = callbackQuery.getMessage().getMessageId();
                        int quantity = userDataState.getQuantity();
                        userDataState.setQuantity(quantity + 1);
                        sendProduct(userDataState.getCurrentRecordId(), chatId, messageId);
                    }

                    case "ADC" ->{
                        int productId = userDataState.getCurrentRecordId();
                        Product product = productServise.getProduct(productId);
                        int quantity = userDataState.getQuantity();
                        Cart cart = cartServise.getCartByChatId(chatId);
                        int cartId =0;
                        if (cart == null){
                            cartId = cartServise.createCart(chatId);
                        }else cartId = cart.getId();

                        if (quantity > product.getQuantity()){
                            execute(chatId,"Productlar soni yetmaydi" , null);
                            return;
                        }

                        CartItem cartItem = new CartItem(0,productId,cartId , userDataState.getQuantity());
                        cartServise.addCartItem(cartItem);
                        userDataState.setQuantity(1);
                        List<CartItem> cartItemsByCartId = cartServise.getCartItemsByCartId(cartId);
                        execute(chatId,"Savatga qo'shildi",BotUtil.createReplyKeyboardMarkup(new String[]{"Orders","Cart ("+cartItemsByCartId.size()+")"},2));
                    }

                    case "BCK" -> {
                        int productId = userDataState.getCurrentRecordId();
                        Product product = productServise.getProduct(productId);
                        List<Product> products = productServise.getProducts(product.getCategory().getId());
                        execute(chatId,"Products",BotUtil.ctg(products,4));
                        updateState(chatId,UserState.SHOW_PRODUCTS,product.getCategory().getId());
                    }

                    case "NXT" -> {
                        List<Category> topcategories = categoryServise.getTopcategories();
                        updateState(chatId,UserState.START,0);
                        execute(chatId,"Top categories",BotUtil.ctg(topcategories,4));
                    }
                }


            }



            case SHOW_CART -> {
                int cartId = Integer.parseInt(callbackdata.substring(1));
                if (callbackdata.startsWith("D")){
                    deleteCartItem(chatId,cartId);
                    updateState(chatId, UserState.DELETE_CART_ITEM ,cartId);
                    return;
                }
                addOrder(chatId,cartId);
            }

            case DELETE_CART_ITEM -> {
                int cartItemId = Integer.parseInt(callbackdata);
                cartServise.deleteCartItem(cartItemId);
                deleteCartItem(chatId, userDataState.getCurrentRecordId());
            }
        }
    }
    private void addOrder(Long chatId,int cartId){
        List<CartItemDto> cartProducts = cartServise.getCartProducts(cartId);

        //Bu qaysi productlarni soni yetmaydi shuni bilish uchun va xabardor qilish uchun bu haqida
        List<CartItemDto> notApproved = cartProducts.stream().filter(item -> item.getQuantity() > item.getProductQuantity()).toList();
        if (!notApproved.isEmpty()){
            String s = BotUtil.showCart(notApproved);
            execute(chatId, s+"\n————————————Bu productlar soni yetmaydi",
                    BotUtil.getInlineRow(
                            new String[][]{{"Delete Product","D"+cartId}}));
        }

        User user = userServise.getUser(chatId);
        if (user.getPhoneNumber() == null){
            execute(chatId,"Avval to'liq ro'yxatdan o'ting",BotUtil.requestContact());
            return;
        }
        boolean addOrder = orderServise.addOrder(user.getId(), cartId);
        if (addOrder){
            execute(chatId,"order muvaffaqiyatli yaratildi" ,
                    BotUtil.createReplyKeyboardMarkup(new String[]{"Orders","Cart (0)"},2));
        }else execute(chatId, "nimadur xato ketdi " ,null);

    }

    private void sendProduct (int productid, Long chatId ,Integer messageId) {
        final String BASE_PATH ="D:/Java/8-modul/HibernateProjeta/images/";
        Product product = productServise.getProduct(productid);

        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        inlineKeyboardMarkup.setKeyboard(rows);

        int qty = chatIdToUserState.get(chatId).getQuantity();
        qty = qty != 0 ? qty : 1;
        rows.add(
                BotUtil.getRow(new String[][]{
                        {"-", "dec"}, {String.valueOf(qty), "qty"}, {"+", "inc"}})
        );
        rows.add(BotUtil.getRow(new String[][]{
                {"Add Cart", "ADC" + productid},
                {"Back", "BCK" + product.getCategory().getId()},
                {"Bosh Menu", "NXT"}
        }));

        if (messageId != null) {
            editMessage(chatId, messageId, inlineKeyboardMarkup);
            return;
        }
        String text = "name: " + product.getName() +
                "\nPrice: " + product.getPrice()+
                "\nQuantity: "+product.getQuantity();


            InputFile inputFile = new InputFile(
                    new File(BASE_PATH+product.getImageUrl()));
            SendPhoto sendPhoto = new SendPhoto();
            sendPhoto.setReplyMarkup(inlineKeyboardMarkup);
            sendPhoto.setChatId(chatId);
            sendPhoto.setCaption(text);
            sendPhoto.setPhoto(inputFile);

            try {
                execute(sendPhoto);
            } catch (TelegramApiException e) {
                throw new RuntimeException(e);
            }


    }


    private void deleteCartItem(Long chatId,int cartId){
        List<CartItemDto> cartProducts = cartServise.getCartProducts(cartId);
        String deleteText = BotUtil.showCart(cartProducts);
        updateState(chatId,UserState.DELETE_CART_ITEM,cartId);
        execute(chatId,deleteText,BotUtil.getInlineRow(cartServise.makeString(cartProducts)));

    }

    private void execute(Long chatId, String text, ReplyKeyboard replyKeyboard) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chatId);
        sendMessage.setText(text);
        sendMessage.setReplyMarkup(replyKeyboard);
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }


    private void updateState(Long chatId,UserState state, int id){
        UserDataState userDataState = chatIdToUserState.get(chatId);
        userDataState.setUserState(state);
        userDataState.setCurrentRecordId(id);
    }


    private void editMessage (Long chatId, Integer messageId, InlineKeyboardMarkup inlineKeyboardMarkup){
        EditMessageReplyMarkup editMessageReplyMarkup =
                new EditMessageReplyMarkup();
        editMessageReplyMarkup.setChatId(chatId);
        editMessageReplyMarkup.setMessageId(messageId);
        editMessageReplyMarkup.setReplyMarkup(inlineKeyboardMarkup);

        try {
            execute(editMessageReplyMarkup);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public String getBotUsername() { return token.getBOT_USERNAME(); }

    @Override
    public String getBotToken() { return token.getBOT_TOKEN(); }
}
