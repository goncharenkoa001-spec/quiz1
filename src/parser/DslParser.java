package parser;

import model.Option;
import model.Question;
import model.QuestionType;
import model.Quiz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class DslParser {

    public Quiz parse(String filePath) throws IOException {
        List<String> lines = Files.readAllLines(Path.of(filePath));
        Quiz quiz = new Quiz();
        Question currentQuestion = null;
        boolean inOptions = false;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            if (line.startsWith("Title ")) {
                quiz.setTitle(line.substring("Title ".length()).trim());
            } else if (line.startsWith("H1 ")) {
                quiz.setH1(line.substring("H1 ".length()).trim());
            } else if (line.startsWith("Style ")) {
                quiz.setStyle(line.substring("Style ".length()).trim());
            } else if (line.startsWith("? ")) {
                // новый вопрос
                currentQuestion = new Question(line.substring(2).trim());
                inOptions = false;
            } else if (line.equals("r")) {
                currentQuestion.setType(QuestionType.RADIO);
            } else if (line.equals("c")) {
                currentQuestion.setType(QuestionType.CHECKBOX);
            } else if (line.equals("t")) {
                currentQuestion.setType(QuestionType.TEXT);
            } else if (line.startsWith("- ") || line.startsWith("+ ")) {
                // вариант ответа
                String content = line.substring(2).trim();
                boolean correct;
                if (line.startsWith("+ ")) {
                    correct = true;
                } else {
                    // вариант может быть "- B +" — тогда правильный
                    correct = content.endsWith("+");
                    if (correct) {
                        content = content.substring(0, content.length() - 1).trim();
                    }
                }
                currentQuestion.addOption(new Option(content, correct));
                inOptions = true;
            } else if (line.equals("e")) {
                // конец блока вариантов
                inOptions = false;
            } else if (line.startsWith("_ ")) {
                // правильный текстовый ответ
                currentQuestion.setCorrectText(line.substring(2).trim());
            } else {
                System.out.println("Неизвестная строка: " + line);
            }

            // если вопрос закрыт (e) — добавляем в quiz
            if (line.equals("e") && currentQuestion != null) {
                quiz.addQuestion(currentQuestion);
                currentQuestion = null;
            }
        }

        // на случай, если вопрос TEXT без e (в примере "_ ответ" идёт без e)
        if (currentQuestion != null) {
            quiz.addQuestion(currentQuestion);
        }

        return quiz;
    }
}