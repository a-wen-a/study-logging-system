package com.ilzu.studyloggingsystem.mapper;

import com.ilzu.studyloggingsystem.baen.DBUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper {
    public DBUser getUserByUserName(String userName);

    public void insertUser(DBUser dbUser);

    public void updateUser(DBUser dbUser);

    public void deleteUser(int userId);

    public DBUser getUserById(int userId);

    public void resetPassword(int userId, String password);


}
