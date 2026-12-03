package generator;

import model.Option;
import model.Question;
import model.QuestionType;
import model.Quiz;

import java.util.List;

public class HtmlGenerator {

    public String generate(Quiz quiz) {
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>\n<html lang=\"ru\">\n<head>\n");
        html.append("<meta charset=\"UTF-8\">\n");
        html.append("<title>").append(escape(quiz.getTitle())).append("</title>\n");
        html.append("<style>\n");
        html.append(defaultStyle(quiz.getStyle()));
        html.append("</style>\n</head>\n<body>\n");
        html.append("<h1>").append(escape(quiz.getH1())).append("</h1>\n");
        html.append("<form id=\"quiz\">\n");

        List<Question> questions = quiz.getQuestions();
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            html.append("<div class=\"question\" data-index=\"").append(i).append("\">\n");
            html.append("<p>").append(escape(q.getText())).append("</p>\n");

            if (q.getType() == QuestionType.RADIO || q.getType() == QuestionType.CHECKBOX) {
                String inputType = q.getType() == QuestionType.RADIO ? "radio" : "checkbox";
                for (Option opt : q.getOptions()) {
                    html.append("<label><input type=\"").append(inputType)
                            .append("\" name=\"q").append(i)
                            .append("\" value=\"").append(escape(opt.getText())).append("\"> ")
                            .append(escape(opt.getText())).append("</label><br>\n");
                }
            } else if (q.getType() == QuestionType.TEXT) {
                html.append("<input type=\"text\" name=\"q").append(i).append("\"><br>\n");
            }

            html.append("</div>\n");
        }

        html.append("<button type=\"button\" onclick=\"checkAnswers()\">Проверить</button>\n");
        html.append("</form>\n");
        html.append("<div id=\"result\"></div>\n");

        // встроенный JSON с правильными ответами
        html.append("<script>\n");
        html.append("const correctAnswers = ").append(buildCorrectAnswersJson(questions)).append(";\n");
        html.append(CHECK_SCRIPT);
        html.append("</script>\n");

        html.append("</body>\n</html>\n");
        return html.toString();
    }

    private String buildCorrectAnswersJson(List<Question> questions) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < questions.size(); i++) {
            Question q = questions.get(i);
            sb.append("  { \"type\": \"").append(q.getType()).append("\", \"correct\": [");
            if (q.getType() == QuestionType.TEXT) {
                sb.append("\"").append(escape(q.getCorrectText())).append("\"");
            } else {
                List<Option> opts = q.getOptions();
                boolean first = true;
                for (Option opt : opts) {
                    if (opt.isCorrect()) {
                        if (!first) sb.append(", ");
                        sb.append("\"").append(escape(opt.getText())).append("\"");
                        first = false;
                    }
                }
            }
            sb.append("] }");
            if (i < questions.size() - 1) sb.append(",");
            sb.append("\n");
        }
        sb.append("]");
        return sb.toString();
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private String defaultStyle(String style) {
        if ("default".equals(style)) {
            return "body { font-family: Arial, sans-serif; max-width: 700px; margin: 20px auto; }\n" +
                    ".question { margin-bottom: 20px; padding: 10px; border: 1px solid #ccc; border-radius: 5px; }\n" +
                    ".question p { font-weight: bold; }\n" +
                    "#result { margin-top: 20px; font-size: 1.2em; font-weight: bold; }\n";
        }
        return "";
    }

    private static final String CHECK_SCRIPT =
            "function checkAnswers() {\n" +
                    "  const result = document.getElementById('result');\n" +
                    "  let correctCount = 0;\n" +
                    "  for (let i = 0; i < correctAnswers.length; i++) {\n" +
                    "    const q = correctAnswers[i];\n" +
                    "    const expected = q.correct;\n" +
                    "    let userAnswer = [];\n" +
                    "    if (q.type === 'RADIO') {\n" +
                    "      const el = document.querySelector(`input[name=q${i}]:checked`);\n" +
                    "      if (el) userAnswer.push(el.value);\n" +
                    "    } else if (q.type === 'CHECKBOX') {\n" +
                    "      document.querySelectorAll(`input[name=q${i}]:checked`).forEach(el => userAnswer.push(el.value));\n" +
                    "    } else if (q.type === 'TEXT') {\n" +
                    "      const el = document.querySelector(`input[name=q${i}]`);\n" +
                    "      if (el && el.value.trim()) userAnswer.push(el.value.trim());\n" +
                    "    }\n" +
                    "    const ok = arraysEqual(userAnswer.sort(), expected.slice().sort());\n" +
                    "    if (ok) correctCount++;\n" +
                    "  }\n" +
                    "  result.textContent = `Правильных ответов: ${correctCount} из ${correctAnswers.length}`;\n" +
                    "  result.style.color = correctCount === correctAnswers.length ? 'green' : 'red';\n" +
                    "}\n" +
                    "function arraysEqual(a, b) {\n" +
                    "  if (a.length !== b.length) return false;\n" +
                    "  for (let i = 0; i < a.length; i++) if (a[i] !== b[i]) return false;\n" +
                    "  return true;\n" +
                    "}\n";
}