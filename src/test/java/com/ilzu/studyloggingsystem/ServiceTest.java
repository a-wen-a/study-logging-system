package com.ilzu.studyloggingsystem;

import com.ilzu.studyloggingsystem.baen.DBStudyLog;
import com.ilzu.studyloggingsystem.service.LogInService;
import com.ilzu.studyloggingsystem.service.RegistrationService;
import com.ilzu.studyloggingsystem.service.StudyLogService;
import com.ilzu.studyloggingsystem.vo.StudyLogVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

@SpringBootTest
public class ServiceTest {
    @Autowired
    RegistrationService registrationService;

    @Autowired
    LogInService logInService;

    @Autowired
    StudyLogService studyLogService;

    @Test
    void test07() {
        StudyLogVO studyLogVO = new StudyLogVO();
        studyLogVO.setId(1);
        studyLogVO.setUserId(1);
        studyLogVO.setStudyLog("test");
        studyLogVO.setStudyTime(LocalDate.now());

        DBStudyLog dbStudyLog = studyLogVO.transferToDBStudyLog();
        System.out.println(dbStudyLog);
    }

    @Test
    void test06() {


        /*DBStudyLog dbStudyLog = new DBStudyLog();
        dbStudyLog.setDate(LocalDate.now());
        dbStudyLog.setLogging("test");
        dbStudyLog.setUserId(6);
        studyLogService.insertStudyLog(dbStudyLog);*/

        System.out.println(studyLogService.getStudyLogsByUserId(6));
    }

    /*@Test
    void test05() {
        System.out.println(logInService.logIn("lisi", "123456"));
    }

    @Test
    void test04() {
        logInService.logIn("test", "123456");
    }
*/
    /*@Test
    void test03() {
        System.out.println(logInService.logIn("test", "test"));
    }
*/


    /*@Test
    void test02() {
        registrationService.register("zhangsan", "125463");
    }*/

    /*@Test
    void test01() {
        registrationService.register("test", "test");
    }*/
}
