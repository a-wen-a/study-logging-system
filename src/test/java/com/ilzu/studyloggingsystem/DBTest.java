package com.ilzu.studyloggingsystem;

import com.ilzu.studyloggingsystem.baen.DBStudyLog;
import com.ilzu.studyloggingsystem.baen.DBUser;
import com.ilzu.studyloggingsystem.mapper.StudyLogMapper;
import com.ilzu.studyloggingsystem.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


@SpringBootTest
public class DBTest {

    @Autowired
    UserMapper userMapper;

    @Autowired
    StudyLogMapper studyLogMapper;


    @Test
    void test08() {
        DBUser user = userMapper.getUserByUserName("zhangsan");
        List<DBStudyLog> logs = studyLogMapper.getStudyLogsByUserId(user.getUserId());
        DBStudyLog log = logs.getFirst();
        log.setLogging("学习了SSM的容器部分");
        studyLogMapper.updateStudyLog(log);
        System.out.println(studyLogMapper.getStudyLogById(log.getLogId()));
    }


    @Test
    void test07() {
        studyLogMapper.deleteStudyLogById(1);
        DBUser user = userMapper.getUserByUserName("zhangsan");
        System.out.println(studyLogMapper.getStudyLogsByUserId(user.getUserId()));
    }

    @Test
    void test06() {
        DBUser zhangsan = userMapper.getUserByUserName("zhangsan");
        DBStudyLog dbStudyLog = new DBStudyLog();
        dbStudyLog.setDate(LocalDate.now());
        dbStudyLog.setUserId(zhangsan.getUserId());
        dbStudyLog.setLogging("学习了SSM的AOP部分");
        studyLogMapper.insertStudyLog(dbStudyLog);

        System.out.println(studyLogMapper.getStudyLogsByUserId(zhangsan.getUserId()));
    }


    @Rollback(false)
    @Test
    void test05() {
        userMapper.deleteUser(3);
    }


    /*@Test
    void test04() {
        DBUser dbUser = new DBUser();
        dbUser.setPassword("123456");
        dbUser.setUsername("zhangsan");
        userMapper.insertUser(dbUser);
        System.out.println(userMapper.getUserByUserName("zhangsan"));



        DBStudyLog dbStudyLog = new DBStudyLog();
        dbStudyLog.setDate(LocalTime.now());
        dbStudyLog.setUserId(dbUser.getUserId());
        dbStudyLog.setLogging("学习了SSM的AOP部分");
        studyLogMapper.insertStudyLog(dbStudyLog);
        System.out.println(studyLogMapper.getStudyLogsByUserId(dbStudyLog.getUserId()));
    }*/

    @Test
    void test03() {
        DBUser zhangsan = userMapper.getUserByUserName("zhangsan");
        userMapper.deleteUser(zhangsan.getUserId());
        System.out.println(userMapper.getUserById(zhangsan.getUserId()));
    }

    @Test
    void test02() {
        String username = "zhangsan";
        DBUser dbUser = userMapper.getUserByUserName(username);
        dbUser.setPassword("222222");
        userMapper.updateUser(dbUser);
        System.out.println(userMapper.getUserById(dbUser.getUserId()));
    }

    @Test
    public void test01() {
        /*DBUser dbUser = new DBUser();
        dbUser.setPassword("123456");
        dbUser.setUsername("zhangsan");
        userMapper.insertUser(dbUser);*/
        System.out.println(userMapper.getUserByUserName("lisi"));
    }
}
