package com.mycompany.javaquizfx;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class App extends Application {

    private Manager manager;
    private Stage primaryStage;
    private Label questionLabel;
    private Label resultLabel;
    private Button nextButton;
    private Label progressLabel;
    private Button optBtn1, optBtn2, optBtn3, optBtn4;
    private ProgressBar progressBar;
    private Label scoreLabel;
    private List<String> answerHistory = new ArrayList<>();
    

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        manager = new Manager();
        
        manager.loadQuestions("src/main/java/com/mycompany/javaquizfx/questions.txt");
        showMainMenu();
        }

    private void showMainMenu() { 
        
        VBox menu = new VBox(15);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(30));

        Label title = new Label("JavaQuizFX");
        title.getStyleClass().add("title");

        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("java_226777.png")));
        logo.setFitWidth(80);
        logo.setFitHeight(80);
        
        
        Button startBtn = new Button("Start quiz");
        startBtn.setPrefWidth(200);
        startBtn.setOnAction(e -> showQuiz());

        Button ratingBtn = new Button("Rating");
        ratingBtn.setPrefWidth(200);
        ratingBtn.setOnAction(e -> showRating());
        
        Label subtitle = new Label("Test your Java knowledge");
        subtitle.getStyleClass().add("subtitle");
        
        Button instructionBtn = new Button("Instructions");
        instructionBtn.setPrefWidth(200);
        instructionBtn.setOnAction(e -> showInstructions());
        
        Button exitBtn = new Button("Exit"); exitBtn.setPrefWidth(200);
        exitBtn.setOnAction(e -> primaryStage.close());

        startBtn.getStyleClass().add("menu-button");
        ratingBtn.getStyleClass().add("menu-button");
        instructionBtn.getStyleClass().add("menu-button");
        exitBtn.getStyleClass().add("menu-button");

        menu.getChildren().addAll(title, subtitle, logo, startBtn, ratingBtn, instructionBtn, exitBtn);

        Scene scene = new Scene(menu, 400, 450);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("JavaQuizFX - Меню");
        primaryStage.show();
    }
    
    private void showInstructions() {
    VBox layout = new VBox(15);
    layout.setAlignment(Pos.CENTER);
    layout.setPadding(new Insets(30));

    Label title = new Label("Instructions");
    title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

    TextArea text = new TextArea(
        "1. Press 'Start quiz' to begin\n" +
        "2. Read each question carefully\n" +
        "3. Select the correct answer\n" +
        "4. Press 'Check' to verify\n" +
        "5. Try to get the highest score!"
    );
    text.setEditable(false); //usuario no puede editar el texto
    text.setWrapText(true);
    Button backBtn = new Button("Back");
    backBtn.setOnAction(e -> showMainMenu());

    layout.getChildren().addAll(title, text, backBtn);

    Scene scene = new Scene(layout, 400, 350);
    primaryStage.setScene(scene);
    primaryStage.setTitle("Instructions");
}

    private void showQuiz() {
        if (manager.getTotalQuestions() == 0) {
            showAlert("Error","Questions are not downloaded!");
            return;
        }
    
        VBox quizLayout = new VBox(10);
        quizLayout.setPadding(new Insets(20));
        quizLayout.setPrefWidth(500);
        quizLayout.setAlignment(Pos.CENTER);

        progressLabel = new Label();
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(460);
        progressBar.setPrefHeight(15);
        
        scoreLabel = new Label("Score: 0");
        scoreLabel.getStyleClass().add("progress-label");
        
        resultLabel = new Label();
        resultLabel.setWrapText(true);
        
        questionLabel = new Label();
        questionLabel.setWrapText(true);
        questionLabel.setMaxWidth(400);
        questionLabel.setPrefWidth(400);
        questionLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");


        optBtn1 = new Button();
        optBtn1.setOnAction(e -> checkAnswer(1));
        optBtn1.getStyleClass().add("option-button");
        
        optBtn2 = new Button();
        optBtn2.setOnAction(e -> checkAnswer(2));
        optBtn2.getStyleClass().add("option-button");
        
        optBtn3 = new Button();
        optBtn3.setOnAction(e -> checkAnswer(3));
        optBtn3.getStyleClass().add("option-button");
        
        optBtn4 = new Button();
        optBtn4.setOnAction(e -> checkAnswer(4));
        optBtn4.getStyleClass().add("option-button");

        nextButton = new Button("Next question");
        nextButton.getStyleClass().add("nav-button");
        nextButton.setVisible(false);
        nextButton.setOnAction(e -> loadNextQuestion());

        Button exitBtn = new Button("Finish Quiz");
        exitBtn.getStyleClass().add("nav-button");
        exitBtn.setOnAction(e -> showFinalResult());

 
        
        quizLayout.getChildren().addAll(
            progressLabel, progressBar, scoreLabel, questionLabel,
            optBtn1, optBtn2, optBtn3, optBtn4,
            nextButton, exitBtn, resultLabel
        );

        Scene scene = new Scene(quizLayout, 550, 550);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        scene.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
        if (e.getCode() == KeyCode.ENTER && nextButton.isVisible()) {
        loadNextQuestion();
    }
});
        primaryStage.setScene(scene);
        primaryStage.setTitle("Quiz");
        primaryStage.show();

        loadNextQuestion();
    }

    private void loadNextQuestion() {
        if (manager.isFinished()) {
            showFinalResult();
            return;
        }

        Question q = manager.getCurrentQuestion();
        int num = manager.getCurrentQuestionIndex() + 1;

        progressLabel.setText("Question " + num + " of " + manager.getTotalQuestions());
        questionLabel.setText(q.getQuestionText());
        optBtn1.setText(q.getOption1());
        optBtn2.setText(q.getOption2());
        optBtn3.setText(q.getOption3());
        optBtn4.setText(q.getOption4());
        
        double progress = (double) manager.getCurrentQuestionIndex() / manager.getTotalQuestions();
        progressBar.setProgress(progress);
        scoreLabel.setText("Score: " + manager.getCorrectCount());

        resultLabel.setText("");
        nextButton.setVisible(false);
        
        optBtn1.setDisable(false);
        optBtn2.setDisable(false);
        optBtn3.setDisable(false);
        optBtn4.setDisable(false);
            
    }
    
    
    private void checkAnswer(int userAnswer) {

        boolean isCorrect = manager.checkAnswer(userAnswer);
        String questionText = manager.getCurrentQuestion().getQuestionText();
        if (isCorrect) {
            answerHistory.add("✓ " + questionText);
        } else {
            answerHistory.add("✗ " + questionText);
        }
        optBtn1.setDisable(true);
        optBtn2.setDisable(true);
        optBtn3.setDisable(true);
        optBtn4.setDisable(true);
        
        if (isCorrect) {
            resultLabel.setText("✓ Correct!");
            resultLabel.setStyle("-fx-text-fill: green; -fx-font-size: 18px;");
        } else {
            int correct = manager.getCurrentQuestion().getCorrectAnswer();
            String correctText = "";
            
            switch (correct) {
                case 1:
                    correctText = manager.getCurrentQuestion().getOption1();
                    break;
                case 2:
                    correctText = manager.getCurrentQuestion().getOption2();
                    break;
                case 3:
                    correctText = manager.getCurrentQuestion().getOption3();
                    break;
                case 4:
                    correctText = manager.getCurrentQuestion().getOption4();
                    break;
                default:
                    break;
            }
        resultLabel.setText("✗ Wrong! Correct answer: " + correctText);
        resultLabel.setStyle("-fx-text-fill: red; -fx-font-size: 18px;");
        }
        manager.nextQuestion();
        nextButton.setVisible(true);
    }

    private void showFinalResult() {
        
        VBox resultLayout = new VBox(20);
        resultLayout.setAlignment(Pos.CENTER);
        resultLayout.setPadding(new Insets(30));

        Label title = new Label("Quiz complete!");
        title.getStyleClass().add("title");
        
        Label correctLabel = new Label("✓ Correct: " + manager.getCorrectCount());
        Label wrongLabel = new Label("✗ Wrong: " + manager.getIncorrectCount());
        
        correctLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2ecc71; -fx-font-weight: bold;");
        wrongLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        double percent = manager.getPercentage();
        Label percentLabel = new Label(String.format("Quiz result: %.1f%%", percent));
        percentLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2F3A4A;");
        
        double grade = percent / 10;
        Label gradeLabel = new Label(String.format("Grade: %.1f", grade));
        gradeLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #7D8FB3;");
        String stars = "";
        
            if (percent >= 90) stars = "★★★★★";
            else if (percent >= 75) stars = "★★★★☆";
            else if (percent >= 60) stars = "★★★☆☆";
            else if (percent >= 40) stars = "★★☆☆☆";
            else stars = "★☆☆☆☆";

        Label starsLabel = new Label(stars);
        starsLabel.setStyle("-fx-font-size: 30px; -fx-text-fill:  #F4C430;");
        Label nameLabel = new Label("Enter your name to save result:");
        nameLabel.getStyleClass().add("subtitle");
        
        TextField nameField = new TextField();
        nameField.setPromptText("Enter your name");
        nameField.setMaxWidth(200);

        Button saveBtn = new Button("Save result");
        saveBtn.getStyleClass().add("result-button");
        saveBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) name = "Anonym";
            Score score = new Score(name, percent);
            saveScore(score);
            showAlert("Success", "Result was saved!");
        });

        Button answersBtn = new Button("Answers");
        answersBtn.getStyleClass().add("menu-button");
        answersBtn.setOnAction(e -> showAnswerReview());
        
        Button menuBtn = new Button("Main menu");
        menuBtn.getStyleClass().add("result-button");
        menuBtn.setOnAction(e -> {
            manager.reset();
            answerHistory.clear();
            showMainMenu();
        });
        
        resultLayout.getChildren().addAll(
            title, correctLabel, wrongLabel, 
            percentLabel, gradeLabel, starsLabel, nameLabel, nameField, saveBtn, answersBtn, menuBtn
        );
        
        Scene scene = new Scene(resultLayout, 400, 600);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Quiz result");
    }
    private void showAnswerReview() {
    VBox layout = new VBox(10);
    layout.setPadding(new Insets(20));
    layout.setAlignment(Pos.CENTER);

    Label title = new Label("Answer Review");
    title.getStyleClass().add("title");

    ListView<String> reviewList = new ListView<>();
    for (int i = 0; i < answerHistory.size(); i++) {
        reviewList.getItems().add((i + 1) + ". " + answerHistory.get(i));
    }

    Button closeBtn = new Button("Close");
    closeBtn.getStyleClass().add("menu-button");
    closeBtn.setOnAction(e -> showFinalResult());

    layout.getChildren().addAll(title, reviewList, closeBtn);

    Scene scene = new Scene(layout, 500, 500);
    scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
    primaryStage.setScene(scene);
    primaryStage.setTitle("Answer Review");
    }
    
    private void showRating(){
        VBox ratingLayout = new VBox(15);
        ratingLayout.setPadding(new Insets(20));
        ratingLayout.setAlignment(Pos.CENTER);

        Label title = new Label("Best results");
        title.getStyleClass().add("title");
        List<Score> scores = loadScores();
        Collections.sort(scores);

        ListView<String> scoreList = new ListView<>();
        if (scores.isEmpty()) {
            scoreList.getItems().add("Пока нет результатов");
        } else {
            for (int i = 0; i < scores.size(); i++) {
                Score s = scores.get(i);
                scoreList.getItems().add(
                    String.format("%d. %-15s %6.1f%%    %s", i+1, s.getName(), s.getPercent(), s.getDate())
                );
            }
        }
        
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("menu-button");
        backBtn.setOnAction(e -> showMainMenu());
        ratingLayout.getChildren().addAll(title, scoreList, backBtn);
        
        Scene scene = new Scene(ratingLayout, 500, 600);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("Rating");
    }
    
    private void saveScore(Score score) {
        try (FileWriter fw = new FileWriter("scores.txt", true)) {
            fw.write(score.toFileString() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private List<Score> loadScores() {
        List<Score> list = new ArrayList<>();
        File f = new File("scores.txt");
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
    return list;
}

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
        }

    public static void main(String[] args) {
        launch(args);
    }
    }
    
    
              
