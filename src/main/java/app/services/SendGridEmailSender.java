package app.services;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class SendGridEmailSender implements EmailSender {
    private static final Logger logger = LoggerFactory.getLogger(SendGridEmailSender.class);

    @Override
    public boolean sendMail(String to, String name, int orderId, String link, String templateId) throws IOException {
        // Sender: the verified address in SendGrid, from the MAIL_FROM environment variable
        Email from = new Email(System.getenv("MAIL_FROM"));
        from.setName("Johannes Fog Byggemarked");

        Mail mail = new Mail();
        mail.setFrom(from);

        String API_KEY = System.getenv("SENDGRID_API_KEY");

        Personalization personalization = new Personalization();

        // Receiver and the values that fill out {{name}}, {{orderId}} and {{link}} in the template
        personalization.addTo(new Email(to));
        personalization.addDynamicTemplateData("name", name);
        personalization.addDynamicTemplateData("orderId", orderId);
        personalization.addDynamicTemplateData("link", link);
        mail.addPersonalization(personalization);

        mail.addCategory("carportapp");

        SendGrid sg = new SendGrid(API_KEY);
        Request request = new Request();
        try
        {
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");

            // Which dynamic template to use (offer ready or order paid)
            mail.templateId = templateId;
            request.setBody(mail.build());
            Response response = sg.api(request);
            logger.info("SendGrid answered {} for order {}", response.getStatusCode(), orderId);
            return response.getStatusCode() == 202;
        }
        catch (IOException ex)
        {
            throw ex;
        }
    }

}
