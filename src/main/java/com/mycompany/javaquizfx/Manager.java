package com.mycompany.javaquizfx;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Manager { // es una clase que controla preguntas/respuestas/scors
private List<Question> questions;
private int currentQuestionIndex;
private int correctCount;
private int incorrectCount;

public Manager() {
    this.questions = new ArrayList<>();
    this.currentQuestionIndex = 0;
    this.correctCount = 0;
    this.incorrectCount = 0;
}

public void loadQuestions(String filePath) {
    questions.clear();
    try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
        String line;
        // lee linea por linea hasta el final del archivo//
        while ((line = br.readLine()) != null) {
            String[] parts = line.split("\\|"); 
            if (parts.length == 6) {
                questions.add(new Question(
                    parts[0].trim(), // texto pregunta//
                    parts[1].trim(), // texto opcion //
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[4].trim(),
                    Integer.parseInt(parts[5].trim())
                ));
            }
        }
    } catch (IOException e) {
        // si el archivo no existe o hay error, muestra el mensaje
        System.err.println("Error loading questions: " + e.getMessage());
    }
}

//devuelve la pregunta actual//
public Question getCurrentQuestion() {
    if (questions.isEmpty()) return null;
    return questions.get(currentQuestionIndex);
}
  // comprueba si la respuesta es correcta//
  // actualiza el contador corresòndiente//
  // devuelve true si es correcta, false si no//

public boolean checkAnswer(int answer) {
    if (getCurrentQuestion() == null) return false;
    boolean isCorrect = (answer == getCurrentQuestion().getCorrectAnswer());
    if (isCorrect) {
        correctCount++; // suma 1 a correctas
    } else {
        incorrectCount++; // suma 1 a incorrectas
    }
    return isCorrect;
}

public void nextQuestion() { // cargas siguente pregunta 
    currentQuestionIndex++;  // incrementamos el indice
}


// devuelve true si el quiz ha terminado, si no quedan mas preguntas
public boolean isFinished() {
    return currentQuestionIndex >= questions.size();
}

public int getCorrectCount() { return correctCount; }
public int getIncorrectCount() { return incorrectCount; }
public int getTotalQuestions() { return questions.size(); }
public int getCurrentQuestionIndex() { return currentQuestionIndex; }


// calculamos el porcentaje de aciertos sobre el total de respuestas
public double getPercentage() {
    int total = correctCount + incorrectCount;
    if (total == 0) return 0; // evitamos division por cero
    return (double) correctCount / total * 100;
    }

// reiniciamos el quiz al estado inicial
// devuelve la primera pregunta y pone contadores a cero
public void reset() {
    currentQuestionIndex = 0;
    correctCount = 0;
    incorrectCount = 0;
}
}