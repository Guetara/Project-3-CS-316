import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;

public class TCPServer {
    public static void main(String[] args) throws Exception {
        ServerSocketChannel listenChannel = ServerSocketChannel.open();
        listenChannel.bind(new InetSocketAddress(3000));

        while (true) {
            SocketChannel serveChannel = listenChannel.accept();
            ByteBuffer buffer = ByteBuffer.allocate(1024);
            int bytesRead = serveChannel.read(buffer);
            buffer.flip();
            byte[] a = new byte[2];
            buffer.get(a);
            String command = new String(a);
            String status;
            ByteBuffer statusCode;


            switch (command) {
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
                    break;
                case "De":
                    byte[] b = new byte[bytesRead - 2];
                    buffer.get(b);
                    String fileName = new String(b);


                    File fileToDelete = new File("ServerFiles/" + fileName);

                    boolean deleted = fileToDelete.delete();

                    if (deleted) {
                        status = "S";
                    } else {
                        status = "F";
                    }
                    statusCode = ByteBuffer.wrap(status.getBytes());
                    serveChannel.write(statusCode);
                    serveChannel.close();
                    break;
                case "Re":
                    byte[] c = new byte[bytesRead -2];
                    buffer.get(c);
                    String initialString = new String(c);

                    String[] fileNameAndNewName = initialString.split("~");
                    String fileToBeRenamed = fileNameAndNewName[0];
                    String newName = fileNameAndNewName[1];

                    File fileToRename = new File("ServerFiles/" + fileToBeRenamed);
                    File renamedFile = new File("ServerFiles/" + newName);

                    boolean renamed = fileToRename.renameTo(renamedFile);

                    if(renamed) {
                        status = "S";
                    }
                    else {
                        status = "F";
                    }
                    statusCode = ByteBuffer.wrap(status.getBytes());
                    serveChannel.write(statusCode);
                    serveChannel.close();
                    break;
                case "Do":
                    byte[] d = new byte[bytesRead - 2];
                    buffer.get(d);
                    String fileToDownloadName = new String(d);

                    File fileToDownload = new File("ServerFiles/" + fileToDownloadName);
                    FileInputStream fs = new FileInputStream(fileToDownload);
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
                    serveChannel.close();
                    break;
                case "Up":
                    byte[] e = new byte[bytesRead - 2];
                    buffer.get(e);
                    String fileToUploadName = new String(e);

                    FileOutputStream fs2 = new FileOutputStream("ServerFiles/" + fileToUploadName, true);
                    FileChannel fc2 = fs2.getChannel();
                    ByteBuffer fileContent2 = ByteBuffer.allocate(1024);
                    while(serveChannel.read(fileContent2) >= 0) {
                        fileContent2.flip();
                        fc2.write(fileContent2);
                        fileContent2.clear();
                    }
                    fs2.close();

                    File testFile = new File("ServerFiles/" + fileToUploadName);

                    boolean uploaded = testFile.exists();

                    if(uploaded) {
                        status = "S";
                    }
                    else {
                        status = "F";
                    }

                    statusCode = ByteBuffer.wrap(status.getBytes());
                    serveChannel.write(statusCode);
                    serveChannel.close();
                    break;
                default:
                    serveChannel.close();
                    break;

            }
        }
    }
}
