package com.ilzu.studyloggingsystem.service;

import com.ilzu.studyloggingsystem.baen.DBStudyLog;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.mapper.StudyLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudyLogService {

    @Autowired
    StudyLogMapper StudyLog;



    public R<List> getStudyLogsByUserId(int userId) {
        return R.ok("获取用户学习日志成功", StudyLog.getStudyLogsByUserId(userId));
    }

    public R insertStudyLog(DBStudyLog dbStudyLog) {
        StudyLog.insertStudyLog(dbStudyLog);
        return R.ok("添加用户学习日志成功");
    }

    public R deleteStudyLogById(int id) {
        StudyLog.deleteStudyLogById(id);
        return R.ok("删除用户学习日志成功");
    }

    public R resetStudyDate(int logId, LocalDate date) {
        StudyLog.resetDate(logId, date);
        return R.ok("重置用户学习日期成功");
    }

    public R resetStudyLogging(int logId, String logging) {
        StudyLog.resetLogging(logId, logging);
        return R.ok("重置用户学习日志成功");
    }

    public R resetStudyLoggingAndDate(int logId, String logging, LocalDate date) {
        StudyLog.resetLoggingAndDate(logId, date, logging);
        return R.ok("重置用户学习日志和日期成功");
    }


}
