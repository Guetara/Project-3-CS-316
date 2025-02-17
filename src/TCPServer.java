import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Files;
import java.util.ArrayList;

public class TCPServer {
    public static void main(String[] args) throws Exception {
        ServerSocketChannel listenChannel = ServerSocketChannel.open();
        listenChannel.bind(new InetSocketAddress(3000));

        while(true) {
            SocketChannel serveChannel = listenChannel.accept();
            ByteBuffer buffer = ByteBuffer.allocate(2);
            int bytesRead = serveChannel.read(buffer);
            buffer.flip();
            byte[] a = new byte[bytesRead];
            buffer.get(a);
            String command = new String(a);


            switch(command) {
                case "Li":
                    String fileNameList = "";
                    File folder = new File("ServerFiles");
                    File[] listOfFiles = folder.listFiles();

                    if (listOfFiles != null) {
                        for (File file : listOfFiles) {
                            if (file.isFile()) {
                                fileNameList += file.getName() + "~";
                            }
                        }
                    } else {
                        System.out.println("The specified folder does not exist or is not a directory.");
                    }
                    ByteBuffer buffer1 = ByteBuffer.wrap(fileNameList.getBytes());
                    serveChannel.write(buffer1);
                    serveChannel.close();
                case "De":
                    byte[] b = new byte[bytesRead - 2];
                    buffer.get(b);
                    String fileName = new String(b);


                    File fileToDelete = new File("ServerFiles/" + fileName);

                    boolean deleted = fileToDelete.delete();

                    String status;

                    if (deleted) {
                        status = "S";
                    } else {
                        status = "F";
                    }
                    ByteBuffer statusCode = ByteBuffer.wrap(status.getBytes());
                    serveChannel.write(statusCode);
                    serveChannel.close();

            /*
            if(!file.exists()) {
                System.out.println("File doesn't exist");
            } else {
                FileInputStream fs = new FileInputStream(file);
                FileChannel fc = fs.getChannel();
                ByteBuffer fileContent = ByteBuffer.allocate(1024);
                int byteRead = 0;
                do {
                    byteRead = fc.read(fileContent);
                    fileContent.flip();
                    serveChannel.write(fileContent);
                    fileContent.clear();
                }while(byteRead >= 0);
                fc.close();
            }

             */
            serveChannel.close();
        }
    }
}
