package library.uz.dao;

import jakarta.transaction.Transactional;
import library.uz.exception.RecordNotFoundException;
import library.uz.model.Category;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class CategoryDatabase {
    private final SessionFactory sessionFactory;

    @Transactional
    public void addTopCategory(Category category){
        sessionFactory.getCurrentSession().persist(category);
   }

    @Transactional
    public void addCategory(Category category, int parentId){
        Session session = sessionFactory.getCurrentSession();
        Category parent = session.find(Category.class, parentId);
        if (parent == null) throw new RecordNotFoundException("Parent category not found");
        category.setCategory(parent);
        session.persist(category);
    }

    @Transactional
    public List<Category> getTopCategories(){
        return sessionFactory.getCurrentSession().createQuery("from Category where category is null", Category.class).list();
    }

    @Transactional
    public List<Category> getInnerCategories(int parent_id){
        return sessionFactory.getCurrentSession().createQuery("from Category  where category.id =: parentId", Category.class)
                .setParameter("parentId", parent_id).list();
    }


}
