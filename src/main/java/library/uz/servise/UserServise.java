package library.uz.servise;

import library.uz.dao.UserDataBase;
import library.uz.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.objects.Contact;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServise {
    private final UserDataBase repository;

    public void firstRegistration(Long chatId){
        User user = repository.getUser(chatId);
        if (user == null) {
            user = new User();
            user.setChatId(chatId);
            repository.fistRegistration(user);
        }
    }

    public User getUser(Long chatId){
        return repository.getUser(chatId);
    }

    public void finalRegistration(Long chatId, Contact contact) {
        repository.finalRegistration(chatId,contact);
    }

    public List<User> getAll(){
        return repository.getAll();
    }
}
