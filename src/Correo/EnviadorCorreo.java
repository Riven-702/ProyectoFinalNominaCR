package Correo;

import java.io.File;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import Excepciones.CorreoException;

/**
 * Envía correos con un PDF adjunto usando JavaMail (protocolo SMTP).
 *
 * RESUMEN: se configura una sola vez con las credenciales de la cuenta que
 * envía los correos. El método enviarConAdjunto arma el mensaje
 * (destinatario, asunto, cuerpo, adjunto) y lo envía; cualquier fallo de
 * red, credenciales o dirección inválida se convierte en
 * Excepciones.CorreoException con un mensaje entendible.
 *
 * NOTA DE CONFIGURACIÓN: requiere agregar javax.mail (o jakarta.mail 1.6.x,
 * que conserva el paquete javax.mail) al proyecto de NetBeans, y llenar
 * correoRemitente/claveRemitente con una cuenta real (idealmente vía
 * variables de entorno o un archivo de configuración, nunca hardcodeado en
 * el código final que se entregue).
 */
public class EnviadorCorreo {

    private final String correoRemitente;
    private final String claveRemitente;
    private final String hostSmtp;
    private final String puertoSmtp;

    public EnviadorCorreo(String correoRemitente, String claveRemitente, String hostSmtp, String puertoSmtp) {
        this.correoRemitente = correoRemitente;
        this.claveRemitente = claveRemitente;
        this.hostSmtp = hostSmtp;
        this.puertoSmtp = puertoSmtp;
    }

    public void enviarConAdjunto(String destinatario, String asunto, String cuerpo, String rutaPdf)
            throws CorreoException {

        Properties propiedades = new Properties();
        propiedades.put("mail.smtp.auth", "true");
        propiedades.put("mail.smtp.starttls.enable", "true");
        propiedades.put("mail.smtp.host", hostSmtp);
        propiedades.put("mail.smtp.port", puertoSmtp);

        Session sesion = Session.getInstance(propiedades, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(correoRemitente, claveRemitente);
            }
        });

        try {
            File adjunto = new File(rutaPdf);
            if (!adjunto.exists()) {
                throw new CorreoException("El archivo PDF a enviar no existe: " + rutaPdf);
            }

            MimeMessage mensaje = new MimeMessage(sesion);
            mensaje.setFrom(new InternetAddress(correoRemitente));
            mensaje.setRecipient(Message.RecipientType.TO, new InternetAddress(destinatario));
            mensaje.setSubject(asunto);

            MimeBodyPart parteTexto = new MimeBodyPart();
            parteTexto.setText(cuerpo);

            MimeBodyPart parteAdjunto = new MimeBodyPart();
            parteAdjunto.attachFile(adjunto);

            MimeMultipart multiparte = new MimeMultipart();
            multiparte.addBodyPart(parteTexto);
            multiparte.addBodyPart(parteAdjunto);

            mensaje.setContent(multiparte);

            Transport.send(mensaje);

        } catch (AuthenticationFailedException e) {
            throw new CorreoException("Credenciales de correo inválidas. Verifique usuario/clave.", e);
        } catch (SendFailedException e) {
            throw new CorreoException("La dirección de destino es inválida o inexistente: " + destinatario, e);
        } catch (MessagingException e) {
            throw new CorreoException("No se pudo enviar el correo (verifique su conexión a internet).", e);
        } catch (java.io.IOException e) {
            throw new CorreoException("No se pudo adjuntar el archivo PDF al correo.", e);
        }
    }
}
