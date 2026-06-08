package library.uz.dao;

import jakarta.transaction.Transactional;
import library.uz.dto.ProductCreateDto;
import library.uz.exception.RecordNotFoundException;
import library.uz.model.Category;
import library.uz.model.Product;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ProductDatabase {

    private final JdbcTemplate jdbcTemplate;
    private final SessionFactory sessionFactory;
    @Transactional
    public void addProduct(Product product , int categoryId){
        Session session = sessionFactory.getCurrentSession();
        Category category = session.find(Category.class, categoryId);
        if (category == null) throw new RecordNotFoundException("Category not found");
        product.setCategory(category);
        session.persist(product);
    }
    @Transactional
    public List<Product> getByCategoryId(int categoryId){
        Session session = sessionFactory.getCurrentSession();
        Category category = session.find(Category.class, categoryId);

        return session.createQuery("from Product where category =: categoryId", Product.class)
                .setParameter("categoryId", category).list();
    }

    @Transactional
    public Product getProduct(int id){
        return sessionFactory.getCurrentSession().find(Product.class , id);
    }

    //    @Transactional
    public void changeStock(int orderId, boolean decrease){
        String sql = "";
        if (decrease) {
            sql = "update product p set quantity = p.quantity - o.quantity" +
                    "                 from order_item o" +
                    "                 where o.product_id = p.id and o.order_id = ?";

        }
        else  sql = "update product p set quantity = p.quantity + o.quantity" +
                "                 from order_item o" +
                "                 where o.product_id = p.id and o.order_id = ?";

        jdbcTemplate.update(sql , orderId);

    }
}
