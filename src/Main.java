import generator.HtmlGenerator;
import model.Quiz;
import parser.DslParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws IOException {
        DslParser parser = new DslParser();
        Quiz quiz = parser.parse("resources/radiohead.dsl");

        System.out.println("Распознано вопросов: " + quiz.getQuestions().size());
        for (var q : quiz.getQuestions()) {
            System.out.println(q);
        }

        HtmlGenerator generator = new HtmlGenerator();
        String html = generator.generate(quiz);

        Path output = Path.of("resources/radiohead.html");
        Files.writeString(output, html);

        System.out.println("HTML сохранён в: " + output.toAbsolutePath());
    }
}