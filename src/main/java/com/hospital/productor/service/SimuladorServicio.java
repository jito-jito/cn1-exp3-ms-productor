package com.hospital.productor.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.productor.model.SenalVital;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
@Slf4j
public class SimuladorServicio {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Value("${app.kafka.topic:senales_vitales}")
    private String topicName;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Random random = new Random();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String[] pacientes = {"PAC-001", "PAC-002", "PAC-003"};

    @Scheduled(fixedRate = 1000)
    public void simularSenales() {
        for (String paciente : pacientes) {
            SenalVital senal = generarSenal(paciente);
            try {
                String mensaje = objectMapper.writeValueAsString(senal);
                kafkaTemplate.send(topicName, paciente, mensaje);
                log.info("Enviando señal vital: {}", mensaje);
            } catch (JsonProcessingException e) {
                log.error("Error al serializar la señal vital", e);
            }
        }
    }

    private SenalVital generarSenal(String idPaciente) {
        int fc; // Frecuencia Cardiaca (normal: 60 - 100)
        int ps; // Presion Sistolica (normal: 90 - 120)
        int pd; // Presion Diastolica (normal: 60 - 80)
        double temp; // Temperatura (normal: 36.0 - 37.5)

        switch (idPaciente) {
            case "PAC-002": // Tiende a taquicardia
                fc = random.nextDouble() < 0.3 ? random.nextInt(40) + 110 : random.nextInt(30) + 70; // A veces > 110 lpm
                ps = random.nextInt(30) + 95;
                pd = random.nextInt(20) + 60;
                temp = 36.0 + random.nextDouble() * 1.5;
                break;
            case "PAC-003": // Tiende a fiebre
                fc = random.nextInt(30) + 65;
                ps = random.nextInt(30) + 95;
                pd = random.nextInt(20) + 60;
                temp = random.nextDouble() < 0.3 ? 38.0 + random.nextDouble() * 1.8 : 36.2 + random.nextDouble() * 1.2; // A veces > 38.0 °C
                break;
            default: // Caso normal (PAC-001)
                fc = random.nextInt(30) + 65; // 65 - 95
                ps = random.nextInt(25) + 95; // 95 - 120
                pd = random.nextInt(15) + 65; // 65 - 80
                temp = 36.2 + random.nextDouble() * 1.1; // 36.2 - 37.3
                break;
        }

        String timestamp = LocalDateTime.now().format(formatter);
        return new SenalVital(idPaciente, fc, ps, pd, temp, timestamp);
    }
}
