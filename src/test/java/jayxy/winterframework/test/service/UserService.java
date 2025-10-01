package jayxy.winterframework.test.service;

import jayxy.winterframewrok.annotation.Component;

@Component
public class UserService {
    public String getUsername(Long id) {
        return "用户" + id;
    }
}
