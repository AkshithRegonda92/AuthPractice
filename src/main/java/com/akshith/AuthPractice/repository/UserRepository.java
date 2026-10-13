package com.akshith.AuthPractice.repository;

import com.akshith.AuthPractice.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepository
{
    private final JdbcTemplate template;

    public UserRepository(JdbcTemplate template){
        this.template = template;
    }

    public int saveUser(String name,String email,String password_hash,boolean email_verified){
        String sql = "INSERT INTO users (name,email,password_hash,role,email_verified) VALUES (?,?,?,?,?)";

        return template.update(sql,name,email,password_hash,"STUDENT",email_verified);
    }

    public User findByEmail(String email){
        String sql = "SELECT * FROM users WHERE email = ?";

        List<User> users = template.query(sql,(rs,rowNum)->{
            User u = new User();
            u.setEmail(rs.getString("email"));
            u.setName(rs.getString("name"));
            u.setPasswordHash(rs.getString("password_hash"));
            u.setUserId(rs.getInt("id"));
            //u.setUserId(101);
            u.setRole(rs.getString("role"));

            return u;
        },email);

        return users.isEmpty() ? null : users.get(0);
    }

    public String findRoleById(int userId){
        String sql = "SELECT role FROM users WHERE id = ?";

        List<String> roles = template.query(
                sql,
                (rs,rowNum) -> {
                    return rs.getString("role");
                },
                userId
        );

        return roles.isEmpty() ? null : roles.get(0);
    }
}
