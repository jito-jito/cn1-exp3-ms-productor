package com.hospital.productor.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SenalVital {
    private String idPaciente;
    private int frecuenciaCardiaca;
    private int presionSistolica;
    private int presionDiastolica;
    private double temperatura;
    private String timestamp;
}
