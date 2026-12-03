package com.ilzu.studyloggingsystem.service;

import com.ilzu.studyloggingsystem.baen.DBStudyLog;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.mapper.StudyLogMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class StudyLogService {

    @Autowired
    StudyLogMapper StudyLog;



    public R<List> getStudyLogsByUserId(int userId) {
        log.debug("获取用户学习日志");
        return R.ok("获取用户学习日志成功", StudyLog.getStudyLogsByUserId(userId));
    }

    public R insertStudyLog(DBStudyLog dbStudyLog) {
        log.debug("添加用户学习日志");
        StudyLog.insertStudyLog(dbStudyLog);
        return R.ok("添加用户学习日志成功");
    }

    public R deleteStudyLogById(int id) {
        log.debug("删除用户学习日志");
        StudyLog.deleteStudyLogById(id);
        return R.ok("删除用户学习日志成功");
    }

    public R resetStudyDate(int logId, LocalDate date) {
        log.debug("重置用户学习日期");
        StudyLog.resetDate(logId, date);
        return R.ok("重置用户学习日期成功");
    }

    public R resetStudyLogging(int logId, String logging) {
        log.debug("重置用户学习日志");
        StudyLog.resetLogging(logId, logging);
        return R.ok("重置用户学习日志成功");
    }

    public R resetStudyLoggingAndDate(int logId, String logging, LocalDate date) {
        log.debug("重置用户学习日志和日期");
        StudyLog.resetLoggingAndDate(logId, date, logging);
        return R.ok("重置用户学习日志和日期成功");
    }


}
