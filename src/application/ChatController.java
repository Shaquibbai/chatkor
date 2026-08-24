package application;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;


public class ChatController {

    @FXML
    private VBox chatBox;

    @FXML
    private ScrollPane scrollPane;

    @FXML
    private ListView<String> userList;

    @FXML
    private TextField inputField;

    @FXML
    private TextField searchField;

    @FXML
    private Label chatLabel;

    @FXML
    private Label usernameLabel;

    private String username;

    private String selectedUser;

    private Socket socket;

    private BufferedReader in;

    private PrintWriter out;
    
    
    public void setUsername(String username){

        this.username = username;

        usernameLabel.setText(username);

        connectToServer();

    }
    
    
    
    
    @FXML
    public void initialize(){

        userList.getSelectionModel()

                .selectedItemProperty()

                .addListener((obs,oldValue,newValue)->{

                    if(newValue==null)
                        return;

                    selectedUser = newValue.split(" ")[0];

                    chatLabel.setText(
                            "Chat with " + selectedUser);

                    loadConversation();

                });

        scrollPane.vvalueProperty().bind(
                chatBox.heightProperty());

    }
    
    
    
    private void connectToServer(){

        try{

            socket = new Socket(
                    "localhost",
                    5001);

            in = new BufferedReader(

                    new InputStreamReader(

                            socket.getInputStream()

                    )

            );

            out = new PrintWriter(

                    socket.getOutputStream(),

                    true

            );

            out.println(username);

            new Thread(this::listen).start();

        }

        catch(Exception e){

            e.printStackTrace();

        }

    }
    
    
    private void listen(){

        try{

            String line;

            while((line=in.readLine())!=null){

                process(line);

            }

        }

        catch(Exception e){

            e.printStackTrace();

        }

    }
    
    
    private void process(String line){

        if(line.startsWith("USERS|")){

            updateUsers(line);

        }

        else if(line.startsWith("MESSAGE|")){

            receiveMessage(line);

        }

        else if(line.startsWith("IMAGE|")){

            receiveImage(line);

        }

    }
    
    
    private void updateUsers(String line){

        String data = line.substring(6);

        Platform.runLater(() -> {

            userList.getItems().clear();

            String[] users = data.split(",");

            for(String u : users){

                if(u.isBlank())
                    continue;

                String[] info = u.split(":");

                String name = info[0];

                String status = info[1];

                if(name.equals(username))
                    continue;

                if(status.equals("ONLINE"))

                    userList.getItems()

                            .add(name+" 🟢");

                else

                    userList.getItems()

                            .add(name+" ⚫");

            }

        });

    }
    
    
    
    private void loadConversation(){

        chatBox.getChildren().clear();

        if(selectedUser==null)
            return;

        ArrayList<String> history =

                Database.loadConversation(

                        username,

                        selectedUser

                );

        for(String msg : history){

            if(msg.startsWith("IMAGE|")){

                String[] parts =

                        msg.split("\\|",3);

                addImageBubble(

                        parts[2],

                        parts[1].equals(username)

                );

            }

            else{

                if(msg.startsWith(username+":")){

                    addMyMessage(

                            msg.substring(

                                    username.length()+1

                            ).trim()

                    );

                }

                else{

                    int index = msg.indexOf(":");

                    addOtherMessage(

                            msg.substring(index+1).trim()

                    );

                }

            }

        }

    }
    
    
    @FXML
    private void handleSend() {

        if (selectedUser == null)
            return;

        String msg = inputField.getText().trim();

        if (msg.isEmpty())
            return;

        out.println(
                "MESSAGE|"
                        + username
                        + "|"
                        + selectedUser
                        + "|"
                        + msg
        );

        addMyMessage(msg);

        inputField.clear();

    }
    
    
    @FXML
    private void handleImage() {

        if (selectedUser == null)
            return;

        FileChooser chooser = new FileChooser();

        chooser.setTitle("Choose Image");

        chooser.getExtensionFilters().add(

                new FileChooser.ExtensionFilter(

                        "Images",

                        "*.png",

                        "*.jpg",

                        "*.jpeg"

                )

        );

        File file = chooser.showOpenDialog(chatBox.getScene().getWindow());

        if (file == null)
            return;

        try {

            File folder = new File("images");

            if(!folder.exists())
                folder.mkdirs();

            String fileName =
                    System.currentTimeMillis()
                            + "_"
                            + file.getName();

            File destination =
                    new File(folder,fileName);

            Files.copy(

                    file.toPath(),

                    destination.toPath(),

                    StandardCopyOption.REPLACE_EXISTING

            );

            out.println(

                    "IMAGE|"

                            + username

                            + "|"

                            + selectedUser

                            + "|"

                            + destination.getPath()

            );

            addImageBubble(
                    destination.getPath(),
                    true);

        }

        catch(Exception e){

            e.printStackTrace();

        }

    }
    
    
    private void receiveMessage(String line) {

        String[] parts = line.split("\\|", 3);

        String sender = parts[1];

        String message = parts[2];

        if (!sender.equals(selectedUser))
            return;

        Platform.runLater(() -> {

            addOtherMessage(message);

        });

    }
    
    private void receiveImage(String line) {

        String[] parts = line.split("\\|", 3);

        String sender = parts[1];

        String path = parts[2];

        if (!sender.equals(selectedUser))
            return;

        Platform.runLater(() -> {

            addImageBubble(path, false);

        });

    }
    
    
    
    private void addMyMessage(String text) {

        Label label = new Label(text);

        label.setWrapText(true);

        label.setMaxWidth(300);

        label.setStyle(

                "-fx-background-color:#DCF8C6;"

                        + "-fx-background-radius:18;"

                        + "-fx-padding:10;"

                        + "-fx-font-size:14;"

        );

        HBox bubble = new HBox(label);

        bubble.setAlignment(Pos.CENTER_RIGHT);

        chatBox.getChildren().add(bubble);

    }
    
    
    
    private void addOtherMessage(String text) {

        Label label = new Label(text);

        label.setWrapText(true);

        label.setMaxWidth(300);

        label.setStyle(

                "-fx-background-color:white;"

                        + "-fx-background-radius:18;"

                        + "-fx-padding:10;"

                        + "-fx-font-size:14;"

        );

        HBox bubble = new HBox(label);

        bubble.setAlignment(Pos.CENTER_LEFT);

        chatBox.getChildren().add(bubble);

    }
    
    
    
    private void addImageBubble(String path, boolean mine) {

        try {

            Image image = new Image(new File(path).toURI().toString());

            ImageView imageView = new ImageView(image);

            imageView.setFitWidth(250);

            imageView.setPreserveRatio(true);

            imageView.setSmooth(true);

            HBox bubble = new HBox(imageView);

            if (mine)

                bubble.setAlignment(Pos.CENTER_RIGHT);

            else

                bubble.setAlignment(Pos.CENTER_LEFT);

            chatBox.getChildren().add(bubble);

        }

        catch (Exception e) {

            e.printStackTrace();

        }

    }
    
}