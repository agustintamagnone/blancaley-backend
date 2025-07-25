package com.ventas.blancaley.service;

import com.ventas.blancaley.domain.Order;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private Environment env;

    // Enviar email HTML al cliente con logo
    public void sendHtmlEmailCliente(Order order, String estado) throws MessagingException, IOException {
        String subject = switch (estado) {
            case "approved" -> "¡Gracias por tu compra en Blancaley Pinturas!";
            case "pending" -> "Blancaley Pinturas - ACCIÓN REQUERIDA: Pago pendiente";
            default -> "Blancaley Pinturas - Ups, hubo un problema con tu pago";
        };

        String htmlBody = switch (estado) {
            case "approved" -> emailAprobado(order);
            case "pending" -> emailPendiente(order);
            default -> emailFallido(order);
        };

        sendHtmlEmailWithLogo(order.getUserEmail(), subject, htmlBody);
    }

    // Enviar email HTML al administrador con logo
    public void sendHtmlEmailAdmin(Order order, String paymentId) throws MessagingException, IOException {
        String subject = "BLANCALEY PINTURAS - Nuevo pedido #" + order.getOrderId() + " [" + order.getPaymentStatus() + "]";

        String htmlBody = """
            <html>
              <body style="font-family: Arial, sans-serif; color: #333;">
                <h2>Nuevo pedido recibido: <strong>#%d</strong> [%s]</h2>
                <p><strong>ID Transacción MP:</strong> %s</p>
                <p><strong>Email Cliente:</strong> %s</p>
                <p><strong>Teléfono:</strong> %s</p>
                <h3>Dirección de Envío</h3>
                <ul>
                  <li><strong>Calle:</strong> %s</li>
                  <li><strong>Número:</strong> %s</li>
                  <li><strong>Ciudad:</strong> %s</li>
                  <li><strong>Provincia:</strong> %s</li>
                  <li><strong>Código Postal:</strong> %s</li>
                </ul>
                <br><img src='cid:blancaley-logo' width='200'>
              </body>
            </html>
        """.formatted(
                order.getOrderId(),
                order.getPaymentStatus(),
                paymentId,
                order.getUserEmail(),
                order.getPhoneNumber(),
                order.getStreet(),
                order.getStreetNumber(),
                order.getCity(),
                order.getState(),
                order.getZipCode()
        );

        sendHtmlEmailWithLogo("agustintamagnoneat@gmail.com", subject, htmlBody);
    }

    // Metodo base para enviar email HTML con imagen embebida
    private void sendHtmlEmailWithLogo(String to, String subject, String htmlBody) throws MessagingException, IOException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(env.getProperty("spring.mail.username"));
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);

        ClassPathResource logo = new ClassPathResource("static/logo-blancaley.png");
        helper.addInline("blancaley-logo", logo);

        mailSender.send(message);
    }

    // Plantilla email aprobado
    private String emailAprobado(Order order) {
        return """
            <html>
              <body style="font-family: Arial, sans-serif;">
                <h2 style="color: #2e7d32;">¡Gracias por tu compra, %s!</h2>
                <p>Tu pedido <strong>#%d</strong> fue aprobado correctamente.</p>
                <p>En los próximos días estaremos preparando el despacho y te contactaremos para enviarte los detalles.</p>
                <p>Gracias por confiar en <strong>Blancaley Pinturas</strong>.</p>
                <br><img src='cid:blancaley-logo' width='200'>
              </body>
            </html>
        """.formatted(order.getFirstName(), order.getOrderId());
    }

    // Plantilla email pendiente
    private String emailPendiente(Order order) {
        return """
            <html>
              <body style="font-family: Arial, sans-serif;">
                <h2 style="color: #f9a825;">¡Tu pedido está pendiente de pago!</h2>
                <p>Hola %s, el pedido <strong>#%d</strong> fue registrado, pero el pago aún está pendiente.</p>
                <p>Si elegiste abonar en efectivo, acercate a un Rapipago o Pago Fácil con el número de referencia brindado por Mercado Pago dentro de los próximos 7 días.</p>
                <p>Una vez recibido el pago, te enviaremos una confirmación y te contactaremos para coordinar el envío.</p>
                <br><img src='cid:blancaley-logo' width='200'>
              </body>
            </html>
        """.formatted(order.getFirstName(), order.getOrderId());
    }

    // Plantilla email fallido
    private String emailFallido(Order order) {
        return """
            <html>
              <body style="font-family: Arial, sans-serif;">
                <h2 style="color: #d32f2f;">Ups, hubo un problema con tu pago</h2>
                <p>Hola %s, el pago del pedido <strong>#%d</strong> no pudo ser procesado.</p>
                <p>Te invitamos a intentarlo nuevamente o comunicarte con nosotros por WhatsApp para ayudarte.</p>
                <br><img src='cid:blancaley-logo' width='200'>
              </body>
            </html>
        """.formatted(order.getFirstName(), order.getOrderId());
    }
}
