package app.services.mail;

import java.io.IOException;

public interface EmailSender {

    boolean sendMail(String to, String name, int orderId, String link, String templateId) throws IOException;

}
