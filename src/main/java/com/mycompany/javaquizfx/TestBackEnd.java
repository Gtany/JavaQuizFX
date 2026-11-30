package com.mycompany.javaquizfx;
import java.io.*;
import java.util.*;


// con eata clase verificamos que todas las clases funcionan
// correctamente
public class TestBackEnd {

    public static void main(String[] args) {
         //creamos manager que controla la logica del quiz
        Manager manager = new Manager();
        createTestFile("questions.txt");

        // cargamos las preguntas desde el archivo//
        System.out.println("Loading questions...");
        manager.loadQuestions("questions.txt");
        System.out.println("Total loaded: " + manager.getTotalQuestions());


        // verificamos si ha cargado 15 preguntas
        if (manager.getTotalQuestions() < 15) {
        System.out.println("Error: Less than 15 questions found.");
        return; // se detiene si no 
        }

        // probamos la logica de respuestas//
        System.out.println("Testing logic...");

        //respuesta 1 - correcta -> la resp correcta es 1
        boolean res1 = manager.checkAnswer(1);
        manager.nextQuestion();
        System.out.println("Attempt 1 (Correct): " + res1);

        //respuesta 2 - incorrecta -> la resp correcta es 1, se envia 2
        boolean res2 = manager.checkAnswer(2);
        manager.nextQuestion();
        System.out.println("Attempt 2 (Wrong): " + res2);


        //respuesta 3 -correcta
        boolean res3 = manager.checkAnswer(1);
        manager.nextQuestion();
        System.out.println("Attempt 3 (Correct): " + res3);


        //mostrar estadisticas: 2 correctas, 1 incorrecta
        System.out.println("Stats -> Correct: " + manager.getCorrectCount() + ", Incorrect: " + manager.getIncorrectCount());
        System.out.println("Percentage: " + manager.getPercentage() + "%");

        // probamos guardar la puntuacion en un archivo
        System.out.println("Testing file I/O...");
        Score score = new Score("User1", manager.getPercentage());
        saveScore(score, "scores.txt");

        // cargamos el rankin desde el archivo y ordenamos de mayor a menor
        List<Score> scores = loadScores("scores.txt");
        Collections.sort(scores); //usamos compareTo() de la clase Score

        //mostramos el ranking final
        System.out.println("Ranking size: " + scores.size());
        for (Score s : scores) {
            System.out.println(s.getName() + " | " + s.getPercent() + "% | " + s.getDate());
        }

        System.out.println("Done.");
    }

    // este metodo usamos solo en esta clase
    // no necesita un objeto para llamarlo
    private static void createTestFile(String path) {
        
        // creamos un archivo de preguntas 
        try (FileWriter fw = new FileWriter(path)) {

            // bucle que se repite 15 veces
            for (int i = 1; i <= 15; i++) {
                fw.write("Question " + i + "|Opt1|Opt2|Opt3|Opt4|1\n");
            }
        } catch (IOException e) {
            e.printStackTrace(); //muestra el error en cosola
        }
    }
    //guardamos una puntuacion al final del archivo scores.txt
    private static void saveScore(Score score, String path) {
    
    // usamos modo append true para no borrar puntuac anteriores   
        try (FileWriter fw = new FileWriter(path, true)) {
            fw.write(score.toFileString() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static List<Score> loadScores(String path) {
        
        //creamos una lista con puntuaciones
        List<Score> list = new ArrayList<>();
        
        //creamos file que representa el archivo de esta ruta
        File f = new File(path);
        
        //comprobamos si el archivo existe
        if (!f.exists()) return list;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                Score s = Score.fromFileString(line);
                if (s != null) list.add(s);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return list; // decolvemos lista con todos scores
        }
    }