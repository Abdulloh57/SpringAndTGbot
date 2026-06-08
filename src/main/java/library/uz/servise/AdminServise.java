package library.uz.servise;

import library.uz.dao.AdminDatabase;
import library.uz.dto.AdminLoginDto;
import library.uz.model.Admin;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminServise {
    private final AdminDatabase repository;

    public Admin login(AdminLoginDto request){
        return repository.login(request);
    }

    public void register(AdminLoginDto req) {
        Admin admin = new Admin();
        admin.setUsername(req.username());
        admin.setPassword(req.password());
        repository.register(admin);
    }
}
