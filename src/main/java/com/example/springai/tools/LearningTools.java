package com.example.springai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class LearningTools {

    @Tool(name = "current_date", description = "获取服务器当前日期，格式为 yyyy-MM-dd")
    public String currentDate() {
        return LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    @Tool(name = "compound_interest", description = "计算复利终值：本金、年利率和持有年数")
    public double compoundInterest(
        @ToolParam(description = "本金") double principal,
        @ToolParam(description = "年利率，例如 0.05 表示 5%") double annualRate,
        @ToolParam(description = "持有年数") int years
    ) {
        return principal * Math.pow(1 + annualRate, years);
    }
}
