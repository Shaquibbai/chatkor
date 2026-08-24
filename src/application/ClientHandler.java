package application;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;

public class ClientHandler extends Thread {

    private Socket socket;

    private BufferedReader in;

    private PrintWriter out;

    private String username;

    // Every online user

    public static HashMap<String,ClientHandler> clients
            = new HashMap<>();

    public ClientHandler(Socket socket){

        this.socket=socket;

    }

    @Override
    public void run(){

        try{

            in = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()));

            out = new PrintWriter(
                    socket.getOutputStream(),
                    true);

            username=in.readLine();

            clients.put(username,this);

            System.out.println(username+" Joined.");

            sendUserList();

            String line;

            while((line=in.readLine())!=null){

                process(line);

            }

        }

        catch(Exception e){

            e.printStackTrace();

        }

        finally{

            clients.remove(username);

            sendUserList();

        }

    }

    private void process(String line){

        String[] parts=line.split("\\|",4);

        if(parts.length<4)
            return;

        String command=parts[0];

        if(command.equals("MESSAGE")){

            String sender=parts[1];

            String receiver=parts[2];

            String msg=parts[3];

            Database.saveMessage(sender,
                    receiver,
                    msg,null);

            ClientHandler target=
                    clients.get(receiver);

            if(target!=null){

                target.out.println(

                        "MESSAGE|"

                                +sender

                                +"|"

                                +msg

                );

            }

        }
        
        if(command.equals("IMAGE")){

            String sender = parts[1];

            String receiver = parts[2];

            String imagePath = parts[3];

            Database.saveMessage(

                    sender,

                    receiver,

                    null,

                    imagePath

            );

            ClientHandler target =
                    clients.get(receiver);

            if(target!=null){

                target.out.println(

                        "IMAGE|"

                                + sender

                                + "|"

                                + imagePath

                );

            }

        }

    }

    private void sendUserList() {

        StringBuilder sb = new StringBuilder("USERS|");

        for(String user : Database.getAllUsers()) {

            sb.append(user);

            if(clients.containsKey(user))

                sb.append(":ONLINE");

            else

                sb.append(":OFFLINE");

            sb.append(",");

        }

        String list = sb.toString();

        for(ClientHandler c : clients.values()) {

            c.out.println(list);

        }

    }

}