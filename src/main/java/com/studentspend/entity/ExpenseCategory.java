package com.studentspend.entity;

public enum ExpenseCategory {

    FOOD("Food & dining", "🍛", "#F59E0B"),
    CHA_SNACKS("Cha & snacks", "☕", "#F97316"),
    TRANSPORT("Transport", "🚌", "#3B82F6"),
    STUDY_PRINT("Study & print", "📚", "#8B5CF6"),
    BILLS_RECHARGE("Bills & recharge", "📱", "#06B6D4"),
    HANGOUT("Hangout", "🎉", "#EC4899"),
    SHOPPING("Shopping", "🛍️", "#10B981"),
    OTHER("Other", "✨", "#64748B");

    private final String label;
    private final String emoji;
    private final String chartColor;

    ExpenseCategory(String label, String emoji, String chartColor) {
        this.label = label;
        this.emoji = emoji;
        this.chartColor = chartColor;
    }

    public String getLabel() {
        return label;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getChartColor() {
        return chartColor;
    }
}
