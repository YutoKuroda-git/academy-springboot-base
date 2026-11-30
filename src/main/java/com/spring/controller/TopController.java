package com.spring.controller;

import com.spring.entity.User;
import com.spring.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.spring.service.LearningDataService;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class TopController {

  private final UserMapper userMapper;
  private final LearningDataService learningDataService;

  @GetMapping("/top")
  public String showTop(HttpSession session, Model model) {

    if (!Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
      return "redirect:/users/login";
    }

    Long userId = (Long) session.getAttribute("userId");
    User user = userMapper.findById(userId);

    if (user == null) {
      session.invalidate();
      return "redirect:/users/login";
    }

    model.addAttribute("user", user);
    model.addAttribute("chartLabels", List.of("先々月", "先月", "今月"));
    model.addAttribute("chartData", learningDataService.getChartData(userId));

    return "top";
  }
}