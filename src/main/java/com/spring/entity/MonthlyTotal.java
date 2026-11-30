package com.spring.entity;

import lombok.Data;

@Data
public class MonthlyTotal {
  private String categoryName;
  private Integer learningMonth;
  private Long totalTime;
}