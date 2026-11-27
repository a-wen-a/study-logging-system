package com.ilzu.studyloggingsystem.controller;

import com.ilzu.studyloggingsystem.baen.DBStudyLog;
import com.ilzu.studyloggingsystem.common.R;
import com.ilzu.studyloggingsystem.service.StudyLogService;
import com.ilzu.studyloggingsystem.vo.StudyLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class StudyLogController {

    @Autowired
    StudyLogService studyLogService;

    @GetMapping("/studyLog/{userid}")
    public R<List> getStudyLog(@PathVariable("userid") int userId) {
        return studyLogService.getStudyLogsByUserId(userId);
    }

    @PostMapping("/studyLog")
    public R insertStudyLog(@RequestBody StudyLogVO studyLogVO) {
        return studyLogService.insertStudyLog(studyLogVO.transferToDBStudyLog());
    }

    @DeleteMapping("/studyLog/{id}")
    public R deleteStudyLog(@PathVariable("id") int id) {
        return studyLogService.deleteStudyLogById(id);
    }


    @PutMapping("/studyLog/Log")
    public R resetStudyLog(@RequestBody StudyLogVO studyLogVO) {
        return studyLogService.resetStudyLogging(studyLogVO.getId(), studyLogVO.getStudyLog());
    }

    @PutMapping("/studyLog/Date")
    public R resetStudyDate(@RequestBody StudyLogVO studyLogVO) {
        return studyLogService.resetStudyDate(studyLogVO.getId(), studyLogVO.getStudyTime());
    }

    @PutMapping("/studyLog/LoggingAndDate")
    public R resetStudyLoggingAndDate(@RequestBody StudyLogVO studyLogVO) {
        return studyLogService.resetStudyLoggingAndDate(studyLogVO.getId(), studyLogVO.getStudyLog(), studyLogVO.getStudyTime());
    }


}
