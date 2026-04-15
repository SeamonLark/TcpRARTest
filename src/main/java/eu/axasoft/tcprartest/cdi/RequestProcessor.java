package eu.axasoft.tcprartest.cdi;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author MatejKral
 */
@Named(value = "requestProcessor")
@RequestScoped
public class RequestProcessor implements Serializable {

    private static final Logger LOG = Logger.getLogger(RequestProcessor.class.getName());

    private Socket clientSocket;
    private DataOutputStream out;
    private DataInputStream in;
    private HexFormat hex = HexFormat.of();
    private String hexMsg = "30323338313230307234054128C19002313937303035323330303030383139343233353533303030303030303030303030303030313030303532353134343633393130303135393233303532353134343633393233303442313031303132313431343432303035353431303531303535363337373030353233303030303831393432333535333D32333034303030303030303030303030303130363238373338393034313238303038373238303130353536303030504C543030343031390004000002000000313332303230313530303839383550F1F7A5DBD712E53031395330313030364C30315C30315C3130305C305C";

    public RequestProcessor() {
    }

    public void processRequest() {
        LOG.info("Sending request....");
        try {
            startConnection("localhost", 9999);

            sendMessage(hex.parseHex(hexMsg));

            byte[] resp = readMessage(3000);
            
            if (resp != null) {
                LOG.info("IN: " + hex.formatHex(resp));
            } else {
                LOG.info("IN: NO DATA");
            }

            

            stopConnection();

        } catch (SocketTimeoutException e) {
            LOG.log(Level.SEVERE, "Timeout occurred: " + e.getMessage());
        } catch (IOException ex) {
            LOG.log(Level.SEVERE, null, ex);
        }

    }

    private void startConnection(String ip, int port) throws IOException {
        clientSocket = new Socket(ip, port);
        out = new DataOutputStream(clientSocket.getOutputStream());
        in = new DataInputStream(clientSocket.getInputStream());
    }

    private void sendMessage(byte[] msg) throws IOException {
        LOG.info("OUT: " + hex.formatHex(msg));
        out.write(msg);
    }

    private byte[] readMessage(int timeout) throws IOException {
        clientSocket.setSoTimeout(timeout);
        byte[] msgLen = in.readNBytes(4);

        try {
            int size = Integer.parseInt(new String(msgLen));
            byte[] response = in.readNBytes(size);
            ByteBuffer buf = ByteBuffer.allocate(size + 4);
            buf.put(msgLen);
            buf.put(response);
            return buf.array();
        } catch (NumberFormatException ex) {
            return null;
        }

    }

    private void stopConnection() throws IOException {
        in.close();
        out.close();
        clientSocket.close();
    }

}
