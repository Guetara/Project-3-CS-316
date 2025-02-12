import java.io.FileOutputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.SocketChannel;
import java.util.Scanner;

public class TCPClient {
    public static void main(String[] args) throws Exception {
        if(args.length != 2) {
            System.out.println("Please provide <serverIP> and <serverPort>");
        }

        int serverPort = Integer.parseInt(args[1]);
        Scanner keyboard = new Scanner(System.in);
        System.out.println("Enter a command");
        String command = keyboard.nextLine();

        if(command.equals("De")) {

        }

        SocketChannel channel = SocketChannel.open();
        channel.connect(new InetSocketAddress(args[0], serverPort));
        ByteBuffer buffer = ByteBuffer.wrap(fileName.getBytes());
        channel.write(buffer);
        //Request to close the channel in the client to server direction
        channel.shutdownOutput();

        //TODO: receive the file content and save a local copy
        FileOutputStream fs = new FileOutputStream("ClientFiles/" + fileName, true);
        FileChannel fc = fs.getChannel();
        ByteBuffer fileContent = ByteBuffer.allocate(1024);
        while(channel.read(fileContent) >= 0) {
            fileContent.flip();
            fc.write(fileContent);
            fileContent.clear();
        }
        fs.close();
        channel.close();
    }
}
