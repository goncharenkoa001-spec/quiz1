package model;

public class Option {
    private final String text;
    private final boolean correct;

    public Option(String text, boolean correct) {
        this.text = text;
        this.correct = correct;
    }

    public String getText() { return text; }
    public boolean isCorrect() { return correct; }

    @Override
    public String toString() {
        return (correct ? "+ " : "- ") + text;
    }
}