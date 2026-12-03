package com.ilzu.studyloggingsystem.vo;

import com.ilzu.studyloggingsystem.baen.DBStudyLog;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.util.pattern.PathPattern;

import java.time.LocalDate;

@Valid
@Data
public class StudyLogVO {
    private int id;
    @NotNull(message = "用户id不能为空")
    private Integer userId;
    @NotBlank(message = "学习日志不能为空")
    private String studyLog;
    @NotNull(message = "学习时间不能为空")
    private LocalDate studyTime;

    public DBStudyLog transferToDBStudyLog() {
        return new DBStudyLog(this.id, this.userId, this.studyTime, this.studyLog);
    }
}
