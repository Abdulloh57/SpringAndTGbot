package library.uz.servise;

import library.uz.dao.ProductDatabase;
import library.uz.dto.ProductCreateDto;
import library.uz.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServise {
    private final ProductDatabase repository;

    public void addProduct(ProductCreateDto req , String imageUrl){
        Product product = new Product();
        product.setName(req.name());
        product.setImageUrl(imageUrl);
        product.setPrice(req.price());
        product.setQuantity(req.quantity());
        repository.addProduct(product,req.categoryId());
    }

    public List<Product> getProducts(int id) {
        return repository.getByCategoryId(id);
    }

    public Product getProduct(int id){
        return repository.getProduct(id);
    }

    public void changStock(int orderId , boolean decrease){
        repository.changeStock(orderId, decrease);
    }



}
