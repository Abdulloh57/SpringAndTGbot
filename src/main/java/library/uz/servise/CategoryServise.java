package library.uz.servise;

import library.uz.dao.CategoryDatabase;
import library.uz.model.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServise {
    private final CategoryDatabase repository;

    public void addTopCategory(String name){
        Category category = new Category();
        category.setName(name);
        repository.addTopCategory(category);
    }

    public void addCategory(String name ,int parentId){
        Category category = new Category();
        category.setName(name);
        repository.addCategory(category,parentId);
    }

    public List<Category> getTopcategories(){
        return repository.getTopCategories();
    }

    public List<Category> getInnerCategories(int parentId){
        return repository.getInnerCategories(parentId);
    }
}
