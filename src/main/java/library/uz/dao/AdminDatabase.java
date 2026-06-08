package library.uz.dao;

import jakarta.transaction.Transactional;
import library.uz.dto.AdminLoginDto;
import library.uz.model.Admin;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.jspecify.annotations.NonNull;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class AdminDatabase {
    private final JdbcTemplate jdbcTemplate;
    private final SessionFactory sessionFactory;
    @Transactional
    public Admin login(@NonNull AdminLoginDto request){

        return sessionFactory.getCurrentSession().createQuery("from Admin where username =: username and password =: password", Admin.class)
                .setParameter("username" , request.username())
                .setParameter("password" , request.password()).uniqueResult();
    }
    @Transactional
    public void register(Admin admin) {
        sessionFactory.getCurrentSession()
                .persist(admin);
    }
}
