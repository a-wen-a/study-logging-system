package com.ilzu.studyloggingsystem.baen;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class DBStudyLog {
    private Integer logId;
    private Integer userId;
    private LocalDate date;
    private String logging;
}
