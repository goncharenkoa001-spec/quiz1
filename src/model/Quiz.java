package model;

import java.util.ArrayList;
import java.util.List;

public class Quiz {
    private String title = "Quiz";
    private String h1 = "Quiz";
    private String style = "default";
    private final List<Question> questions = new ArrayList<>();

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getH1() { return h1; }
    public void setH1(String h1) { this.h1 = h1; }
    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }
    public List<Question> getQuestions() { return questions; }
    public void addQuestion(Question q) { questions.add(q); }
}