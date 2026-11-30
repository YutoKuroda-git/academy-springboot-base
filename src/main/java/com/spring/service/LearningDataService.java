package com.spring.service;

import com.spring.entity.LearningData;
import com.spring.form.LearningDataForm;
import com.spring.mapper.LearningDataMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.spring.entity.MonthlyTotal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LearningDataService {

  private final LearningDataMapper learningDataMapper;

  public boolean existsItemName(Long userId, Integer month, String itemName) {
    return learningDataMapper.countByItemName(userId, month, itemName) > 0;
  }

  public void register(Long userId, LearningDataForm form) {
    LearningData data = new LearningData();
    data.setUserId(userId);
    data.setCategoryId(form.getCategoryId());
    data.setItemName(form.getItemName().trim());
    data.setLearningTime(Integer.parseInt(form.getLearningTime()));
    data.setLearningMonth(form.getMonth());
    learningDataMapper.insert(data);
  }

  public LearningData updateLearningTime(Long userId, Long id, Integer learningTime) {
    LearningData data = learningDataMapper.findByIdAndUserId(id, userId);
    if (data == null) {
      return null;
    }
    learningDataMapper.updateLearningTime(id, userId, learningTime);
    data.setLearningTime(learningTime);
    return data;
  }

  public LearningData delete(Long userId, Long id) {
    LearningData data = learningDataMapper.findByIdAndUserId(id, userId);
    if (data == null) {
      return null;
    }
    learningDataMapper.deleteByIdAndUserId(id, userId);
    return data;
  }

  public Map<String, List<Long>> getChartData(Long userId) {
    YearMonth now = YearMonth.now();
    
    List<Integer> months = List.of(
      now.minusMonths(2).getMonthValue(),
      now.minusMonths(1).getMonthValue(),
      now.getMonthValue());

    List<MonthlyTotal> rows = learningDataMapper.sumByCategoryAndMonth(userId, months);

    Map<String, List<Long>> result = new LinkedHashMap<>();
    for (MonthlyTotal row : rows) {
      List<Long> totals = result.computeIfAbsent(
        row.getCategoryName(), k -> new ArrayList<>(List.of(0L, 0L, 0L)));
      if (row.getLearningMonth() != null) {
        int index = months.indexOf(row.getLearningMonth());
        if (index >= 0) {
          totals.set(index, row.getTotalTime());
        }
      }
    }
    return result;
  }
}