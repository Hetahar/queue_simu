//package view;
//
//import controls.Controller;
//import controls.IControllerForView;
//import javafx.application.Application;
//import javafx.fxml.FXMLLoader;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.stage.Stage;
//
//public class View extends Application {
//    private IControllerForView controller;
//
//    @Override
//    public void start(Stage primaryStage) throws Exception {
//        controller = new Controller();
//        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/bmi_view.fxml"));
//        Parent root = fxmlLoader.load();
//
//        primaryStage.setScene(new Scene(root));
//        primaryStage.setTitle("Simulator");
//        primaryStage.show();
//    }
//    public static void main(String[] args) {
//        launch(args);
//    }
//}
