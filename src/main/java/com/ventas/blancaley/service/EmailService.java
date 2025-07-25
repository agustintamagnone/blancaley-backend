package com.ventas.blancaley.service;

import com.ventas.blancaley.domain.Order;
import com.ventas.blancaley.domain.OrderItem;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.List;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private Environment env;

    private static final DecimalFormat df = new DecimalFormat("#.00");

    private String estadoEmoji(String estado) {
        return switch (estado.toUpperCase()) {
            case "COMPLETADO" -> "🟢 COMPLETADO";
            case "PENDIENTE" -> "🟡 PENDIENTE";
            case "FALLIDO" -> "🔴 FALLIDO";
            default -> estado;
        };
    }

    // ENVÍO DE EMAIL HTML CON LOGO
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

    // ENVÍA AL CLIENTE según estado
    public void sendHtmlEmailCliente(Order order, String estado) throws MessagingException, IOException {
        String subject = switch (estado) {
            case "approved" -> "✅ Tu compra en Blancaley fue confirmada";
            case "pending" -> "⏳ Acción requerida: tu pago está pendiente";
            default -> "❌ Hubo un problema con tu pago";
        };

        String htmlBody = switch (estado) {
            case "approved" -> emailAprobado(order);
            case "pending" -> emailPendiente(order);
            default -> emailFallido(order);
        };

        sendHtmlEmailWithLogo(order.getUserEmail(), subject, htmlBody);
    }

    // UTILIDAD – RESUMEN DEL PEDIDO (lista de productos)
    private String generarResumenPedidoHtml(List<OrderItem> items) {
        StringBuilder sb = new StringBuilder();

        sb.append("<div style='margin-top: 30px;'>");
        sb.append("<h3 style='color:#333;'>🧾 Resumen del pedido:</h3>");
        sb.append("<table style='width: 100%; border-collapse: collapse;'>");
        sb.append("<thead><tr>")
                .append("<th style='text-align: left; padding: 8px; border-bottom: 1px solid #ddd;'>Producto</th>")
                .append("<th style='text-align: center; padding: 8px; border-bottom: 1px solid #ddd;'>Cantidad</th>")
                .append("<th style='text-align: right; padding: 8px; border-bottom: 1px solid #ddd;'>Subtotal</th>")
                .append("</tr></thead>");
        sb.append("<tbody>");

        double total = 0;
        for (OrderItem item : items) {
            double subtotal = item.getProductPrice() * item.getQuantity();
            total += subtotal;

            sb.append("<tr>")
                    .append("<td style='padding: 8px; border-bottom: 1px solid #eee;'>").append(item.getProductName()).append("</td>")
                    .append("<td style='text-align: center; padding: 8px; border-bottom: 1px solid #eee;'>").append(item.getQuantity()).append("</td>")
                    .append("<td style='text-align: right; padding: 8px; border-bottom: 1px solid #eee;'>$").append(df.format(subtotal)).append("</td>")
                    .append("</tr>");
        }

        sb.append("</tbody>");
        sb.append("<tfoot><tr>")
                .append("<td colspan='2' style='padding: 8px; text-align: right; font-weight: bold;'>Total:</td>")
                .append("<td style='text-align: right; padding: 8px; font-weight: bold;'>$").append(df.format(total)).append("</td>")
                .append("</tr></tfoot>");
        sb.append("</table>");
        sb.append("</div>");

        return sb.toString();
    }

    private String emailAprobado(Order order) {
        return """
        <html>
          <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 40px 10px;">
            <div style="max-width: 600px; margin: auto; background-color: white; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.1); overflow: hidden;">
              
              <!-- Header -->
              <div style="background-color: #ffffff; padding: 20px 30px; border-bottom: 1px solid #eee; text-align: center;">
                <img src="cid:blancaley-logo" alt="Blancaley Pinturas" style="max-width: 180px;" />
              </div>

              <div style="padding: 30px;">
                <h2 style="color: #2e7d32;">✅ ¡Tu pedido fue confirmado!</h2>
                <p>Hola <strong>%s</strong>, tu pedido <strong>#%d</strong> fue aprobado correctamente. En breve nos pondremos en contacto para coordinar el envío.</p>

                <!-- Línea de progreso -->
                <div style="margin: 30px 0; text-align: center;">
                  <p style="font-size: 14px;">📦 Estado del pedido:</p>
                  <p style="font-size: 18px;">🟢 Pedido registrado → 🟢 Pago aprobado → 🟢 En preparación</p>
                </div>

                %s

                <p style="margin-top: 30px;">Gracias por confiar en <strong>Blancaley Pinturas</strong>.</p>
              </div>

              <div style="background-color: #fafafa; padding: 15px 30px; text-align: center; font-size: 16px; color: #777;">
                Te notificaremos por WhatsApp o correo cuando tu pedido sea despachado.
              </div>
            </div>
          </body>
        </html>
        """.formatted(order.getFirstName(), order.getOrderId(), generarResumenPedidoHtml(order.getItems()));
    }

    private String emailPendiente(Order order) {
        return """
        <html>
          <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 40px 10px;">
            <div style="max-width: 600px; margin: auto; background-color: white; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.1); overflow: hidden;">

              <div style="background-color: #ffffff; padding: 20px 30px; border-bottom: 1px solid #eee; text-align: center;">
                <img src="cid:blancaley-logo" alt="Blancaley Pinturas" style="max-width: 180px;" />
              </div>

              <div style="padding: 30px;">
                <h2 style="color: #f9a825;">⏳ ¡Tu pago está pendiente!</h2>
                <p>Hola <strong>%s</strong>, tu pedido <strong>#%d</strong> fue registrado, pero el pago aún no se ha completado.</p>
                <p>Si elegiste pagar en efectivo, acercate a un Rapipago o Pago Fácil dentro de los próximos 7 días con el número de referencia que te brindó Mercado Pago.</p>

                <!-- Línea de progreso -->
                <div style="margin: 30px 0; text-align: center;">
                  <p style="font-size: 14px;">📦 Estado del pedido:</p>
                  <p style="font-size: 18px;">🟢 Pedido registrado → 🟡 Pago pendiente → 🟢 Pago registrado → ⚪ En preparación</p>
                </div>

                %s

                <div style="text-align: center; margin-top: 30px;">
                  <a href="https://wa.me/5493547504126" style="display: inline-block; background-color: #f9a825; color: white; padding: 10px 20px; border-radius: 6px; text-decoration: none; font-weight: bold;">
                    Contactar por WhatsApp
                  </a>
                </div>
              </div>

              <div style="background-color: #fafafa; padding: 15px 30px; text-align: center; font-size: 12px; color: #777;">
                Tu pedido se procesará automáticamente al recibir el pago.
              </div>
            </div>
          </body>
        </html>
        """.formatted(order.getFirstName(), order.getOrderId(), generarResumenPedidoHtml(order.getItems()));
    }

    private String emailFallido(Order order) {
        return """
        <html>
          <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 40px 10px;">
            <div style="max-width: 600px; margin: auto; background-color: white; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.1); overflow: hidden;">

              <div style="background-color: #ffffff; padding: 20px 30px; border-bottom: 1px solid #eee; text-align: center;">
                <img src="cid:blancaley-logo" alt="Blancaley Pinturas" style="max-width: 180px;" />
              </div>

              <div style="padding: 30px;">
                <h2 style="color: #d32f2f;">❌ Hubo un problema con tu pago</h2>
                <p>Hola <strong>%s</strong>, el pago del pedido <strong>#%d</strong> no pudo ser procesado correctamente.</p>
                <p>Podés intentar nuevamente o contactarnos por WhatsApp para ayudarte.</p>

                <!-- Línea de progreso -->
                <div style="margin: 30px 0; text-align: center;">
                  <p style="font-size: 14px;">📦 Estado del pedido:</p>
                  <p style="font-size: 18px;">🟢 Pedido registrado → 🔴 Pago fallido → ⚪ Contactanos para ayudarte</p>
                </div>

                %s

                <div style="text-align: center; margin-top: 30px;">
                  <a href="https://wa.me/5493547504126" style="display: inline-block; background-color: #d32f2f; color: white; padding: 10px 20px; border-radius: 6px; text-decoration: none; font-weight: bold;">
                    Contactar por WhatsApp
                  </a>
                </div>
              </div>

              <div style="background-color: #fafafa; padding: 15px 30px; text-align: center; font-size: 12px; color: #777;">
                Estamos para ayudarte a completar tu compra. ¡Gracias!
              </div>
            </div>
          </body>
        </html>
        """.formatted(order.getFirstName(), order.getOrderId(), generarResumenPedidoHtml(order.getItems()));
    }
    public void sendHtmlEmailAdmin(Order order, String paymentId) throws MessagingException, IOException {
        String subject = "🛒 Nuevo pedido #" + order.getOrderId() + " [" + order.getPaymentStatus() + "]";

        String htmlBody = """
            <html>
              <body style=\"font-family: Arial, sans-serif; background-color: #f4f4f4; padding: 40px 10px;\">
                <div style=\"max-width: 700px; margin: auto; background-color: white; border-radius: 8px; box-shadow: 0 2px 6px rgba(0,0,0,0.1); overflow: hidden;\">

                  <div style=\"background-color: #ffffff; padding: 20px 30px; border-bottom: 1px solid #eee; text-align: center;\">
                    <img src=\"cid:blancaley-logo\" alt=\"Blancaley Pinturas\" style=\"max-width: 180px;\" />
                  </div>

                  <div style=\"padding: 30px;\">
                    <h2 style=\"color: #2c3e50;\">📥 Nuevo pedido recibido</h2>
                    <p><strong>ID de Pedido:</strong> #%d</p>
                    <p><strong>Estado del Pago:</strong> %s</p>
                    <p><strong>ID de Transacción MP:</strong> %s</p>

                    <h3 style=\"margin-top: 30px;\">👤 Datos del Cliente:</h3>
                    <ul style=\"line-height: 1.6;\">
                      <li><strong>Nombre:</strong> %s %s</li>
                      <li><strong>Email:</strong> %s</li>
                      <li><strong>Teléfono:</strong> %s</li>
                    </ul>

                    <h3 style=\"margin-top: 30px;\">📍 Dirección de Envío:</h3>
                    <ul style=\"line-height: 1.6;\">
                      <li><strong>Calle:</strong> %s</li>
                      <li><strong>Número:</strong> %s</li>
                      <li><strong>Ciudad:</strong> %s</li>
                      <li><strong>Provincia:</strong> %s</li>
                      <li><strong>Código Postal:</strong> %s</li>
                    </ul>

                    %s

                    <p style=\"margin-top: 30px; font-size: 12px; color: #888;\">Email generado automáticamente por el sistema Blancaley</p>
                  </div>

                  <div style=\"background-color: #fafafa; padding: 15px 30px; text-align: center; font-size: 12px; color: #777;\">
                    © Blancaley Pinturas
                  </div>
                </div>
              </body>
            </html>
        """.formatted(
                order.getOrderId(),
                estadoEmoji(order.getPaymentStatus().name()),
                paymentId,
                order.getFirstName(),
                order.getLastName(),
                order.getUserEmail(),
                order.getPhoneNumber(),
                order.getStreet(),
                order.getStreetNumber(),
                order.getCity(),
                order.getState(),
                order.getZipCode(),
                generarResumenPedidoHtml(order.getItems())
        );

        sendHtmlEmailWithLogo("agustintamagnoneat@gmail.com", subject, htmlBody);
    }

}

// (SVG base64 se usará dentro de las plantillas directamente)
