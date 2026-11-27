package com.ilzu.studyloggingsystem.mapper;

import com.ilzu.studyloggingsystem.baen.DBStudyLog;
import com.ilzu.studyloggingsystem.baen.DBUser;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StudyLogMapper {
    public List<DBStudyLog> getStudyLogsByUserId(int userId);
    public void insertStudyLog(DBStudyLog dbStudyLog);
    public void deleteStudyLogById(int id);
    public void updateStudyLog(DBStudyLog dbStudyLog);
    public DBStudyLog getStudyLogById(int id);

    public void resetDate(int logId,LocalDate date);

    public void resetLogging(int logId,String logging);

    public void resetLoggingAndDate(int logId,LocalDate date,String logging);
}
