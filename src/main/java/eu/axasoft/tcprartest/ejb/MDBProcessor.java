package eu.axasoft.tcprartest.ejb;

import eu.axasoft.tcpjcaapi.inbound.TcpRequestResponseListener;
import jakarta.ejb.MessageDriven;
import java.util.logging.Logger;

/**
 *
 * @author MatejKral
 */

@MessageDriven()
public class MDBProcessor implements TcpRequestResponseListener {

    private static final Logger LOG = Logger.getLogger(MDBProcessor.class.getName());

    @Override
    public String onMessage(String request) {
        LOG.info("Received: "+request);
        
        return request;
    }
    
}
