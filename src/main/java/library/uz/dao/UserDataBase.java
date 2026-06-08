package library.uz.dao;

import jakarta.transaction.Transactional;
import library.uz.exception.RecordNotFoundException;
import library.uz.model.User;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.telegram.telegrambots.meta.api.objects.Contact;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class UserDataBase {
    private final JdbcTemplate jdbcTemplate;
    private final SessionFactory sessionFactory;
    @Transactional
    public void fistRegistration(User user){
        sessionFactory.getCurrentSession().persist(user);

       // jdbcTemplate.update("insert into users(chat_id) values (?)",chatId);

    }

    @Transactional
    public User getUser(Long chatId){

        return sessionFactory.getCurrentSession().createQuery("from User where chatId =: chatId", User.class)
                .setParameter("chatId",chatId).uniqueResult();
    }

    @Transactional
    public void finalRegistration(Long chatId, Contact contact) {

        Session session =  sessionFactory.getCurrentSession();
        session.createQuery("from User where chatId =: chatId", User.class)
                .setParameter("chatId",chatId).uniqueResult();
        User user = getUser(chatId);
        if (user == null){
            throw new RecordNotFoundException("user not found");
        }
        user.setTgId(contact.getUserId());
        user.setFirstname(contact.getFirstName());
        user.setPhoneNumber(contact.getPhoneNumber());
       // session.persist(user);

    }

    @Transactional
    public List<User> getAll() {
        return sessionFactory.getCurrentSession().createQuery("from User", User.class).list();
    }
}
