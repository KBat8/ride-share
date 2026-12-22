// receives the lines that arrive from the server
public interface MessageListener {
    // called once per line; called once with null when the server closes the connection
    void messageReceived(String message);
}