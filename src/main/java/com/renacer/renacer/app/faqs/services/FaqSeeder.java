package com.renacer.renacer.app.faqs.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.renacer.renacer.app.faqs.models.FaqModel;
import com.renacer.renacer.app.faqs.repository.FaqRepository;

import lombok.RequiredArgsConstructor;

/**
 * Carga las preguntas frecuentes iniciales cuando la tabla está vacía, para que
 * la página no arranque en blanco. Después se administran desde el panel.
 * En las respuestas, [texto](/ruta) se muestra como enlace.
 */
@Component
@RequiredArgsConstructor
public class FaqSeeder implements ApplicationRunner {
    private static final String WHATSAPP = "https://wa.me/5493512237436";

    private final FaqRepository faqRepository;

    @Override
    public void run(ApplicationArguments args) {
        if (faqRepository.count() > 0) {
            return;
        }
        faqRepository.saveAll(defaults());
    }

    static List<FaqModel> defaults() {
        String[][] rows = {
            { "Nuestras velas", "¿De qué están hechas las velas Renacer?",
                "Todas nuestras velas son de cera de soja, una cera vegetal de combustión limpia y lenta, que dura más y no deja hollín como la parafina." },
            { "Nuestras velas", "¿Dónde se hacen?",
                "Las hacemos a mano en Córdoba, una por una, con tiempo y cariño." },
            { "Nuestras velas", "¿Qué diferencia hay entre las velas en envase y las de molde?",
                "Las [velas en envase](/productos/envase) vienen en frascos y recipientes, listas para encender en cualquier rincón. Las [velas de molde](/productos/molde) tienen forma propia: sirven para decorar y también se pueden encender." },
            { "Nuestras velas", "¿Qué aromas tienen?",
                "Tenemos fragancias florales, frutales, cítricas y amaderadas. Podés verlas todas en la sección [Aromas](/aromas) y elegir la tuya al comprar." },
            { "Nuestras velas", "¿Puedo pedir una vela personalizada?",
                "Sí. Elegí el envase, el tamaño, el aroma y el color, y sumá una frase o un nombre a la etiqueta. [Escribinos por WhatsApp](" + WHATSAPP + ") y la armamos juntos." },
            { "Compras y pagos", "¿Cómo hago una compra?",
                "Agregá los productos al [carrito](/cart) eligiendo aroma y color, completá tu dirección de envío y confirmá el pedido. Después podés pagarlo desde [Mis pedidos](/pedidos)." },
            { "Compras y pagos", "¿Necesito una cuenta para comprar?",
                "Sí, te pedimos que inicies sesión o crees una cuenta. Así podés seguir el estado de tus pedidos y guardar tus favoritos." },
            { "Compras y pagos", "¿Qué medios de pago aceptan?",
                "Podés pagar con Mercado Pago (tarjetas de crédito, débito y dinero en cuenta) o por transferencia bancaria." },
            { "Compras y pagos", "Pagué por transferencia, ¿qué hago ahora?",
                "Entrá al detalle de tu pedido y subí el comprobante de la transferencia en el espacio habilitado. Lo revisamos y confirmamos tu pago." },
            { "Envíos", "¿Hacen envíos a todo el país?",
                "Sí, enviamos desde Córdoba a todas las provincias de Argentina." },
            { "Envíos", "¿Cómo sigo mi pedido?",
                "En [Mis pedidos](/pedidos) vas a ver todas tus compras y si cada una está pagada o pendiente de pago. Ante cualquier duda sobre tu envío, escribinos." },
            { "Envíos", "¿Cuánto tarda en llegar?",
                "Depende de tu ubicación. Si tenés una fecha especial en mente, escribinos antes de comprar y te decimos si llegamos a tiempo." },
            { "Cuidado de tu vela", "¿Cómo la enciendo la primera vez?",
                "Dejala encendida hasta que toda la superficie se derrita de borde a borde (suele llevar entre 2 y 3 horas). Así evitás que se forme un túnel y la vela se consume pareja hasta el final." },
            { "Cuidado de tu vela", "¿Cómo hago para que dure más?",
                "Antes de cada uso, cortá la mecha a unos 5 mm, no la dejes encendida más de 4 horas seguidas y mantenela lejos de corrientes de aire." },
            { "Cuidado de tu vela", "¿Qué precauciones tengo que tener?",
                "Nunca dejes una vela encendida sin supervisión, ni al alcance de chicos o mascotas. Apoyala sobre una superficie firme y resistente al calor, lejos de cortinas y objetos inflamables." },
        };

        List<FaqModel> faqs = new ArrayList<>();
        for (int i = 0; i < rows.length; i++) {
            FaqModel faq = new FaqModel();
            faq.setSection(rows[i][0]);
            faq.setQuestion(rows[i][1]);
            faq.setAnswer(rows[i][2]);
            faq.setPosition(i);
            faqs.add(faq);
        }
        return faqs;
    }
}
