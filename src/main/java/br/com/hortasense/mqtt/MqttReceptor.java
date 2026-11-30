package br.com.hortasense.mqtt;

import jakarta.annotation.PreDestroy;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttAsyncClient;
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.mqtt.enabled", havingValue = "true")
public class MqttReceptor implements MqttCallbackExtended {

    private static final Logger log = LoggerFactory.getLogger(MqttReceptor.class);

    private final TelemetriaService service;
    private final String topico;
    private final String topicoDispositivos;
    private final MqttAsyncClient client;
    private volatile boolean jaConectou;

    public MqttReceptor(TelemetriaService service,
                        @Value("${app.mqtt.broker}") String broker,
                        @Value("${app.mqtt.topic}") String topico,
                        @Value("${app.mqtt.devices-topic:}") String topicoDispositivos) throws MqttException {
        this.topicoDispositivos = topicoDispositivos.trim();
        if (!this.topicoDispositivos.isEmpty()
                && !this.topicoDispositivos.matches("[^+#]+/\\+/telemetry")) {
            throw new IllegalStateException("MQTT_DEVICES_TOPIC deve terminar em /+/telemetry");
        }
        this.service = service;
        this.topico = topico;
        String clientId = "hs-" + UUID.randomUUID().toString().substring(0, 18);
        this.client = new MqttAsyncClient(broker, clientId, new MemoryPersistence());
        this.client.setCallback(this);
    }

    /** Insiste na primeira conexão; depois o próprio Paho reconecta. */
    @Scheduled(fixedDelay = 10_000)
    public void conectar() {
        if (jaConectou) {
            return;
        }
        MqttConnectOptions options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        options.setCleanSession(true);
        options.setConnectionTimeout(10);
        try {
            client.connect(options).waitForCompletion(15_000);
            jaConectou = true;
        } catch (MqttException e) {
            log.warn("Falha ao conectar no broker MQTT: {}", e.getMessage());
        }
    }

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        try {
            client.subscribe(topico, 0);
            log.info("Conectado a {}. Inscrição solicitada: {}", serverURI, topico);
            if (!topicoDispositivos.isEmpty()) {
                client.subscribe(topicoDispositivos, 0);
                log.info("Inscrição solicitada: {}", topicoDispositivos);
            }
        } catch (MqttException e) {
            log.error("Falha ao assinar o tópico: {}", e.getMessage());
        }
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        try {
            String json = new String(message.getPayload(), StandardCharsets.UTF_8);
            if (topic.equals(topico)) {
                service.processar(json);
            } else {
                String[] partes = topic.split("/");
                service.processarGenerico(partes[partes.length - 2], json);
            }
        } catch (Exception e) {
            // Uma exceção aqui derrubaria a conexão.
            log.warn("Falha ao processar ou salvar a mensagem: {}", e.getMessage());
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.warn("Conexão MQTT perdida: {}", cause.getMessage());
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // Este cliente não publica mensagens.
    }

    @PreDestroy
    void encerrar() throws MqttException {
        if (client.isConnected()) {
            client.disconnect().waitForCompletion(5_000);
        }
        client.close(true);
    }
}
