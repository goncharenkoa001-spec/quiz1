package model;

import java.util.ArrayList;
import java.util.List;

public class Question {
    private final String text;
    private QuestionType type;
    private final List<Option> options = new ArrayList<>();
    private String correctText; // для TEXT

    public Question(String text) {
        this.text = text;
    }

    public String getText() { return text; }
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    public List<Option> getOptions() { return options; }
    public void addOption(Option option) { options.add(option); }
    public String getCorrectText() { return correctText; }
    public void setCorrectText(String correctText) { this.correctText = correctText; }

    @Override
    public String toString() {
        return "Question{" +
                "text='" + text + '\'' +
                ", type=" + type +
                ", options=" + options +
                ", correctText='" + correctText + '\'' +
                '}';
    }
}