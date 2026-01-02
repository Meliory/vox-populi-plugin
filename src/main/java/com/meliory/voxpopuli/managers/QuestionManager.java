package com.meliory.voxpopuli.managers;

import com.meliory.voxpopuli.VoxPopuli;
import com.meliory.voxpopuli.models.VotingOption;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Gestor de preguntas tipo "Pulsarias el boton"
 * Maneja la seleccion aleatoria de preguntas sin repeticion
 */
public class QuestionManager {

    private final VoxPopuli plugin;
    private final List<VotingOption> allQuestions;
    private final List<VotingOption> availableQuestions;
    private final Random random;

    public QuestionManager(VoxPopuli plugin) {
        this.plugin = plugin;
        this.allQuestions = new ArrayList<>();
        this.availableQuestions = new ArrayList<>();
        this.random = new Random();

        initializeQuestions();
    }

    /**
     * Inicializa todas las preguntas disponibles
     */
    private void initializeQuestions() {
        // Pregunta 1: Diamantes vs Hambre
        allQuestions.add(new VotingOption(
            "Recibirias un stack de bloques de diamante...",
            "Recibirias hambre toda la partida"
        ));

        // Pregunta 2: Velocidad vs Vida
        allQuestions.add(new VotingOption(
            "Obtendrias velocidad II permanente...",
            "Tendrias solo 5 corazones maximos"
        ));

        // Pregunta 3: Fuerza vs Debilidad periodica
        allQuestions.add(new VotingOption(
            "Obtendrias fuerza II permanente...",
            "Cada 2 minutos tendrias debilidad durante 30 segundos"
        ));

        // Pregunta 4: Items vs Experiencia
        allQuestions.add(new VotingOption(
            "Recibirias una armadura de diamante completa encantada...",
            "Perderirias todos tus niveles de experiencia"
        ));

        // Pregunta 5: Regeneracion vs Lentitud
        allQuestions.add(new VotingOption(
            "Tendrias regeneracion I permanente...",
            "Tendrias lentitud I permanente"
        ));

        // Pregunta 6: Vision nocturna vs Ceguera
        allQuestions.add(new VotingOption(
            "Tendrias vision nocturna permanente...",
            "Cada 5 minutos sufririas ceguera durante 15 segundos"
        ));

        // Pregunta 7: Saltos vs Caida
        allQuestions.add(new VotingOption(
            "Obtendrias salto II permanente...",
            "El dano por caida se triplicaria"
        ));

        // Pregunta 8: Comida vs Saturacion
        allQuestions.add(new VotingOption(
            "Obtendrias 64 bistecs...",
            "Tu barra de hambre bajaria el doble de rapido"
        ));

        // Agregar mas preguntas aqui en el futuro

        // Inicializar la lista de preguntas disponibles
        resetAvailableQuestions();
    }

    /**
     * Reinicia la lista de preguntas disponibles con todas las preguntas
     */
    private void resetAvailableQuestions() {
        availableQuestions.clear();
        availableQuestions.addAll(allQuestions);
    }

    /**
     * Obtiene una pregunta aleatoria
     * Si no quedan preguntas disponibles, reinicia la lista
     */
    public VotingOption getRandomQuestion() {
        // Si no hay preguntas disponibles, reiniciar
        if (availableQuestions.isEmpty()) {
            resetAvailableQuestions();
        }

        // Seleccionar pregunta aleatoria
        int index = random.nextInt(availableQuestions.size());
        return availableQuestions.remove(index);
    }

    /**
     * Obtiene el numero de preguntas disponibles restantes
     */
    public int getAvailableQuestionsCount() {
        return availableQuestions.size();
    }

    /**
     * Obtiene el numero total de preguntas
     */
    public int getTotalQuestionsCount() {
        return allQuestions.size();
    }
}
